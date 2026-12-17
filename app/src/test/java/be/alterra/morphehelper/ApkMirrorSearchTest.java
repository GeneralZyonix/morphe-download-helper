package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** JVM tests for the APKMirror search-result scoring and page checks. */
public class ApkMirrorSearchTest {

    private static String link(String href, String text) {
        return "<a class=\"fontBlack\" href=\"" + href + "\">" + text + "</a>";
    }

    private static String variantRow(String href, String abi, String minAndroid) {
        return variantRow(href, abi, minAndroid, "20003000");
    }

    private static String variantRow(String href, String abi, String minAndroid,
                                     String code) {
        return "<div class=\"table-row\">"
                + "<div class=\"table-cell\"><a href=\"" + href + "\">App 2.0.3</a>"
                + "<span class=\"apkm-badge success\">BUNDLE</span>"
                + "<span class=\"colorLightBlack\">" + code + "</span></div>"
                + "<div class=\"table-cell\">" + abi + "</div>"
                + "<div class=\"table-cell\">" + minAndroid + "</div>"
                + "<div class=\"table-cell\">480-640dpi</div>"
                + "</div>";
    }

    private static String typedVariantRow(String href, String abi,
                                          String minAndroid, String code,
                                          boolean bundle, String dpi) {
        String badge = bundle
                ? "<span class=\"apkm-badge success\">BUNDLE</span>"
                : "<span class=\"apkm-badge\">APK</span>";
        return "<div class=\"table-row\">"
                + "<div class=\"table-cell\"><a href=\"" + href + "\">App</a>"
                + badge
                + "<span class=\"colorLightBlack\">" + code + "</span></div>"
                + "<div class=\"table-cell\">" + abi + "</div>"
                + "<div class=\"table-cell\">" + minAndroid + "</div>"
                + "<div class=\"table-cell\">" + dpi + "</div>"
                + "</div>";
    }

    @Test
    public void picksTheExactAppInsteadOfADeveloperNameCollision() {
        String html = link(
                "/apk/signal-garden/atom-visualizer-for-arcore-preview/"
                        + "atom-visualizer-for-arcore-preview-2-1-3-release/",
                "AR Atom Visualizer for ARCore 2.1.3")
                + link(
                "/apk/signal-foundation/signal-private-messenger/"
                        + "signal-private-messenger-8-34-2-release/",
                "Signal Private Messenger 8.34.2");

        String picked = ApkMirrorSearch.findBestVersionUrl(
                html, "Signal", "org.thoughtcrime.securesms", null);

        assertEquals("/apk/signal-foundation/signal-private-messenger/"
                + "signal-private-messenger-8-34-2-release/", picked);
    }

    @Test
    public void picksThePlayStoreInsteadOfTheFirstSearchResult() {
        String html = link(
                "/apk/microg-team/fakestore/microg-companion-0-3-18-40226-release/",
                "microG Companion 0.3.18.40226")
                + link(
                "/apk/google-inc/google-play-store/google-play-store-54-1-11-release/",
                "Google Play Store 54.1.11");

        String picked = ApkMirrorSearch.findBestVersionUrl(
                html, "Google Play Store", "com.android.vending", "54.1.11");

        assertEquals("/apk/google-inc/google-play-store/"
                + "google-play-store-54-1-11-release/", picked);
    }

    @Test
    public void prefersThePhoneAppOverTheWearVariant() {
        String html = link(
                "/apk/google-inc/clock/google-clock-9-3-release/",
                "Google Clock 9.3")
                + link(
                "/apk/google-inc/clock-android-wear/clock-wear-os-6-13-release/",
                "Clock (Wear OS) 6.13");

        String picked = ApkMirrorSearch.findBestVersionUrl(
                html, "Google Clock", "com.google.android.deskclock", "9.3");

        assertEquals("/apk/google-inc/clock/google-clock-9-3-release/", picked);
    }

