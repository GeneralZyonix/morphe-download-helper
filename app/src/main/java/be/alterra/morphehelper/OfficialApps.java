package be.alterra.morphehelper;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Online registry of official app download locations.
 *
 * <p>The registry is fetched from the project's data file, cached on disk and
 * bundled as a fallback. It is data only: entries either point at an HTTPS file
 * or at a page plus one APK-link pattern. Every downloaded file still goes
 * through the normal package/version validation.</p>
 */
final class OfficialApps {

    static final String SOURCE_KEY = "official";
    static final String INDEX_URL =
            "https://raw.githubusercontent.com/GeneralZyonix/morphe-download-helper/"
                    + "main/docs/data/official-apps.json";
    private static final String CACHE_NAME = "official-apps.json";
    private static final String ETAG_NAME = "official-apps.etag";
    private static final String ASSET_NAME = "official-apps.json";
    private static final int MAX_PAGE_BYTES = 2 * 1024 * 1024;
    private static final int MAX_PATTERN_LENGTH = 500;
    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .build();

    private static volatile Registry memory;
    private static volatile boolean refreshing;

    interface Callback {
        void onRegistry(Registry registry);

        void onError(String message);
    }

    static final class Entry {
        final String packageName;
        final String name;
        final String kind;
        final String url;
        final String pageUrl;
        final String apkPattern;
        final boolean latestOnly;
        final String latestVersionName;
        final long latestVersionCode;

        Entry(String packageName, String name, String kind, String url,
              String pageUrl, String apkPattern, boolean latestOnly,
              String latestVersionName, long latestVersionCode) {
            this.packageName = packageName;
            this.name = name;
            this.kind = kind;
            this.url = url;
            this.pageUrl = pageUrl;
            this.apkPattern = apkPattern;
            this.latestOnly = latestOnly;
            this.latestVersionName = latestVersionName;
            this.latestVersionCode = latestVersionCode;
        }
    }

    static final class Registry {
        final String updatedAt;
        final List<String> allowedHosts;
        final Map<String, Entry> apps;

