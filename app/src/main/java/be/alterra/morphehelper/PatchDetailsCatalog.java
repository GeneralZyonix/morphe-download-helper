package be.alterra.morphehelper;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * On-demand patch names and version targets for one source/app pair.
 *
 * <p>The details file is larger than the main index, so it is fetched only when
 * the user asks to inspect a source and is cached with an ETag.</p>
 */
final class PatchDetailsCatalog {

    static final String DETAILS_URL =
            "https://raw.githubusercontent.com/GeneralZyonix/morphe-download-helper/"
                    + "main/docs/data/patch-details.json";
    private static final String CACHE_NAME = "patch-details.json";
    private static final String ETAG_NAME = "patch-details.etag";
    private static final String USER_AGENT = "Morphe-Download-Helper/3.2";
    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .build();

    interface Callback {
        void onDetails(List<Detail> details);

        void onError(String message);
    }

    interface IndexCallback {
        void onIndex(Map<String, Map<String, List<Detail>>> index);

        void onError(String message);
    }

    private static volatile Map<String, Map<String, List<Detail>>> indexCache;

    static final class Detail {
        final String name;
        final List<String> versions;

        Detail(String name, List<String> versions) {
            this.name = name;
            this.versions = versions;
        }
    }

    private PatchDetailsCatalog() {
    }