    @Test
    public void plausibleMatchRejectsAnUnrelatedFirstResult() {
        String html = link(
                "/apk/bytedance-pte-ltd/capcut/capcut-video-editor-19-9-0-release/",
                "CapCut 19.9.0");

        assertFalse(ApkMirrorSearch.hasPlausibleMatch(
                html, "Mobilism", "demigos.com.mobilism", null));
    }

    @Test
    public void plausibleMatchAcceptsANameOrPackageToken() {
        String html = link(
                "/apk/signal-foundation/signal-private-messenger/"
                        + "signal-private-messenger-8-34-2-release/",
                "Signal Private Messenger 8.34.2");

        assertTrue(ApkMirrorSearch.hasPlausibleMatch(
                html, "Signal", "org.thoughtcrime.securesms", null));
        assertTrue(ApkMirrorSearch.hasPlausibleMatch(
                html, "Unrelated", "org.thoughtcrime.signal", null));
    }

    @Test
    public void plausibleMatchRequiresAReleaseLink() {
        assertFalse(ApkMirrorSearch.hasPlausibleMatch(
                "<html></html>", "Mobilism", "demigos.com.mobilism", null));
    }

    @Test
    public void plausibleMatchRejectsTheWhatsAppSearchFallback() {
        String html = link(
                "/apk/whatsapp-inc/whatsapp-messenger/whatsapp-2-26-47-3-release/",
                "WhatsApp 2.26.47.3");

        assertFalse(ApkMirrorSearch.hasPlausibleMatch(
                html, "AmoledPix", "com.androholic.amoledpix", "7.3"));
    }

    @Test
    public void matchingVersionAloneDoesNotMakeAnUnrelatedAppPlausible() {
        String html = link(
                "/apk/someone/other-app/other-app-7-3-release/",
                "Other App 7.3");

        assertFalse(ApkMirrorSearch.hasPlausibleMatch(
                html, "AmoledPix", "com.androholic.amoledpix", "7.3"));
    }

    @Test
    public void appPathHandlesAbsoluteAndRelativeUrls() {
        assertEquals("/apk/google-inc/youtube/", ApkMirrorSearch.appPath(
                "https://www.apkmirror.com/apk/google-inc/youtube/"
                        + "youtube-21-46-522-release/"));
        assertEquals("/apk/google-inc/youtube/", ApkMirrorSearch.appPath(
                "/apk/google-inc/youtube/"));
        assertEquals("", ApkMirrorSearch.appPath("https://www.apkmirror.com/?s=youtube"));
    }

    @Test
    public void pagePackageCheckRejectsAnotherApp() {
        String page = "<a href=\"https://play.google.com/store/apps/details"
                + "?id=com.google.android.youtube\">Play Store</a>";

        assertTrue(ApkMirrorSearch.pageMatchesPackage(page, "com.google.android.youtube"));
        assertFalse(ApkMirrorSearch.pageMatchesPackage(page, "com.instagram.android"));
        assertTrue(ApkMirrorSearch.pageMatchesPackage("<html></html>", "com.example.app"));
    }

    @Test
    public void variantRowsExposeTheirMinimumAndroidVersion() {
        assertEquals(29, ApkMirrorSearch.minSdkFromVariantRow(
                "<div class=\"table-cell\">arm64-v8a</div>"
                        + "<div class=\"table-cell\">Android 10+</div>"));
        assertEquals(26, ApkMirrorSearch.minSdkFromVariantRow(
                "<div class=\"table-cell\">universal</div>"
                        + "<div class=\"table-cell\">Android 8.0+</div>"));
        assertEquals(27, ApkMirrorSearch.minSdkFromVariantRow(
                "<div class=\"table-cell\">universal</div>"
                        + "<div class=\"table-cell\">Android 8.1+</div>"));
        assertEquals(32, ApkMirrorSearch.minSdkFromVariantRow(
                "<div class=\"table-cell\">universal</div>"
                        + "<div class=\"table-cell\">Android 12L+</div>"));
        assertEquals(-1, ApkMirrorSearch.minSdkFromVariantRow(
                "<div class=\"table-cell\">universal</div>"));
    }

