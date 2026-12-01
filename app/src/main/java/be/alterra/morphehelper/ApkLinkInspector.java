package be.alterra.morphehelper;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Build;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Downloads a direct APK URL and reads its package, display name and icon so
 * the manual-link dialog can pre-fill them. This is intentionally limited to
 * plain APK files; split archives would need their base APK extracted first.
 */
final class ApkLinkInspector {

    static final class Result {
        final String packageName;
        final String label;
        final Bitmap icon;

        Result(String packageName, String label, Bitmap icon) {
            this.packageName = packageName;
            this.label = label;
            this.icon = icon;
        }
    }

    private static final long MAX_BYTES = 300L * 1024L * 1024L;
    private static final Pattern RELEASE_VERSION = Pattern.compile(
            "(?i)/(?:releases/tag|-/releases|releases/download)/([^/?#]+)");
    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(90, java.util.concurrent.TimeUnit.SECONDS)
            .build();

    private ApkLinkInspector() {
    }

    static Result inspect(Context context, String url) throws IOException {
        if (url == null || !url.toLowerCase(Locale.US).startsWith("https://")) {
            throw new IOException("Only HTTPS links can be inspected");
        }
        String downloadUrl = resolveDownloadUrl(url);

        File dir = new File(context.getCacheDir(), "link-inspect");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Could not create the inspection cache");
        }
        File temp = File.createTempFile("inspect-", ".apk", dir);
        try {
            Request request = new Request.Builder()
                    .url(downloadUrl)
                    .header("User-Agent", "Morphe-Download-Helper")
                    .build();
            try (Response response = HTTP.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new IOException("HTTP " + response.code());
                }
                ResponseBody body = response.body();
                if (body == null) {
                    throw new IOException("Empty response");
                }
                long expected = body.contentLength();
                if (expected > MAX_BYTES) {
                    throw new IOException("File is too large to inspect");
                }
                long total = 0;
                try (InputStream input = body.byteStream();
                     OutputStream output = new FileOutputStream(temp)) {
                    byte[] buffer = new byte[64 * 1024];
                    int read;
                    while ((read = input.read(buffer)) != -1) {
                        total += read;
                        if (total > MAX_BYTES) {
                            throw new IOException("File is too large to inspect");
                        }
                        output.write(buffer, 0, read);
                    }
                }
            }

            PackageManager manager = context.getPackageManager();
            PackageInfo info = manager.getPackageArchiveInfo(
                    temp.getAbsolutePath(), PackageManager.GET_META_DATA);
            if (info == null || info.applicationInfo == null) {
                throw new IOException("Not a readable APK");
            }
            ApplicationInfo app = info.applicationInfo;
            app.sourceDir = temp.getAbsolutePath();
            app.publicSourceDir = temp.getAbsolutePath();
            String label;
            try {
                label = String.valueOf(app.loadLabel(manager)).trim();
            } catch (Exception ignored) {
                label = info.packageName;
            }
            if (label.isEmpty()) {
                label = info.packageName;
            }
            Bitmap icon = null;
            try {
                icon = toBitmap(app.loadIcon(manager), 96);
            } catch (Exception ignored) {
            }
            return new Result(info.packageName, label, icon);
        } finally {
            //noinspection ResultOfMethodCallIgnored
            temp.delete();
        }
    }

    private static String resolveDownloadUrl(String url) throws IOException {
        String lower = url.toLowerCase(Locale.US);
        String path = lower.split("[?#]", 2)[0];
        if (path.endsWith(".apk")) {
            return url;
        }
        if (path.endsWith(".xapk") || path.endsWith(".apks") || path.endsWith(".apkm")) {
            throw new IOException("Split archives are not supported");
        }
        ReleaseRepo repo = ReleaseRepo.parse(url);
        if (repo == null) {
            throw new IOException("Not a direct APK or repository release URL");
        }
        String version = "";
        Matcher matcher = RELEASE_VERSION.matcher(url);
        if (matcher.find()) {
            try {
                version = URLDecoder.decode(matcher.group(1), "UTF-8");
            } catch (Exception ignored) {
                version = matcher.group(1);
            }
        }
        List<GitHubReleaseResolver.Candidate> candidates =
                GitHubReleaseResolver.findInRepo(repo.canonical, version, "apk",
                        Build.SUPPORTED_ABIS, "");
        if (candidates.isEmpty()) {
            throw new IOException("No APK asset found in that release");
        }
        return candidates.get(0).assetUrl;
    }

    private static Bitmap toBitmap(Drawable drawable, int size) {
        if (drawable == null) {
            return null;
        }
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, size, size);
        drawable.draw(canvas);
        return bitmap;
    }
}