    static void load(Context context, String repo, String packageName,
                     Callback callback) {
        Context appContext = context.getApplicationContext();
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            String json;
            try {
                json = fetchJson(appContext);
            } catch (Exception error) {
                HelperLog.error("Patch details failed", error);
                main.post(() -> callback.onError(
                        "Could not load patch details."));
                return;
            }
            try {
                List<Detail> details = extract(json, repo, packageName);
                main.post(() -> callback.onDetails(details));
            } catch (Exception error) {
                HelperLog.error("Could not parse patch details", error);
                main.post(() -> callback.onError(
                        "Could not parse patch details."));
            }
        }, "patch-details").start();
    }

    /** Loads the whole details index once and keeps it in memory. */
    static void loadIndex(Context context, IndexCallback callback) {
        Map<String, Map<String, List<Detail>>> cached = indexCache;
        if (cached != null) {
            new Handler(Looper.getMainLooper())
                    .post(() -> callback.onIndex(cached));
            return;
        }
        Context appContext = context.getApplicationContext();
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            try {
                String json = fetchJson(appContext);
                Map<String, Map<String, List<Detail>>> index =
                        extractIndex(json);
                indexCache = index;
                main.post(() -> callback.onIndex(index));
            } catch (Exception error) {
                HelperLog.error("Could not load patch details index", error);
                main.post(() -> callback.onError(
                        "Could not load patch details."));
            }
        }, "patch-details-index").start();
    }

    private static String fetchJson(Context appContext) throws IOException {
        File cache = new File(appContext.getCacheDir(), CACHE_NAME);
        String cached = null;
        try {
            if (cache.isFile()) {
                cached = readText(cache);
            }
        } catch (IOException ignored) {
            // Replace corrupt cache from the network if possible.
        }

        Request.Builder request = new Request.Builder()
                .url(DETAILS_URL)
                .header("Accept", "application/json")
                .header("Cache-Control", "no-cache")
                .header("User-Agent", USER_AGENT);
        String etag = readTextQuietly(
                new File(appContext.getCacheDir(), ETAG_NAME));
        if (!TextUtils.isEmpty(etag)) {
            request.header("If-None-Match", etag);
        }

        try (Response response = HTTP.newCall(request.build()).execute()) {
            if (response.code() == 304 && cached != null) {
                return cached;
            }
            if (!response.isSuccessful()) {
                throw new IOException("HTTP " + response.code());
            }
            ResponseBody body = response.body();
            if (body == null) {
                throw new IOException("Empty response");
            }
            String json = body.string();
            writeText(cache, json);
            String newEtag = response.header("ETag");
            if (!TextUtils.isEmpty(newEtag)) {
                writeText(new File(appContext.getCacheDir(), ETAG_NAME),
                        newEtag);
            }
            return json;
        } catch (IOException error) {
            if (cached != null) {
                return cached;
            }
            throw error;
        }
    }

    private static List<Detail> extract(String json, String repo,
                                        String packageName) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONObject repos = root.optJSONObject("repos");
        if (repos == null) {
            return Collections.emptyList();
        }
        JSONObject repoDetails = repos.optJSONObject(repo);
        if (repoDetails == null) {
            return Collections.emptyList();
        }
        JSONArray entries = repoDetails.optJSONArray(packageName);
        return parseDetails(entries);
    }

    private static Map<String, Map<String, List<Detail>>> extractIndex(
            String json) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONObject repos = root.optJSONObject("repos");
        if (repos == null) {
            return Collections.emptyMap();
        }
        Map<String, Map<String, List<Detail>>> index = new LinkedHashMap<>();
        Iterator<String> repoKeys = repos.keys();
        while (repoKeys.hasNext()) {
            String repo = repoKeys.next();
            JSONObject repoObject = repos.optJSONObject(repo);
            if (repoObject == null) {
                continue;
            }
            Map<String, List<Detail>> apps = new LinkedHashMap<>();
            Iterator<String> packageKeys = repoObject.keys();
            while (packageKeys.hasNext()) {
                String packageName = packageKeys.next();
                List<Detail> details =
                        parseDetails(repoObject.optJSONArray(packageName));
                if (!details.isEmpty()) {
                    apps.put(packageName, details);
                }
            }
            if (!apps.isEmpty()) {
                index.put(repo, apps);
            }
        }
        return index;
    }

    private static List<Detail> parseDetails(JSONArray entries) {
        if (entries == null) {
            return Collections.emptyList();
        }
        List<Detail> details = new ArrayList<>();
        for (int i = 0; i < entries.length(); i++) {
            JSONArray values = entries.optJSONArray(i);
            if (values == null || values.length() < 2) {
                continue;
            }
            String name = values.optString(0, "");
            JSONArray versionArray = values.optJSONArray(1);
            List<String> versions = new ArrayList<>();
            if (versionArray != null) {
                for (int j = 0; j < versionArray.length(); j++) {
                    String version = versionArray.optString(j, "");
                    if (!version.isEmpty()) {
                        versions.add(version);
                    }
                }
            }
            if (!name.isEmpty()) {
                details.add(new Detail(name, versions));
            }
        }
        return details;
    }

    /**
     * Compares dotted version names by their numeric parts. Non-numeric
     * suffixes such as {@code -stub} or {@code .Release} are ignored, so
     * {@code 1.2.3-stub} equals {@code 1.2.3}.
     */
    static int compareVersionNames(String left, String right) {
        String[] leftParts = numericParts(left);
        String[] rightParts = numericParts(right);
        int count = Math.max(leftParts.length, rightParts.length);
        for (int i = 0; i < count; i++) {
            long leftValue = i < leftParts.length
                    ? parseLong(leftParts[i]) : 0L;
            long rightValue = i < rightParts.length
                    ? parseLong(rightParts[i]) : 0L;
            int compared = Long.compare(leftValue, rightValue);
            if (compared != 0) {
                return compared;
            }
        }
        return 0;
    }

    private static String[] numericParts(String value) {
        if (value == null) {
            return new String[0];
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return new String[0];
        }
        String[] parts = trimmed.split("[^0-9]+");
        List<String> numeric = new ArrayList<>();
        for (String part : parts) {
            if (!part.isEmpty()) {
                numeric.add(part);
            }
        }
        return numeric.toArray(new String[0]);
    }

    private static long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static String readTextQuietly(File file) {
        try {
            return file.isFile() ? readText(file) : "";
        } catch (IOException ignored) {
            return "";
        }
    }

    private static String readText(File file) throws IOException {
        try (FileInputStream input = new FileInputStream(file);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return output.toString(StandardCharsets.UTF_8.name());
        }
    }

    private static void writeText(File file, String value) throws IOException {
        File temporary = new File(file.getParentFile(), file.getName() + ".tmp");
        try (FileOutputStream output = new FileOutputStream(temporary)) {
            output.write(value.getBytes(StandardCharsets.UTF_8));
        }
        if (!temporary.renameTo(file)) {
            temporary.delete();
            throw new IOException("Could not replace " + file.getName());
        }
    }
}