    @Test
    public void variantPageReadsTheMinApiRow() {
        String page = "<div class=\"infoSlide\">\n"
                + "  <span class=\"infoSlide-value\">Min: Android 10 (Q, API 29)</span>\n"
                + "</div>";

        assertEquals(29, ApkMirrorSearch.minSdkFromVariantPage(page));
        assertEquals(26, ApkMirrorSearch.minSdkFromVariantPage(
                "<title>App 2.0 (Android 8.0+) APK Download</title>"));
    }

    @Test
    public void variantCompatibilityUsesTheDeviceSdk() {
        String android8 = "<div class=\"table-cell\">Android 8.0+</div>";
        String android10 = "<div class=\"table-cell\">Android 10+</div>";

        assertTrue(ApkMirrorSearch.variantSupportsSdk(android8, 26));
        assertFalse(ApkMirrorSearch.variantSupportsSdk(android10, 26));
        assertTrue(ApkMirrorSearch.variantSupportsSdk(android10, 29));
        assertTrue(ApkMirrorSearch.variantSupportsSdk(
                "<div class=\"table-cell\">unknown</div>", 23));
    }

    @Test
    public void androidVersionNamesCoverCurrentApiLevels() {
        assertEquals("8.0", ApkMirrorSearch.androidVersionName(26));
        assertEquals("10", ApkMirrorSearch.androidVersionName(29));
        assertEquals("12L", ApkMirrorSearch.androidVersionName(32));
        assertEquals("16", ApkMirrorSearch.androidVersionName(36));
    }

    @Test
    public void api26PicksTheUniversalAndroid8Variant() throws Exception {
        String arm64 = "/apk/darken/sd-maid/sd-maid-2-0-3-rc0-release/"
                + "sd-maid-2-0-3-rc0-3-android-apk-download/";
        String universal12l = "/apk/darken/sd-maid/sd-maid-2-0-3-rc0-release/"
                + "sd-maid-2-0-3-rc0-android-apk-download/";
        String universal8 = "/apk/darken/sd-maid/sd-maid-2-0-3-rc0-release/"
                + "sd-maid-2-0-3-rc0-2-android-apk-download/";
        String page = variantRow(arm64, "arm64-v8a", "Android 10+")
                + variantRow(universal12l, "universal", "Android 12L+")
                + variantRow(universal8, "universal", "Android 8.0+");

        String picked = ApkMirrorSearch.chooseVariant(
                page, "apkm", new String[]{"arm64-v8a"}, new long[]{20003000}, 26);

        assertEquals(universal8, picked);
    }

    @Test
    public void modernDeviceStillPrefersTheExactAbi() throws Exception {
        String arm64 = "/apk/darken/sd-maid/sd-maid-2-0-3-rc0-release/"
                + "sd-maid-2-0-3-rc0-3-android-apk-download/";
        String universal8 = "/apk/darken/sd-maid/sd-maid-2-0-3-rc0-release/"
                + "sd-maid-2-0-3-rc0-2-android-apk-download/";
        String page = variantRow(arm64, "arm64-v8a", "Android 10+")
                + variantRow(universal8, "universal", "Android 8.0+");

        String picked = ApkMirrorSearch.chooseVariant(
                page, "apkm", new String[]{"arm64-v8a"}, new long[]{20003000}, 36);

        assertEquals(arm64, picked);
    }

