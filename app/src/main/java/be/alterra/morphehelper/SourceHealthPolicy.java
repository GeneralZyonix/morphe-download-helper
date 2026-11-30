package be.alterra.morphehelper;

import java.util.Locale;

/**
 * Rules for pausing a source after repeated connection failures.
 *
 * <p>Only transport-level failures count. A source that simply does not have
 * the requested package, returns a version mismatch, or is cancelled by the
 * user stays enabled; otherwise a healthy source would be paused just for
 * missing an app.</p>
 */
final class SourceHealthPolicy {

    /** Consecutive transport failures before a source is paused. */
    static final int PAUSE_THRESHOLD = 5;

    private SourceHealthPolicy() {
    }

    static boolean shouldPause(int consecutiveFailures) {
        return consecutiveFailures >= PAUSE_THRESHOLD;
    }

    static boolean isTransportFailure(String message) {
        if (message == null) {
            return false;
        }
        String value = message.toLowerCase(Locale.US);
        if (value.isEmpty()
                || value.contains("cancel")
                || value.contains("interrupt")
                || value.contains("not found")
                || value.contains("no versions")
                || value.contains("no matching")
                || value.contains("mismatch")
                || value.contains("different package")
                || value.contains("http 404")) {
            return false;
        }
        String[] needles = {
                "timeout",
                "timed out",
                "failed to connect",
                "connectexception",
                "connection refused",
                "connection reset",
                "connection aborted",
                "software caused connection abort",
                "unable to resolve host",
                "unknownhost",
                "no address associated with hostname",
                "network is unreachable",
                "no route to host",
                "dns",
                "ssl",
                "certificate",
                "handshake",
                "http 429",
                "http 500",
                "http 502",
                "http 503",
                "http 504",
                "unexpected end of stream",
                "broken pipe",
                "eofexception"
        };
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
