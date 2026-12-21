package be.alterra.morphehelper;

import android.content.Context;

import java.util.Set;
import java.util.TreeSet;

/**
 * Package names the user manually marked as patched. Kept separately from
 * automatic clone detection and only included in settings backups when the
 * user opts in.
 */
final class ManualPatchStore {

    private static final String PREFS = "manual_patch_marks";
    private static final String KEY_PACKAGES = "packages";
    private static final int MAX_PACKAGES = 500;

    private ManualPatchStore() {
    }

    static Set<String> marked(Context context) {
        String raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_PACKAGES, "");
        return parseLines(raw);
    }

    static Set<String> parseLines(String raw) {
        Set<String> result = new TreeSet<>();
        if (raw == null || raw.isEmpty()) {
            return result;
        }
        for (String value : raw.split("\\n")) {
            addValid(result, value);
            if (result.size() >= MAX_PACKAGES) {
                break;
            }
        }
        return result;
    }

    static Set<String> parseCommaSeparated(String raw) {
        Set<String> result = new TreeSet<>();
        if (raw == null || raw.isEmpty()) {
            return result;
        }
        for (String value : raw.split(",")) {
            addValid(result, value);
            if (result.size() >= MAX_PACKAGES) {
                break;
            }
        }
        return result;
    }

    static String serialize(Set<String> packages) {
        StringBuilder result = new StringBuilder();
        if (packages != null) {
            for (String packageName : new TreeSet<>(packages)) {
                if (result.length() > 0) {
                    result.append('\n');
                }
                result.append(packageName);
            }
        }
        return result.toString();
    }

    private static void addValid(Set<String> result, String value) {
        if (value == null) {
            return;
        }
        String packageName = value.trim();
        if (AppSettings.isValidPackageName(packageName)) {
            result.add(packageName);
        }
    }

    /** Updates one package and returns the new marked state. */
    static boolean setMarked(Context context, String packageName, boolean marked) {
        if (packageName == null || !AppSettings.isValidPackageName(packageName)) {
            return false;
        }
        String normalized = packageName.trim();
        Set<String> packages = marked(context);
        boolean changed = marked ? packages.add(normalized) : packages.remove(normalized);
        if (changed) {
            write(context, packages);
        }
        return marked;
    }

    static void replaceAll(Context context, Iterable<String> packages) {
        Set<String> replacement = new TreeSet<>();
        if (packages != null) {
            for (String value : packages) {
                addValid(replacement, value);
                if (replacement.size() >= MAX_PACKAGES) {
                    break;
                }
            }
        }
        write(context, replacement);
    }

    private static void write(Context context, Set<String> packages) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_PACKAGES, serialize(packages))
                .apply();
    }
}