    @Test
    public void incompatibleVariantsFailBeforeDownloading() throws Exception {
        String page = variantRow(
                "/apk/darken/sd-maid/sd-maid-2-0-3-rc0-release/"
                        + "sd-maid-2-0-3-rc0-3-android-apk-download/",
                "arm64-v8a", "Android 10+")
                + variantRow(
                "/apk/darken/sd-maid/sd-maid-2-0-3-rc0-release/"
                        + "sd-maid-2-0-3-rc0-android-apk-download/",
                "universal", "Android 12L+");

        try {
            ApkMirrorSearch.chooseVariant(
                    page, "apkm", new String[]{"arm64-v8a"}, new long[]{20003000}, 26);
        } catch (ApkMirrorSearch.IncompatibleVariantException expected) {
            assertEquals(29, expected.minSdk);
            assertTrue(expected.getMessage().contains("requires Android 10"));
            return;
        }
        throw new AssertionError("Expected an incompatible-build rejection");
    }

    @Test
    public void splitRequestSkipsTheOnlyPlainApkUntilThePlainPass() throws Exception {
        String apk = "/apk/dev/app/app-1-0-0-release/"
                + "app-1-0-0-android-apk-download/";
        String page = typedVariantRow(apk, "universal", "Android 5.0+",
                "10", false, "nodpi");

        for (String type : new String[]{"xapk", "apks", "apkm"}) {
            assertNull(ApkMirrorSearch.chooseVariantInfo(
                    page, type, new String[]{"arm64-v8a"}, new long[]{10},
                    36, true, false));
            ApkMirrorSearch.Variant plain = ApkMirrorSearch.chooseVariantInfo(
                    page, type, new String[]{"arm64-v8a"}, new long[]{10},
                    36, true, true);
            assertNotNull(type, plain);
            assertEquals(apk, plain.url);
            assertFalse(plain.bundle);
        }
    }

    @Test
    public void splitRequestKeepsABundleAheadOfThePlainApk() throws Exception {
        String bundle = "/apk/dev/app/app-1-0-0-release/"
                + "app-1-0-0-2-android-apk-download/";
        String apk = "/apk/dev/app/app-1-0-0-release/"
                + "app-1-0-0-android-apk-download/";
        String page = typedVariantRow(apk, "universal", "Android 5.0+",
                "10", false, "nodpi")
                + typedVariantRow(bundle, "arm64-v8a", "Android 5.0+",
                "10", true, "nodpi");

        ApkMirrorSearch.Variant picked = ApkMirrorSearch.chooseVariantInfo(
                page, "xapk", new String[]{"arm64-v8a"}, new long[]{10},
                36, true, false);

        assertNotNull(picked);
        assertEquals(bundle, picked.url);
        assertTrue(picked.bundle);
    }

    @Test
    public void plainApkRequestIgnoresTheSplitDeferralFlag() throws Exception {
        String apk = "/apk/dev/app/app-1-0-release/app-1-0-android-apk-download/";
        String page = typedVariantRow(apk, "universal", "Android 5.0+",
                "10", false, "nodpi");

        ApkMirrorSearch.Variant picked = ApkMirrorSearch.chooseVariantInfo(
                page, "apk", new String[]{"arm64-v8a"}, new long[]{10},
                36, true, false);

        assertNotNull(picked);
        assertEquals(apk, picked.url);
        assertFalse(picked.bundle);
    }

    @Test
    public void choosesTheRequestedBuildCodeInsteadOfTheFirstVariant() throws Exception {
        String wrongBuild = "/apk/facebook-2/facebook/facebook-588-release/"
                + "facebook-588-5-android-apk-download/";
        String rightBuild = "/apk/facebook-2/facebook/facebook-588-release/"
                + "facebook-588-9-android-apk-download/";
        String page = variantRow(wrongBuild, "arm64-v8a", "Android 10+", "707615090")
                + variantRow(rightBuild, "arm64-v8a", "Android 10+", "707615136");

        String picked = ApkMirrorSearch.chooseVariant(page, "apkm",
                new String[]{"arm64-v8a"}, new long[]{707615136, 707615135}, 37);

        assertEquals(rightBuild, picked);
    }

