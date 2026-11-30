package be.alterra.morphehelper;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.json.JSONObject;

/** Persisted success/failure counts and last result for each download source. */
final class SourceHealth {

    private static final String PREFS = "source_health";

    private SourceHealth() {
    }

    static final class Stats {
        final int successes;
        final int failures;
        final long lastAttempt;
        final long lastSuccess;
        final long lastFailure;
        final long lastDurationMs;
        final String message;

        Stats(int successes, int failures, long lastAttempt,
              long lastSuccess, long lastFailure, long lastDurationMs,
              String message) {
            this.successes = successes;
            this.failures = failures;
            this.lastAttempt = lastAttempt;
            this.lastSuccess = lastSuccess;
            this.lastFailure = lastFailure;
            this.lastDurationMs = lastDurationMs;
            this.message = message == null ? "" : message;
        }

        int total() {
            return successes + failures;
        }

        int successRate() {
            int total = total();
            return total == 0 ? 0 : Math.round(successes * 100f / total);
        }
    }

    static void record(Context context, String key, boolean ok, String message) {
        record(context, key, ok, message, 0L);
    }

    static void record(Context context, String key, boolean ok, String message,
                       long durationMs) {
        if (TextUtils.isEmpty(key)) {
            return;
        }
        Stats old = stats(context, key);
        long now = System.currentTimeMillis();
        JSONObject object = new JSONObject();
        try {
            object.put("ok", old.successes + (ok ? 1 : 0));
            object.put("fail", old.failures + (ok ? 0 : 1));
            object.put("last", now);
            object.put("lastOk", ok ? now : old.lastSuccess);
            object.put("lastFail", ok ? old.lastFailure : now);
            object.put("ms", durationMs > 0 ? durationMs : old.lastDurationMs);
            object.put("msg", message == null ? "" : message);
        } catch (Exception ignored) {
            // Plain counters and strings cannot fail to serialize.
        }
        prefs(context).edit().putString(key, object.toString()).apply();
    }

    static Stats stats(Context context, String key) {
        String raw = prefs(context).getString(key, null);
        if (TextUtils.isEmpty(raw)) {
            return empty();
        }
        if (raw.startsWith("{")) {
            try {
                JSONObject object = new JSONObject(raw);
                return new Stats(
                        object.optInt("ok"),
                        object.optInt("fail"),
                        object.optLong("last"),
                        object.optLong("lastOk"),
                        object.optLong("lastFail"),
                        object.optLong("ms"),
                        object.optString("msg"));
            } catch (Exception ignored) {
                return empty();
            }
        }
        // Legacy "1|timestamp|message" value from earlier releases.
        String[] parts = raw.split("\\|", 3);
        if (parts.length < 2) {
            return empty();
        }
        boolean ok = "1".equals(parts[0]);
        long when;
        try {
            when = Long.parseLong(parts[1]);
        } catch (Exception ignored) {
            when = 0;
        }
        return new Stats(ok ? 1 : 0, ok ? 0 : 1, when,
                ok ? when : 0, ok ? 0 : when, 0,
                parts.length > 2 ? parts[2] : "");
    }

    static String summary(Context context, String key) {
        Stats stats = stats(context, key);
        if (stats.total() == 0) {
            return context.getString(R.string.source_health_not_tested);
        }
        StringBuilder value = new StringBuilder();
        value.append(stats.lastFailure >= stats.lastSuccess
                ? context.getString(R.string.source_health_failed)
                : context.getString(R.string.common_ok));
        if (stats.total() >= 3) {
            value.append(" \u2022 ")
                    .append(context.getString(R.string.source_health_rate,
                            stats.successRate(), stats.successes,
                            stats.total()));
        }
        if (!TextUtils.isEmpty(stats.message)) {
            value.append(" (").append(stats.message).append(')');
        }
        if (stats.lastAttempt > 0) {
            value.append(" \u2022 ").append(
                    PatchSourceCatalog.formatRelativeDate(
                            context, stats.lastAttempt));
        }
        return value.toString();
    }

    static void clear(Context context) {
        prefs(context).edit().clear().apply();
    }

    private static Stats empty() {
        return new Stats(0, 0, 0, 0, 0, 0, "");
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
