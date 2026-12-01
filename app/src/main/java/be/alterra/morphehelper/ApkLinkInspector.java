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
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Downloads a direct APK or split archive and reads the package, display name
 * and icon so the manual-link dialog can pre-fill them. Split archives are
 * inspected by extracting their base APK first.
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
        File temp = File.createTempFile("inspect-", ".bin", dir);
        File baseApk = null;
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

            Result result = parseApk(context, temp);
            if (result == null) {
                // A split archive is a zip whose base APK carries the manifest.
                baseApk = File.createTempFile("inspect-base-", ".apk", dir);
                extractBaseApk(temp, baseApk);
                result = parseApk(context, baseApk);
            }
            if (result == null) {
                throw new IOException("Not a readable APK");
            }
            return result;
        } finally {
            //noinspection ResultOfMethodCallIgnored
            temp.delete();
            if (baseApk != null) {
                //noinspection ResultOfMethodCallIgnored
                baseApk.delete();
            }
        }
    }

    /** Reads package metadata from a plain APK, or null when it is not an APK. */
    private static Result parseApk(Context context, File apk) {
        PackageManager manager = context.getPackageManager();
        PackageInfo info = manager.getPackageArchiveInfo(
                apk.getAbsolutePath(), PackageManager.GET_META_DATA);
        if (info == null || info.applicationInfo == null) {
            return null;
        }
        ApplicationInfo app = info.applicationInfo;
        app.sourceDir = apk.getAbsolutePath();
        app.publicSourceDir = apk.getAbsolutePath();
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
    }

    /** True for the archive formats that contain a base APK plus splits. */
    static boolean isSplitArchive(String url) {
        String path = pathOf(url);
        return path.endsWith(".xapk") || path.endsWith(".apks")
                || path.endsWith(".apkm");
    }

    /** Lower-case URL path without the scheme, query or fragment. */
    private static String pathOf(String url) {
        try {
            String path = new java.net.URI(url).getPath();
            return path == null ? "" : path.toLowerCase(Locale.US);
        } catch (Exception ignored) {
            return url.toLowerCase(Locale.US).split("[?#]", 2)[0];
        }
    }

    /**
     * Copies the base APK out of an XAPK/APKS/APKM archive. The base APK has
     * the package manifest and the app icon; the config splits are not needed
     * just to read metadata.
     */
    private static void extractBaseApk(File archive, File target)
            throws IOException {
        try (ZipFile zip = new ZipFile(archive)) {
            String name = findBaseApkEntry(zip);
            if (name == null) {
                throw new IOException("No base APK in split archive");
            }
            ZipEntry entry = zip.getEntry(name);
            if (entry == null) {
                throw new IOException("No base APK in split archive");
            }
            try (InputStream input = zip.getInputStream(entry);
                 OutputStream output = new FileOutputStream(target)) {
                byte[] buffer = new byte[64 * 1024];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    output.write(buffer, 0, read);
                }
            }
        }
    }

    /** Finds the best metadata-bearing APK entry in a split archive. */
    static String findBaseApkEntry(ZipFile zip) {
        String nestedBase = null;
        String master = null;
        String universal = null;
        String first = null;
        Enumeration<? extends ZipEntry> entries = zip.entries();
        while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            if (entry.isDirectory()) {
                continue;
            }
            String name = entry.getName();
            String lower = name.toLowerCase(Locale.US);
            if (!lower.endsWith(".apk")) {
                continue;
            }
            String file = lower.substring(lower.lastIndexOf('/') + 1);
            if ("base.apk".equals(file)) {
                if (!lower.contains("/")) {
                    return name;
                }
                if (nestedBase == null) {
                    nestedBase = name;
                }
            } else if ("base-master.apk".equals(file)) {
                if (master == null) {
                    master = name;
                }
            } else if ("universal.apk".equals(file)) {
                if (universal == null) {
                    universal = name;
                }
            } else if (first == null && !file.startsWith("config.")) {
                first = name;
            }
        }
        if (nestedBase != null) {
            return nestedBase;
        }
        if (master != null) {
            return master;
        }
        if (universal != null) {
            return universal;
        }
        return first;
    }

    /**
     * Distinguishes a direct file/API endpoint from a repository root or
     * release page. Direct links are returned as-is; repository links are
     * resolved to their best APK asset.
     */
    static boolean looksLikeDirectFile(String url) {
        String path = pathOf(url);
        if (path.endsWith(".apk") || isSplitArchive(url)) {
            return true;
        }
        if (path.contains("/api/") || path.contains("/download/")
                || path.contains("/files/")) {
            return true;
        }
        if (path.contains("/releases") || path.contains("/tags")) {
            return false;
        }
        String host;
        try {
            host = new java.net.URI(url).getHost();
        } catch (Exception ignored) {
            host = null;
        }
        host = host == null ? "" : host.toLowerCase(Locale.US);
        if (host.equals("github.com") || host.equals("www.github.com")
                || host.equals("gitlab.com") || host.equals("www.gitlab.com")
                || host.equals("codeberg.org")
                || host.equals("www.codeberg.org")) {
            return false;
        }
        String trimmed = path.replaceAll("^/+|/+$", "");
        return trimmed.split("/").length > 2;
    }

    private static String resolveDownloadUrl(String url) throws IOException {
        if (looksLikeDirectFile(url)) {
            return url;
        }
        ReleaseRepo repo = ReleaseRepo.parse(url);
        if (repo == null) {
            return url;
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
                GitHubReleaseResolver.findInRepo(repo.canonical, version, "",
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