    @Test
    public void emptyCodesPreferTheExactAbiBundleOverAUniversalApk() throws Exception {
        String universalBundle = "/apk/google-inc/photos/photos-8-2-1-release/"
                + "photos-8-2-1-2-android-apk-download/";
        String arm64Bundle = "/apk/google-inc/photos/photos-8-2-1-release/"
                + "photos-8-2-1-3-android-apk-download/";
        String universalApk = "/apk/google-inc/photos/photos-8-2-1-release/"
                + "photos-8-2-1-4-android-apk-download/";
        String newerArm64Bundle = "/apk/google-inc/photos/photos-8-2-1-release/"
                + "photos-8-2-1-5-android-apk-download/";
        String page = typedVariantRow(universalBundle, "universal",
                "Android 7.0+", "52722023", true, "160-640dpi")
                + typedVariantRow(arm64Bundle, "arm64-v8a",
                "Android 10+", "52722023", true, "320-640dpi")
                + typedVariantRow(universalApk, "universal",
                "Android 7.0+", "52722023", false, "nodpi")
                + typedVariantRow(newerArm64Bundle, "arm64-v8a",
                "Android 10+", "52722041", true, "640dpi");

        ApkMirrorSearch.Variant picked = ApkMirrorSearch.chooseVariantInfo(
                page, "apk", new String[]{"arm64-v8a"}, new long[]{}, 36, true);

        assertNotNull(picked);
        assertEquals(arm64Bundle, picked.url);
        assertEquals(52722023L, picked.versionCode);
        assertTrue(picked.bundle);
    }

    @Test
    public void emptyCodesKeepTheUniversalApkWhenSplitsAreNotAllowed()
            throws Exception {
        String arm64Bundle = "/apk/google-inc/photos/photos-8-2-1-release/"
                + "photos-8-2-1-3-android-apk-download/";
        String universalApk = "/apk/google-inc/photos/photos-8-2-1-release/"
                + "photos-8-2-1-4-android-apk-download/";
        String page = typedVariantRow(arm64Bundle, "arm64-v8a",
                "Android 10+", "52722023", true, "320-640dpi")
                + typedVariantRow(universalApk, "universal",
                "Android 7.0+", "52722023", false, "nodpi");

        ApkMirrorSearch.Variant picked = ApkMirrorSearch.chooseVariantInfo(
                page, "apk", new String[]{"arm64-v8a"}, new long[]{}, 36, false);

        assertNotNull(picked);
        assertEquals(universalApk, picked.url);
        assertFalse(picked.bundle);
    }

    @Test
    public void compatibleVariantsKeepPlainApksAndBundles() {
        String bundle = "/apk/google-inc/photos/photos-8-2-1-release/"
                + "photos-8-2-1-3-android-apk-download/";
        String apk = "/apk/google-inc/photos/photos-8-2-1-release/"
                + "photos-8-2-1-4-android-apk-download/";
        String page = typedVariantRow(bundle, "arm64-v8a", "Android 10+",
                "52722023", true, "320-640dpi")
                + typedVariantRow(apk, "universal", "Android 7.0+",
                "52722023", false, "nodpi");

        java.util.List<ApkMirrorSearch.Variant> variants =
                ApkMirrorSearch.compatibleVariants(page, 36, true);

        assertEquals(2, variants.size());
        assertTrue(variants.get(0).bundle);
        assertFalse(variants.get(1).bundle);
    }

    @Test
    public void compatibleVariantsDropBundlesWhenSplitsAreNotAllowed() {
        String bundle = "/apk/google-inc/photos/photos-8-2-1-release/"
                + "photos-8-2-1-3-android-apk-download/";
        String apk = "/apk/google-inc/photos/photos-8-2-1-release/"
                + "photos-8-2-1-4-android-apk-download/";
        String page = typedVariantRow(bundle, "arm64-v8a", "Android 10+",
                "52722023", true, "320-640dpi")
                + typedVariantRow(apk, "universal", "Android 7.0+",
                "52722023", false, "nodpi");

        java.util.List<ApkMirrorSearch.Variant> variants =
                ApkMirrorSearch.compatibleVariants(page, 36, false);

        assertEquals(1, variants.size());
        assertFalse(variants.get(0).bundle);
    }