        Registry(String updatedAt, List<String> allowedHosts,
                 Map<String, Entry> apps) {
            this.updatedAt = updatedAt == null ? "" : updatedAt;
            this.allowedHosts = allowedHosts == null
                    ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(allowedHosts));
            this.apps = apps == null
                    ? Collections.emptyMap()
                    : Collections.unmodifiableMap(new LinkedHashMap<>(apps));
        }
    }

    private OfficialApps() {
    }

    /** Cached/bundled registry for synchronous resolver use. */
    static Registry get(Context context) {
        Registry current = memory;
        if (current != null) {
            return current;
        }
        synchronized (OfficialApps.class) {
            if (memory != null) {
                return memory;
            }
            Context app = context.getApplicationContext();
            Registry loaded = readCache(app);
            if (loaded == null) {
                loaded = readBundled(app);
            }
            if (loaded == null) {
                loaded = new Registry("", Collections.emptyList(),
                        Collections.emptyMap());
            }
            memory = loaded;
            refresh(app, null);
            return loaded;
        }
    }

    static Entry find(Context context, String packageName) {
        if (isEmpty(packageName)) {
            return null;
        }
        return get(context).apps.get(packageName);
    }

    /** True when the requested build is the one the registry marks as current. */
    static boolean matchesVersion(Entry entry, String versionName,
                                  long[] versionCodes) {
        if (entry == null) {
            return false;
        }
        if (!entry.latestOnly) {
            return true;
        }
        if (isEmpty(entry.latestVersionName)
                && entry.latestVersionCode <= 0) {
            return true;
        }
        if (!isEmpty(entry.latestVersionName)
                && entry.latestVersionName.equals(versionName)) {
            return true;
        }
        if (entry.latestVersionCode > 0 && versionCodes != null) {
            for (long code : versionCodes) {
                if (code == entry.latestVersionCode) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Fetches the registry and reports the current or refreshed copy. */
    static void refresh(Context context, Callback callback) {
        if (refreshing) {
            if (callback != null) {
                callback.onRegistry(memory);
            }
            return;
        }
        refreshing = true;
        Context app = context.getApplicationContext();
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            Registry result = null;
            String error = null;
            try {
                result = fetchRefresh(app);
            } catch (Exception failure) {
                error = failure.getMessage();
                HelperLog.error("Official app registry refresh failed", failure);
            }
            Registry current = result == null ? getWithoutRefresh(app) : result;
            if (result != null) {
                memory = result;
            }
            refreshing = false;
            if (callback != null) {
                Registry finalRegistry = current;
                String finalError = error;
                main.post(() -> {
                    if (finalRegistry != null) {
                        callback.onRegistry(finalRegistry);
                    } else {
                        callback.onError(finalError == null
                                ? "Official app registry is unavailable"
                                : finalError);
                    }
                });
            }
        }, "official-apps").start();
    }

    private static Registry fetchRefresh(Context context) throws Exception {
        File cache = new File(context.getCacheDir(), CACHE_NAME);
        String cachedJson = cache.isFile() ? readText(cache) : null;
        Request.Builder request = new Request.Builder()
                .url(INDEX_URL)
                .header("Accept", "application/json")
                .header("User-Agent", "Morphe-Download-Helper/3.3")
                .header("Cache-Control", "no-cache");
        String etag = readTextQuietly(new File(context.getCacheDir(), ETAG_NAME));
        if (!isEmpty(etag)) {
            request.header("If-None-Match", etag);
        }
        try (Response response = HTTP.newCall(request.build()).execute()) {
            if (response.code() == 304 && cachedJson != null) {
                return parse(cachedJson);
            }
            if (!response.isSuccessful()) {
                throw new IOException("HTTP " + response.code());
            }
            ResponseBody body = response.body();
            if (body == null) {
                throw new IOException("Empty response");
            }
            String json = body.string();
            Registry registry = parse(json);
            writeText(cache, json);
            String newEtag = response.header("ETag");
            if (!isEmpty(newEtag)) {
                writeText(new File(context.getCacheDir(), ETAG_NAME), newEtag);
            }
            return registry;
        }
    }

    static Registry parse(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        String updatedAt = root.optString("updatedAt", "");
        List<String> allowedHosts = new ArrayList<>();
        JSONArray hosts = root.optJSONArray("allowedHosts");
        if (hosts != null) {
            for (int i = 0; i < hosts.length(); i++) {
                String host = hosts.optString(i, "").trim().toLowerCase(Locale.US);
                if (!host.isEmpty()) {
                    allowedHosts.add(host);
                }
            }
        }
        Map<String, Entry> apps = new LinkedHashMap<>();
        JSONObject appObject = root.optJSONObject("apps");
        if (appObject != null) {
            java.util.Iterator<String> keys = appObject.keys();
            while (keys.hasNext()) {
                String packageName = keys.next();
                JSONObject item = appObject.optJSONObject(packageName);
                if (item == null || isEmpty(packageName)) {
                    continue;
                }
                String name = item.optString("name", packageName);
                String kind = item.optString("kind", "direct").toLowerCase(Locale.US);
                String url = item.optString("url", "").trim();
                String pageUrl = item.optString("pageUrl", "").trim();
                String pattern = item.optString("apkPattern", "").trim();
                if (pattern.length() > MAX_PATTERN_LENGTH) {
                    continue;
                }
                if ("page".equals(kind)) {
                    if (!isHttps(pageUrl) || isEmpty(pattern)) {
                        continue;
                    }
                } else {
                    kind = "direct";
                    if (!isHttps(url)) {
                        continue;
                    }
                }
                apps.put(packageName, new Entry(
                        packageName,
                        name,
                        kind,
                        url,
                        pageUrl,
                        pattern,
                        item.optBoolean("latestOnly", true),
                        item.optString("latestVersionName", ""),
                        item.optLong("latestVersionCode", 0L)
                ));
            }
        }
        return new Registry(updatedAt, allowedHosts, apps);
    }

    /** Resolves an entry to a direct HTTPS APK URL without downloading the APK. */
    static String resolveDownloadUrl(Context context, Entry entry)
            throws IOException {
        return resolveDownloadUrl(entry, get(context).allowedHosts);
    }

    static String resolveDownloadUrl(Entry entry, List<String> allowedHosts)
            throws IOException {
        if (entry == null) {
            throw new IOException("No official app entry");
        }
        if ("direct".equals(entry.kind)) {
            return requireAllowed(entry.url, allowedHosts);
        }
        String page = fetchText(entry.pageUrl);
        String candidate = extractApkUrl(entry.pageUrl, entry.apkPattern, page);
        return requireAllowed(candidate, allowedHosts);
    }

    static String extractApkUrl(String pageUrl, String pattern, String html)
            throws IOException {
        if (isEmpty(pattern) || isEmpty(html)) {
            throw new IOException("Official page has no APK pattern");
        }
        Matcher matcher;
        try {
            matcher = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE)
                    .matcher(html);
        } catch (Exception error) {
            throw new IOException("Invalid official APK pattern", error);
        }
        if (!matcher.find()) {
            throw new IOException("Official page did not expose an APK");
        }
        String value = matcher.groupCount() > 0
                ? matcher.group(1) : matcher.group(0);
        if (isEmpty(value)) {
            throw new IOException("Official page returned an empty APK link");
        }
        try {
            return new URI(pageUrl).resolve(value.trim()).toString();
        } catch (Exception error) {
            throw new IOException("Invalid official APK link", error);
        }
    }

    private static String requireAllowed(String url, List<String> allowedHosts)
            throws IOException {
        URI uri;
        try {
            uri = new URI(url);
        } catch (Exception error) {
            throw new IOException("Invalid official URL", error);
        }
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
            throw new IOException("Official source must use HTTPS");
        }
        String host = uri.getHost().toLowerCase(Locale.US);
        for (String allowed : allowedHosts) {
            if (host.equals(allowed) || host.endsWith("." + allowed)) {
                return uri.toString();
            }
        }
        throw new IOException("Official source host is not allowlisted: " + host);
    }

    private static String fetchText(String url) throws IOException {
        Request request = new Request.Builder()
                .url(url)
                .header("User-Agent", "Morphe-Download-Helper/3.3")
                .build();
        try (Response response = HTTP.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("HTTP " + response.code());
            }
            ResponseBody body = response.body();
            if (body == null) {
                throw new IOException("Empty response");
            }
            if (body.contentLength() > MAX_PAGE_BYTES) {
                throw new IOException("Official page is too large");
            }
            String text = body.string();
            if (text.length() > MAX_PAGE_BYTES) {
                throw new IOException("Official page is too large");
            }
            return text;
        }
    }

    private static Registry getWithoutRefresh(Context context) {
        Registry current = memory;
        if (current != null) {
            return current;
        }
        Registry loaded = readCache(context);
        if (loaded == null) {
            loaded = readBundled(context);
        }
        return loaded == null ? new Registry("", Collections.emptyList(),
                Collections.emptyMap()) : loaded;
    }

    private static Registry readCache(Context context) {
        File cache = new File(context.getCacheDir(), CACHE_NAME);
        if (!cache.isFile()) {
            return null;
        }
        try {
            return parse(readText(cache));
        } catch (Exception error) {
            return null;
        }
    }

    private static Registry readBundled(Context context) {
        try (InputStream input = context.getAssets().open(ASSET_NAME)) {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return parse(output.toString(StandardCharsets.UTF_8.name()));
        } catch (Exception error) {
            HelperLog.error("Bundled official app registry missing", error);
            return null;
        }
    }

    private static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static boolean isHttps(String value) {
        return !isEmpty(value)
                && value.toLowerCase(Locale.US).startsWith("https://");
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
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Could not create official registry cache");
        }
        File temporary = new File(file.getPath() + ".tmp");
        try (FileOutputStream output = new FileOutputStream(temporary)) {
            output.write(value.getBytes(StandardCharsets.UTF_8));
        }
        if (!temporary.renameTo(file)) {
            temporary.delete();
            throw new IOException("Could not replace official registry cache");
        }
    }
}
