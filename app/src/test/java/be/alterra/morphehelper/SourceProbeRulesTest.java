package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** JVM tests for the fast source preflight rules. */
public class SourceProbeRulesTest {

    @Test
    public void apkCubeNoMatchPageIsDefinitive() {
        String html = "<div hidden id='S:2'><p>No match</p>"
                + "<h2>We don&#x27;t hold that package</h2>"
                + "<p>Package isn&#x27;t in the catalog.</p></div>";
        assertTrue(SourceProbeRules.apkCubeHtmlNoMatch(html));
    }

    @Test
    public void apkCubeResultPageIsNotSkipped() {
        String html = "<p>Your file</p><a href='/download?version=1.2.3'>Download</a>";
        assertFalse(SourceProbeRules.apkCubeHtmlNoMatch(html));
    }

    @Test
    public void apkCubeVerificationPageIsNotSkipped() {
        String html = "<p>No match</p><div>Verify to download</div>";
        assertFalse(SourceProbeRules.apkCubeHtmlNoMatch(html));
    }

    @Test
    public void apkCubeEmptyPageIsNotSkipped() {
        assertFalse(SourceProbeRules.apkCubeHtmlNoMatch(""));
        assertFalse(SourceProbeRules.apkCubeHtmlNoMatch(null));
    }

    @Test
    public void apkContentTypesAreRecognized() {
        assertTrue(SourceProbeRules.looksLikeApk(
                "application/vnd.android.package-archive", null));
        assertTrue(SourceProbeRules.looksLikeApk(null,
                "attachment; filename=Example.apk"));
        assertTrue(SourceProbeRules.looksLikeApk(null,
                "attachment; filename=Example.xapk"));
        assertTrue(SourceProbeRules.looksLikeApk("application/octet-stream", null));
    }

    @Test
    public void htmlAndMissingTypesAreRejected() {
        assertFalse(SourceProbeRules.looksLikeApk("text/html; charset=utf-8", null));
        assertFalse(SourceProbeRules.looksLikeApk(null, null));
    }

    @Test
    public void apkCubeFileCdnDispositionIsRecognized() {
        String signed = "https://files.apkcf.com/f/token?e=1796175699"
                + "&d=attachment%3B+filename%3D%22Sygic-GPS-Navigation-Maps"
                + "_26.7.1-123008_apkcube.apks%22%3B+filename*%3DUTF-8%27%27"
                + "Sygic-GPS-Navigation-Maps_26.7.1-123008_apkcube.apks"
                + "&t=application%2Foctet-stream";
        assertTrue(SourceProbeRules.apkCubeDownloadUrl(signed));
        assertTrue(SourceProbeRules.apkCubeDownloadUrl(
                "https://example.com/files/app.apks"));
        assertFalse(SourceProbeRules.apkCubeDownloadUrl(
                "https://apkcube.com/sygic-gps-navigation-maps/"
                        + "com.sygic.aura/download?version=26.7.1-123008"));
        assertFalse(SourceProbeRules.apkCubeDownloadUrl(
                "https://frs2c.com/link2?browser=Chrome%20Mobile&geo=BE"));
        assertFalse(SourceProbeRules.apkCubeDownloadUrl(null));
    }

    @Test
    public void apkCubeCapturedFilenameVersionIsExtracted() {
        String signed = "https://files.apkcf.com/f/token?e=1796175699"
                + "&response-content-disposition=attachment%3B%20filename%3D"
                + "%2217TRACK-Package-Tracker_3.1.6988_apkcube.apks%22%3B"
                + "&t=application%2Foctet-stream";
        assertEquals("3.1.6988", SourceProbeRules.apkCubeVersionFromUrl(signed));
        assertTrue(SourceProbeRules.versionsMatch("3.1.6988", "3.1.6988"));
        assertTrue(SourceProbeRules.versionsMatch("v3.1.6988", "3.1.6988"));
        assertFalse(SourceProbeRules.versionsMatch("3.1.6988", "3.1.6896.1"));
        assertEquals("", SourceProbeRules.apkCubeVersionFromUrl(
                "https://files.apkcf.com/f/token?filename=app.apks"));
    }

    @Test
    public void splitArchiveNamesAreRecognized() {
        assertTrue(SourceProbeRules.isSplitArchiveName("app.apks"));
        assertTrue(SourceProbeRules.isSplitArchiveName("app.xapk"));
        assertTrue(SourceProbeRules.isSplitArchiveName("app.apkm"));
        assertFalse(SourceProbeRules.isSplitArchiveName("app.apk"));
        assertFalse(SourceProbeRules.isSplitArchiveName(null));
    }

    @Test
    public void contentDispositionFilenameStopsAtParameters() {
        assertEquals("app.apks", SourceProbeRules.dispositionFilename(
                "attachment; filename=\"app.apks\""));
        assertEquals("Sygic-GPS-Navigation-Maps.apks",
                SourceProbeRules.dispositionFilename(
                        "attachment; filename=\"Sygic-GPS-Navigation-Maps.apks\"; "
                                + "filename*=UTF-8''Sygic-GPS-Navigation-Maps.apks"));
        assertEquals("app.apk", SourceProbeRules.dispositionFilename(
                "attachment; filename=app.apk"));
        assertEquals("", SourceProbeRules.dispositionFilename("attachment"));
        assertEquals("", SourceProbeRules.dispositionFilename(null));
    }

    @Test
    public void apkMirrorBlockAndNetworkFailuresUseWebView() {
        assertTrue(SourceProbeRules.apkMirrorWebFallback(
                "HTTP 403 for https://www.apkmirror.com/"));
        assertTrue(SourceProbeRules.apkMirrorWebFallback("timeout"));
        assertTrue(SourceProbeRules.apkMirrorWebFallback("Connection timed out"));
        assertTrue(SourceProbeRules.apkMirrorWebFallback(
                "failed to connect to www.apkmirror.com"));
        assertTrue(SourceProbeRules.apkMirrorWebFallback(
                "java.net.UnknownHostException: www.apkmirror.com"));
    }

    @Test
    public void apkMirrorContentFailuresDoNotOpenWebView() {
        assertFalse(SourceProbeRules.apkMirrorWebFallback(
                "No matching app on APKMirror"));
        assertFalse(SourceProbeRules.apkMirrorWebFallback(
                "Requested version 1.2.3 not found on APKMirror"));
        assertFalse(SourceProbeRules.apkMirrorWebFallback(null));
    }
}