    @Test
    public void v7aSkipsTheArm64BundleAndKeepsTheUniversalApk() throws Exception {
        String arm64 = "/apk/dev/app/app-1-android-apk-download/";
        String universal = "/apk/dev/app/app-1-2-android-apk-download/";
        String page = typedVariantRow(arm64, "arm64-v8a", "Android 10+",
                "10", true, "240-640dpi")
                + typedVariantRow(universal, "universal", "Android 10+",
                "10", false, "nodpi");
        String[] v7a = {"armeabi-v7a", "armeabi"};

        ApkMirrorSearch.Variant onSplitPass = ApkMirrorSearch.chooseVariantInfo(
                page, "apkm", v7a, new long[]{}, 31, true, false);
        ApkMirrorSearch.Variant picked = ApkMirrorSearch.chooseVariantInfo(
                page, "apkm", v7a, new long[]{}, 31, true, true);

        assertNotNull(onSplitPass);
        assertEquals(universal, onSplitPass.url);
        assertFalse(onSplitPass.bundle);
        assertNotNull(picked);
        assertEquals(universal, picked.url);
        assertFalse(picked.bundle);
    }

    @Test
    public void arm64DeviceStillPrefersItsOwnBundleOverUniversal() throws Exception {
        String arm64 = "/apk/dev/app/app-1-android-apk-download/";
        String universal = "/apk/dev/app/app-1-2-android-apk-download/";
        String page = typedVariantRow(arm64, "arm64-v8a", "Android 10+",
                "10", true, "240-640dpi")
                + typedVariantRow(universal, "universal", "Android 10+",
                "10", false, "nodpi");

        ApkMirrorSearch.Variant picked = ApkMirrorSearch.chooseVariantInfo(
                page, "apkm", new String[]{"arm64-v8a"}, new long[]{}, 31, true, false);

        assertNotNull(picked);
        assertEquals(arm64, picked.url);
        assertTrue(picked.bundle);
    }

    @Test
    public void secondListedAbiIsEligibleWhenThePrimaryRowIsMissing() throws Exception {
        String v7a = "/apk/dev/app/app-1-android-apk-download/";
        String page = typedVariantRow(v7a, "armeabi-v7a", "Android 10+",
                "10", true, "nodpi");

        ApkMirrorSearch.Variant picked = ApkMirrorSearch.chooseVariantInfo(
                page, "apkm", new String[]{"arm64-v8a", "armeabi-v7a"},
                new long[]{10}, 31, true, false);

        assertNotNull(picked);
        assertEquals(v7a, picked.url);
    }

    @Test
    public void arm64OnlyPhoneDoesNotTakeV7aBundle() throws Exception {
        String v7a = "/apk/dev/app/app-1-android-apk-download/";
        String universal = "/apk/dev/app/app-1-2-android-apk-download/";
        String page = typedVariantRow(v7a, "armeabi-v7a", "Android 10+",
                "10", true, "nodpi")
                + typedVariantRow(universal, "universal", "Android 10+",
                "10", false, "nodpi");

        ApkMirrorSearch.Variant onSplitPass = ApkMirrorSearch.chooseVariantInfo(
                page, "apkm", new String[]{"arm64-v8a"}, new long[]{10},
                31, true, false);
        ApkMirrorSearch.Variant picked = ApkMirrorSearch.chooseVariantInfo(
                page, "apkm", new String[]{"arm64-v8a"}, new long[]{10},
                31, true, true);

        assertNotNull(onSplitPass);
        assertEquals(universal, onSplitPass.url);
        assertFalse(onSplitPass.bundle);
        assertNotNull(picked);
        assertEquals(universal, picked.url);
    }

