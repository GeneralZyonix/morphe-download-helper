package be.alterra.morphehelper;

import java.net.URLDecoder;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Small, testable rules used by the fast source probes. */
final class SourceProbeRules {

    private SourceProbeRules() {
    }

    /** True when a probe response looks like an APK/XAPK rather than an HTML page. */
    static boolean looksLikeApk(String contentType, String disposition) {
        String type = contentType == null ? "" : contentType.toLowerCase(Locale.US);
        String name = disposition == null ? "" : disposition.toLowerCase(Locale.US);
        if (name.contains(".apk") || name.contains(".xapk")
                || name.contains(".apks") || name.contains(".apkm")) {
            return true;
        }
        return type.contains("android.package-archive")
                || type.contains("application/octet-stream")
                || type.contains("binary/octet-stream");
    }

    /**
     * True when APKCube's server-rendered HTML is a definitive no-match page.
     * A verification/download marker makes the page ambiguous, so it is left
     * to the normal WebView flow.
     */
    static boolean apkCubeHtmlNoMatch(String html) {
        if (html == null || html.isEmpty()) {
            return false;
        }
        String lower = html.toLowerCase(Locale.US);
        boolean hasDownloadMarker = lower.contains("/download?")
                || lower.contains("download.php")
                || lower.contains("verify to download")
                || lower.contains("checking your browser")
                || lower.contains("turnstile")
                || lower.contains("captcha");
        if (hasDownloadMarker) {
            return false;
        }
        return lower.contains("no match")
                || lower.contains("hold that package")
                || lower.contains("in the catalog");
    }

    /** True when a file name is a split APK bundle rather than a standalone APK. */
    static boolean isSplitArchiveName(String name) {
        if (name == null) {
            return false;
        }
        String lower = name.toLowerCase(Locale.US);
        return lower.endsWith(".apks") || lower.endsWith(".xapk")
                || lower.endsWith(".apkm");
    }

    /**
     * Extracts the plain filename from a Content-Disposition header. The header
     * can carry a quoted filename followed by {@code filename*=} and other
     * parameters; taking everything after {@code filename=} would fold those
     * parameters into the local name.
     */
    static String dispositionFilename(String disposition) {
        if (disposition == null || disposition.isEmpty()) {
            return "";
        }
        int start = disposition.toLowerCase(Locale.US).indexOf("filename=");
        if (start < 0) {
            return "";
        }
        String value = disposition.substring(start + 9).trim();
        if (value.startsWith("\"")) {
            int end = value.indexOf('"', 1);
            return end > 1 ? value.substring(1, end) : value.substring(1);
        }
        int semicolon = value.indexOf(';');
        if (semicolon >= 0) {
            value = value.substring(0, semicolon);
        }
        return value.trim();
    }

    /**
     * True when an APKCube navigation is the actual download file. APKCube's
     * file CDN hides the extension in the Content-Disposition parameter, for
     * example {@code /f/<token>?d=attachment%3B+filename%3D%22app.apks%22},
     * so checking only the URL path misses the download.
     */
    static boolean apkCubeDownloadUrl(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        String lower = url.toLowerCase(Locale.US);
        int query = lower.indexOf('?');
        String path = query >= 0 ? lower.substring(0, query) : lower;
        if (path.endsWith(".apk") || path.endsWith(".xapk")
                || path.endsWith(".apks") || path.endsWith(".apkm")) {
            return true;
        }
        if (query < 0) {
            return false;
        }
        String parameters = lower.substring(query + 1);
        return (parameters.contains("filename")
                || parameters.contains("attachment"))
                && (parameters.contains(".apk")
                || parameters.contains(".xapk")
                || parameters.contains(".apks")
                || parameters.contains(".apkm"));
    }

    /**
     * Reads the app version embedded in an APKCube captured filename, such as
     * {@code 17TRACK-Package-Tracker_3.1.6988_apkcube.apks}. Returns an empty
     * string when the URL carries no dotted version.
     */
    static String apkCubeVersionFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return "";
        }
        String decoded;
        try {
            decoded = URLDecoder.decode(url, "UTF-8");
        } catch (Exception ignored) {
            decoded = url;
        }
        Matcher filename = Pattern.compile(
                "(?i)filename\\*?=(?:UTF-8'')?\"?([^\";?&]+)")
                .matcher(decoded);
        if (!filename.find()) {
            return "";
        }
        Matcher version = Pattern.compile("(\\d+(?:\\.\\d+)+)")
                .matcher(filename.group(1));
        return version.find() ? version.group(1) : "";
    }

    /** True when two version labels match, ignoring a leading v and case. */
    static boolean versionsMatch(String first, String second) {
        String a = normalizeVersion(first);
        String b = normalizeVersion(second);
        return a.isEmpty() || b.isEmpty() || a.equalsIgnoreCase(b);
    }

    private static String normalizeVersion(String value) {
        if (value == null) {
            return "";
        }
        String result = value.trim();
        while (result.startsWith("v") || result.startsWith("V")) {
            result = result.substring(1);
        }
        return result;
    }

    /**
     * True when an APKMirror HTTP failure should hand off to the WebView.
     * Cloudflare can challenge or block the HTTP client even when the WebView
     * can still load the verification page; timeouts and connection failures
     * are treated the same way so the user gets a chance to verify.
     */
    static boolean apkMirrorWebFallback(String errorMessage) {
        if (errorMessage == null) {
            return false;
        }
        if (errorMessage.contains("HTTP 403")) {
            return true;
        }
        String lower = errorMessage.toLowerCase(Locale.US);
        return lower.contains("timeout") || lower.contains("timed out")
                || lower.contains("connection") || lower.contains("connect")
                || lower.contains("network") || lower.contains("socket")
                || lower.contains("ssl") || lower.contains("unknown host")
                || lower.contains("unknownhost")
                || lower.contains("unable to resolve host");
    }
}
