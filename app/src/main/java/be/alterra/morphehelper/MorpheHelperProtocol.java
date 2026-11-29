package be.alterra.morphehelper;

import java.util.Locale;

/**
 * Pure helpers for Morphe's APK download-helper contract. Kept free of Android
 * types so the protocol rules can be unit-tested.
 */
final class MorpheHelperProtocol {

    static final String EXTRA_FORM_FACTOR =
            "app.morphe.manager.extra.FORM_FACTOR";
    static final String EXTRA_DEVICE_VERSION_CODE =
            "app.morphe.manager.extra.DEVICE_VERSION_CODE";
    static final String EXTRA_MIN_SDK =
            "app.morphe.manager.extra.MIN_SDK";
    static final String EXTRA_APP_COLOR =
            "app.morphe.manager.extra.APP_COLOR";
    static final String EXTRA_WEB_SEARCH_URL =
            "app.morphe.manager.extra.WEB_SEARCH_URL";

    static final String FORM_FACTOR_MOBILE = "mobile";

    private MorpheHelperProtocol() {
    }

    /**
     * Protocol 3 adds a form factor. Unknown or missing values are treated as a
     * phone app, which is what protocol 1 and 2 implicitly described.
     */
    static String normalizeFormFactor(String value) {
        if (value == null) {
            return FORM_FACTOR_MOBILE;
        }
        String normalized = value.trim().toLowerCase(Locale.US);
        if ("tv".equals(normalized)
                || "wearable".equals(normalized)
                || "automotive".equals(normalized)) {
            return normalized;
        }
        return FORM_FACTOR_MOBILE;
    }

    /** The device-specific build code wins over the broader version-code list. */
    static long[] preferredVersionCodes(long[] requestCodes, long deviceVersionCode) {
        return deviceVersionCode > 0
                ? new long[]{deviceVersionCode} : requestCodes;
    }

    /** True when the build's minimum SDK is unknown or supported by this device. */
    static boolean supportsDevice(int minSdk, int deviceSdk) {
        return minSdk <= 0 || minSdk <= deviceSdk;
    }
}