    @Test
    public void emptyAbiListKeepsOnlyUniversal() throws Exception {
        String arm64 = "/apk/dev/app/app-1-android-apk-download/";
        String universal = "/apk/dev/app/app-1-2-android-apk-download/";
        String page = typedVariantRow(arm64, "arm64-v8a", "Android 10+",
                "10", true, "240-640dpi")
                + typedVariantRow(universal, "universal", "Android 10+",
                "10", false, "nodpi");

        ApkMirrorSearch.Variant picked = ApkMirrorSearch.chooseVariantInfo(
                page, "apk", new String[]{}, new long[]{10}, 31, true, true);
        ApkMirrorSearch.Variant missingList = ApkMirrorSearch.chooseVariantInfo(
                page, "apk", null, new long[]{10}, 31, true, true);

        assertNotNull(picked);
        assertEquals(universal, picked.url);
        assertNotNull(missingList);
        assertEquals(universal, missingList.url);
    }

    @Test
    public void sdkCompatibleBundleStaysWhenNoRowMatchesTheDeviceAbi() throws Exception {
        String arm64 = "/apk/dev/app/app-1-2-android-apk-download/";
        String universal = "/apk/dev/app/app-1-android-apk-download/";
        String page = typedVariantRow(universal, "universal", "Android 12L+",
                "10", true, "120-480dpi")
                + typedVariantRow(arm64, "arm64-v8a", "Android 10+",
                "10", true, "480-640dpi");

        ApkMirrorSearch.Variant picked = ApkMirrorSearch.chooseVariantInfo(
                page, "apkm", new String[]{"armeabi-v7a", "armeabi"},
                new long[]{}, 31, true, false);

        assertNotNull(picked);
        assertEquals(arm64, picked.url);
        assertTrue(picked.bundle);
    }

    @Test
    public void pickerHidesAbisTheDeviceCannotRun() {
        String arm64 = "/apk/dev/app/app-1-android-apk-download/";
        String universal = "/apk/dev/app/app-1-2-android-apk-download/";
        String page = typedVariantRow(arm64, "arm64-v8a", "Android 10+",
                "10", true, "240-640dpi")
                + typedVariantRow(universal, "universal", "Android 10+",
                "10", false, "nodpi");

        java.util.List<ApkMirrorSearch.Variant> variants =
                ApkMirrorSearch.compatibleVariants(
                        page, 31, true, new String[]{"armeabi-v7a", "armeabi"});

        assertEquals(1, variants.size());
        assertEquals(universal, variants.get(0).url);
    }

    @Test
    public void v7aDoesNotTakeAPlainRowWithAnotherBuildCode() throws Exception {
        String arm64 = "/apk/dev/app/app-1-android-apk-download/";
        String universal = "/apk/dev/app/app-1-2-android-apk-download/";
        String page = typedVariantRow(arm64, "arm64-v8a", "Android 10+",
                "10", true, "nodpi")
                + typedVariantRow(universal, "universal", "Android 10+",
                "9", false, "nodpi");

        ApkMirrorSearch.Variant picked = ApkMirrorSearch.chooseVariantInfo(
                page, "apkm", new String[]{"armeabi-v7a", "armeabi"},
                new long[]{10}, 31, true, false);

        assertNull(picked);
    }

    @Test
    public void abiMatchingIsExactForX86AndX86_64() {
        assertTrue(ApkMirrorSearch.supportsDeviceAbi("x86", new String[]{"x86"}));
        assertFalse(ApkMirrorSearch.supportsDeviceAbi("x86_64", new String[]{"x86"}));
        assertFalse(ApkMirrorSearch.supportsDeviceAbi("x86", new String[]{"x86_64"}));
        assertTrue(ApkMirrorSearch.supportsDeviceAbi("universal", new String[]{}));
    }

