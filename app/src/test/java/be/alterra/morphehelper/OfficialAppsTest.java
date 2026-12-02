package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class OfficialAppsTest {

    private static final String SAMPLE = "{"
            + "\"version\":1,"
            + "\"updatedAt\":\"2026-12-01T21:36:00Z\","
            + "\"allowedHosts\":[\"proton.me\",\"quetta.example\"],"
            + "\"apps\":{"
            + "\"proton.android.pass\":{"
            + "\"name\":\"Proton Pass\",\"kind\":\"direct\","
            + "\"url\":\"https://proton.me/download/PassAndroid/ProtonPass-Android.apk\","
            + "\"latestOnly\":true,\"latestVersionName\":\"1.43.0\","
            + "\"latestVersionCode\":14300433},"
            + "\"com.example.page\":{"
            + "\"name\":\"Page app\",\"kind\":\"page\","
            + "\"pageUrl\":\"https://proton.me/apps\","
            + "\"apkPattern\":\"downloads/App-1.0.apk\"},"
            + "\"net.quetta.browser.official\":{"
            + "\"name\":\"Quetta\",\"kind\":\"direct\",\"latestOnly\":true,"
            + "\"latestVersionName\":\"2.0.9\","
            + "\"variants\":["
            + "{\"abi\":\"arm64-v8a\",\"url\":\"https://quetta.example/arm64.apk\","
            + "\"latestVersionCode\":5967},"
            + "{\"abi\":\"armeabi-v7a\",\"url\":\"https://quetta.example/arm.apk\","
            + "\"latestVersionCode\":5966}"
            + "]}"
            + "}}";

    @Test
    public void parsesDirectAndPageEntries() throws Exception {
        OfficialApps.Registry registry = OfficialApps.parse(SAMPLE);

        assertEquals("2026-12-01T21:36:00Z", registry.updatedAt);
        assertEquals(Arrays.asList("proton.me", "quetta.example"),
                registry.allowedHosts);
        OfficialApps.Entry pass = registry.apps.get("proton.android.pass");
        assertNotNull(pass);
        assertEquals("direct", pass.kind);
        assertTrue(pass.latestOnly);
        assertEquals("1.43.0", pass.latestVersionName);
        assertEquals(14300433L, pass.latestVersionCode);
        assertNotNull(registry.apps.get("com.example.page"));
    }

    @Test
    public void matchesOnlyTheRegisteredLatestBuild() throws Exception {
        OfficialApps.Registry registry = OfficialApps.parse(SAMPLE);
        OfficialApps.Entry entry = registry.apps.get("proton.android.pass");

        assertTrue(OfficialApps.matchesVersion(entry, "1.43.0", null));
        assertTrue(OfficialApps.matchesVersion(entry, "other", new long[]{14300433}));
        assertFalse(OfficialApps.matchesVersion(entry, "1.42.0", new long[]{14200433}));
    }

    @Test
    public void resolvesDirectAndPageLinks() throws Exception {
        OfficialApps.Registry registry = OfficialApps.parse(SAMPLE);
        OfficialApps.Entry pass = registry.apps.get("proton.android.pass");
        OfficialApps.Entry page = registry.apps.get("com.example.page");

        assertEquals(pass.url, OfficialApps.resolveDownloadUrl(
                pass, registry.allowedHosts));
        String html = "<a href=\"/downloads/App-1.0.apk\">download</a>";
        assertEquals("https://proton.me/downloads/App-1.0.apk",
                OfficialApps.extractApkUrl(page.pageUrl, page.apkPattern, html));
    }

    @Test
    public void selectsTheVariantForTheRequestedAbi() throws Exception {
        OfficialApps.Registry registry = OfficialApps.parse(SAMPLE);
        OfficialApps.Entry quetta =
                registry.apps.get("net.quetta.browser.official");
        assertNotNull(quetta);
        assertEquals(2, quetta.variants.size());

        assertEquals("https://quetta.example/arm64.apk",
                OfficialApps.resolveDownloadUrl(quetta, registry.allowedHosts,
                        new String[]{"arm64-v8a", "armeabi-v7a"}));
        assertEquals("https://quetta.example/arm.apk",
                OfficialApps.resolveDownloadUrl(quetta, registry.allowedHosts,
                        new String[]{"armeabi-v7a", "arm64-v8a"}));
        assertTrue(OfficialApps.matchesVersion(quetta, "2.0.9", null));
        assertTrue(OfficialApps.matchesVersion(quetta, null, new long[]{5966}));
        assertFalse(OfficialApps.matchesVersion(quetta, null, new long[]{5965}));
    }

    @Test(expected = Exception.class)
    public void rejectsAnUnsupportedAbiWhenNoUniversalUrlExists() throws Exception {
        OfficialApps.Registry registry = OfficialApps.parse(SAMPLE);
        OfficialApps.Entry quetta =
                registry.apps.get("net.quetta.browser.official");
        OfficialApps.resolveDownloadUrl(quetta, registry.allowedHosts,
                new String[]{"x86_64"});
    }

    @Test(expected = Exception.class)
    public void rejectsUnlistedHosts() throws Exception {
        OfficialApps.Entry entry = new OfficialApps.Entry(
                "pkg", "App", "direct", "https://evil.example/app.apk",
                "", "", true, "", 0);
        OfficialApps.resolveDownloadUrl(entry, Collections.singletonList("proton.me"));
    }

    @Test
    public void dropsEntriesWithoutHttps() throws Exception {
        OfficialApps.Registry registry = OfficialApps.parse("{"
                + "\"allowedHosts\":[\"example.com\"],"
                + "\"apps\":{\"bad\":{\"url\":\"http://example.com/app.apk\"}}"
                + "}");
        assertTrue(registry.apps.isEmpty());
    }
}
