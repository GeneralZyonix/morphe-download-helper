package be.alterra.morphehelper;

import android.content.Intent;

/**
 * Parsed download request from Morphe. Protocol 1 and 2 only send the core
 * fields; protocol 3 adds form factor, a device build code, a minimum SDK, an
 * app color, and Morphe's own web-search URL.
 *
 * <p>Kept separate from {@link DownloadActivity} so the request contract can be
 * read and tested without starting an activity.
 */
final class MorpheRequest {

    static final String EXTRA_PACKAGE_NAME =
            "app.morphe.manager.extra.PACKAGE_NAME";
    static final String EXTRA_APP_NAME = "app.morphe.manager.extra.APP_NAME";
    static final String EXTRA_VERSION_NAME =
            "app.morphe.manager.extra.VERSION_NAME";
    static final String EXTRA_VERSION_CODES =
            "app.morphe.manager.extra.VERSION_CODES";
    static final String EXTRA_FILE_TYPE = "app.morphe.manager.extra.FILE_TYPE";
    static final String EXTRA_ALLOW_SPLIT_ARCHIVE =
            "app.morphe.manager.extra.ALLOW_SPLIT_ARCHIVE";
    static final String EXTRA_FALLBACK_WEB_URL =
            "app.morphe.manager.extra.FALLBACK_WEB_URL";
    static final String EXTRA_PROTOCOL_VERSION =
            "app.morphe.manager.extra.PROTOCOL_VERSION";
    static final String EXTRA_SUPPORTED_ABIS =
            "app.morphe.manager.extra.SUPPORTED_ABIS";

    final String packageName;
    final String appName;
    final String version;
    final long[] versionCodes;
    final String fileType;
    final String[] abis;
    final int protocolVersion;
    final String fallbackUrl;
    final boolean allowSplitArchive;
    final String formFactor;
    final long deviceVersionCode;
    final int minSdk;
    final int appColor;
    final String webSearchUrl;

    MorpheRequest(String packageName, String appName, String version,
                  long[] versionCodes, String fileType, String[] abis,
                  int protocolVersion, String fallbackUrl,
                  boolean allowSplitArchive, String rawFormFactor,
                  long deviceVersionCode, int minSdk, int appColor,
                  String webSearchUrl) {
        this.packageName = packageName;
        this.appName = appName;
        this.version = version;
        this.versionCodes = versionCodes;
        this.fileType = fileType;
        this.abis = abis;
        this.protocolVersion = protocolVersion;
        this.fallbackUrl = fallbackUrl;
        this.allowSplitArchive = allowSplitArchive;
        this.formFactor = MorpheHelperProtocol.normalizeFormFactor(
                rawFormFactor);
        this.deviceVersionCode = deviceVersionCode;
        this.minSdk = minSdk;
        this.appColor = appColor;
        this.webSearchUrl = webSearchUrl;
    }

    /** Reads the extras without changing any of them. */
    static MorpheRequest from(Intent intent) {
        return new MorpheRequest(
                intent.getStringExtra(EXTRA_PACKAGE_NAME),
                intent.getStringExtra(EXTRA_APP_NAME),
                intent.getStringExtra(EXTRA_VERSION_NAME),
                intent.getLongArrayExtra(EXTRA_VERSION_CODES),
                intent.getStringExtra(EXTRA_FILE_TYPE),
                intent.getStringArrayExtra(EXTRA_SUPPORTED_ABIS),
                intent.getIntExtra(EXTRA_PROTOCOL_VERSION, 0),
                intent.getStringExtra(EXTRA_FALLBACK_WEB_URL),
                intent.getBooleanExtra(EXTRA_ALLOW_SPLIT_ARCHIVE, false),
                intent.getStringExtra(MorpheHelperProtocol.EXTRA_FORM_FACTOR),
                intent.getLongExtra(
                        MorpheHelperProtocol.EXTRA_DEVICE_VERSION_CODE, -1),
                intent.getIntExtra(MorpheHelperProtocol.EXTRA_MIN_SDK, -1),
                intent.getIntExtra(MorpheHelperProtocol.EXTRA_APP_COLOR, 0),
                intent.getStringExtra(MorpheHelperProtocol.EXTRA_WEB_SEARCH_URL));
    }

    boolean isProtocol3OrNewer() {
        return protocolVersion >= 3;
    }

    boolean isNonPhone() {
        return !MorpheHelperProtocol.FORM_FACTOR_MOBILE.equals(formFactor);
    }

    /** The device build code wins over the broader list when Morphe sent one. */
    long[] validationCodes() {
        return MorpheHelperProtocol.preferredVersionCodes(
                versionCodes, deviceVersionCode);
    }

    boolean supportsDevice(int deviceSdk) {
        return MorpheHelperProtocol.supportsDevice(minSdk, deviceSdk);
    }
}