    @Test
    public void sameBuildDropsVariantsWithAnotherBuildCode() {
        ApkMirrorSearch.Variant current = new ApkMirrorSearch.Variant(
                "/current", true, 52722023, "arm64-v8a", 29, "320-640dpi");
        ApkMirrorSearch.Variant other = new ApkMirrorSearch.Variant(
                "/other", true, 52722041, "arm64-v8a", 29, "640dpi");

        java.util.List<ApkMirrorSearch.Variant> filtered =
                ApkMirrorSearch.sameBuild(
                        java.util.Arrays.asList(current, other),
                        new long[]{}, 52722023);

        assertEquals(1, filtered.size());
        assertEquals("/current", filtered.get(0).url);
    }

    @Test
    public void forceBaseApkIsRemovedForBundleDownloads() {
        assertEquals("https://www.apkmirror.com/download.php?id=1&key=abc",
                ApkMirrorSource.withoutForceBaseApk(
                        "https://www.apkmirror.com/download.php?id=1&key=abc"
                                + "&forcebaseapk=true"));
        assertEquals("https://www.apkmirror.com/download.php?id=1&key=abc",
                ApkMirrorSource.withoutForceBaseApk(
                        "https://www.apkmirror.com/download.php?id=1"
                                + "&forcebaseapk=true&key=abc"));
        assertEquals("https://www.apkmirror.com/download.php?id=1",
                ApkMirrorSource.withoutForceBaseApk(
                        "https://www.apkmirror.com/download.php?id=1"
                                + "?forcebaseapk=true"));
    }

    @Test
    public void variantUrlParentIsTheReleasePage() {
        assertEquals("https://www.apkmirror.com/apk/facebook-2/facebook/"
                        + "facebook-588-release/",
                ApkMirrorSearch.parentReleaseUrl(
                        "https://www.apkmirror.com/apk/facebook-2/facebook/"
                                + "facebook-588-release/"
                                + "facebook-588-5-android-apk-download/"));
        assertEquals("https://www.apkmirror.com/apk/facebook-2/facebook/"
                        + "facebook-588-release/",
                ApkMirrorSearch.parentReleaseUrl(
                        "https://www.apkmirror.com/apk/facebook-2/facebook/"
                                + "facebook-588-release/"
                                + "facebook-588-5-android-apk-download/?x=1"));
    }

    @Test
    public void versionPagePrefersStableOverBeta() {
        String html = link("/apk/dev/app/app-1-0-beta-release/",
                "App 1.0 Beta")
                + link("/apk/dev/app/app-1-0-release/", "App 1.0");

        assertEquals("/apk/dev/app/app-1-0-release/",
                ApkMirrorSearch.findVersionUrl(
                        html, "/apk/dev/app/", null));
    }

    @Test
    public void versionPageReturnsTheRequestedBuild() {
        String html = link("/apk/dev/app/app-2-0-release/", "App 2.0")
                + link("/apk/dev/app/app-1-9-release/", "App 1.9");

        assertEquals("/apk/dev/app/app-1-9-release/",
                ApkMirrorSearch.findVersionUrl(
                        html, "/apk/dev/app/", "1.9"));
    }

    @Test
    public void versionPageDoesNotFallBackToLatest() {
        String html = link("/apk/dev/app/app-2-0-release/", "App 2.0")
                + link("/apk/dev/app/app-1-9-release/", "App 1.9");

        assertNull(ApkMirrorSearch.findVersionUrl(
                html, "/apk/dev/app/", "3.0"));
    }

    @Test
    public void versionPageIgnoresRelatedApps() {
        String html = link("/apk/other/app/app-2-0-release/", "App 2.0")
                + link("/apk/dev/app/app-1-9-release/", "App 1.9");

        assertEquals("/apk/dev/app/app-1-9-release/",
                ApkMirrorSearch.findVersionUrl(
                        html, "/apk/dev/app/", null));
    }
}
