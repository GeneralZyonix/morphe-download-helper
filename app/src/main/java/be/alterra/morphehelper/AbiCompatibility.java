package be.alterra.morphehelper;

import java.util.Collection;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/** Pure ABI name and compatibility helpers used by source selection and validation. */
final class AbiCompatibility {

    private static final Pattern ARM64 =
            Pattern.compile("(?<![a-z0-9])arm64[-_]v8a(?![a-z0-9])");
    private static final Pattern ARM_V7A =
            Pattern.compile("(?<![a-z0-9])armeabi[-_]v7a(?![a-z0-9])");
    private static final Pattern X86_64 =
            Pattern.compile("(?<![a-z0-9])x86_64(?![a-z0-9])");
    private static final Pattern X86 =
            Pattern.compile("(?<![a-z0-9])x86(?![a-z0-9_])");

    private AbiCompatibility() {
    }

    /** Returns the ABI encoded in a split/asset entry name, or an empty string. */
    static String abiInName(String name) {
        if (name == null || name.isEmpty()) {
            return "";
        }
        String lower = name.toLowerCase(Locale.US);
        if (ARM64.matcher(lower).find()) {
            return "arm64-v8a";
        }
        if (ARM_V7A.matcher(lower).find()) {
            return "armeabi-v7a";
        }
        if (X86_64.matcher(lower).find()) {
            return "x86_64";
        }
        if (X86.matcher(lower).find()) {
            return "x86";
        }
        return "";
    }

    static String normalize(String abi) {
        return abi == null ? "" : abi.trim().toLowerCase(Locale.US);
    }

    /**
     * True when an APK/archive with the given native ABIs can run on the
     * device. Empty native ABIs means the file has no native libraries, so it
     * is compatible. Unknown device ABIs also avoid a false rejection.
     */
    static boolean isCompatible(Set<String> nativeAbis, String[] deviceAbis) {
        if (nativeAbis == null || nativeAbis.isEmpty()) {
            return true;
        }
        boolean deviceKnown = false;
        if (deviceAbis != null) {
            for (String deviceAbi : deviceAbis) {
                if (!normalize(deviceAbi).isEmpty()) {
                    deviceKnown = true;
                    break;
                }
            }
        }
        if (!deviceKnown) {
            return true;
        }
        for (String nativeAbi : nativeAbis) {
            String candidate = normalize(nativeAbi);
            if (candidate.isEmpty()) {
                continue;
            }
            for (String deviceAbi : deviceAbis) {
                if (candidate.equals(normalize(deviceAbi))) {
                    return true;
                }
            }
        }
        return false;
    }

    static String summarize(Collection<String> abis) {
        if (abis == null || abis.isEmpty()) {
            return "none";
        }
        TreeSet<String> sorted = new TreeSet<>();
        for (String abi : abis) {
            String normalized = normalize(abi);
            if (!normalized.isEmpty()) {
                sorted.add(normalized);
            }
        }
        return sorted.isEmpty() ? "none" : String.join(", ", sorted);
    }
}
