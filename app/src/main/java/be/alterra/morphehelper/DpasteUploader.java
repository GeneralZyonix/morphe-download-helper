package be.alterra.morphehelper;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Uploads the sanitized helper log to dpaste.com.
 *
 * <p>dpaste's API v2 needs no account or API key. Anonymous pastes are unlisted
 * and expire automatically; this app requests the shortest useful retention
 * period of 7 days. The raw log is never sent: content is always passed through
 * {@link LogSanitizer#sanitizeForExport(String)} first.</p>
 */
final class DpasteUploader {

    static final String API_URL = "https://dpaste.com/api/v2/";
    static final String PUBLIC_URL_PREFIX = "https://dpaste.com/";
    static final String TITLE = "Morphe Download Helper log";
    static final int EXPIRY_DAYS = 7;
    static final int MAX_CONTENT_BYTES = 1024 * 1024;

    /*
     * dpaste asks automated clients to identify themselves and rate-limits
     * requests to one per second. The UI only allows one upload at a time;
     * disabling OkHttp's automatic retries avoids creating a duplicate paste
     * when a response is lost.
     */
    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(false)
            .connectTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .build();

    private DpasteUploader() {
    }

    /** Sanitizes {@code rawLog} and returns the public dpaste link. */
    static String upload(String rawLog) throws IOException {
        return uploadTo(API_URL, rawLog, TITLE);
    }

    /** Package-visible entry point so JVM tests can target a local server. */
    static String uploadTo(String endpoint, String rawLog, String title)
            throws IOException {
        String content = prepareContent(rawLog);
        String pasteTitle = title == null || title.trim().isEmpty()
                ? TITLE : title.trim();
        FormBody form = new FormBody.Builder()
                .add("content", content)
                .add("syntax", "text")
                .add("title", pasteTitle)
                .add("expiry_days", String.valueOf(EXPIRY_DAYS))
                .build();
        Request request = new Request.Builder()
                .url(endpoint)
                .header("User-Agent", userAgent())
                .header("Accept", "text/plain")
                .post(form)
                .build();
        try (Response response = HTTP.newCall(request).execute()) {
            ResponseBody body = response.body();
            String text = body == null ? "" : body.string();
            if (response.code() != 201) {
                throw httpError(response.code());
            }
            return uploadedUrl(text, response.header("Location"));
        }
    }

    /** Redacts the raw log and enforces dpaste's 1 MB paste limit. */
    static String prepareContent(String rawLog) throws IOException {
        if (rawLog == null || rawLog.trim().isEmpty()) {
            throw new IOException("The log is empty");
        }
        String sanitized = LogSanitizer.sanitizeForExport(rawLog);
        if (sanitized.trim().isEmpty()) {
            throw new IOException("The log is empty");
        }
        if (sanitized.getBytes(StandardCharsets.UTF_8).length > MAX_CONTENT_BYTES) {
            throw new IOException("The log is too large for dpaste");
        }
        return sanitized;
    }

    private static String uploadedUrl(String body, String location)
            throws IOException {
        String fromBody = validPasteUrl(body);
        if (fromBody != null) {
            return fromBody;
        }
        String fromLocation = validPasteUrl(location);
        if (fromLocation != null) {
            return fromLocation;
        }
        throw new IOException("dpaste did not return a link");
    }

    private static String validPasteUrl(String value) {
        if (value == null) {
            return null;
        }
        String candidate = value.trim();
        if (candidate.isEmpty() || candidate.length() > 300
                || candidate.indexOf('\n') >= 0 || candidate.indexOf('\r') >= 0) {
            return null;
        }
        try {
            URI uri = new URI(candidate);
            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || uri.getUserInfo() != null || uri.getPort() != -1) {
                return null;
            }
            String host = uri.getHost();
            if (host == null || !"dpaste.com".equals(host.toLowerCase(Locale.US))) {
                return null;
            }
            String path = uri.getPath();
            if (path == null || path.length() < 2 || "/".equals(path)) {
                return null;
            }
            return candidate;
        } catch (URISyntaxException ignored) {
            return null;
        }
    }

    private static IOException httpError(int code) {
        if (code == 429) {
            return new IOException("dpaste rate limit reached; try again in a moment");
        }
        if (code == 413) {
            return new IOException("The log is too large for dpaste");
        }
        if (code >= 500) {
            return new IOException("dpaste is temporarily unavailable (HTTP "
                    + code + ")");
        }
        return new IOException("dpaste rejected the upload (HTTP " + code + ")");
    }

    private static String userAgent() {
        String version = BuildConfig.VERSION_NAME;
        return "Morphe-Download-Helper/" + version + " (Android)";
    }
}
