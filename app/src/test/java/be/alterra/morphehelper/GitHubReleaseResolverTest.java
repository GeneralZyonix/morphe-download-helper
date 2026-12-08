package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

/** JVM tests for GitHub release asset ABI selection. */
public class GitHubReleaseResolverTest {

    private static final String[] ARM64 = {"arm64-v8a", "armeabi-v7a", "armeabi"};
    private static final String[] ARM32 = {"armeabi-v7a", "armeabi"};

    @Test
    public void arm64PrefersArmv8Assets() {
        assertTrue(GitHubReleaseResolver.abiScore(
                "Myspoti-2.4.1-ARMv8.apk", ARM64)
                > GitHubReleaseResolver.abiScore(
                "Myspoti-2.4.1-ARMv7.apk", ARM64));
        assertTrue(GitHubReleaseResolver.abiScore(
                "Myspoti-2.4.1-ARMv8.apk", ARM64)
                > GitHubReleaseResolver.abiScore(
                "Myspoti-2.4.1-universal.apk", ARM64));
    }

    @Test
    public void arm32PrefersArmv7Assets() {
        assertTrue(GitHubReleaseResolver.abiScore(
                "Myspoti-2.4.1-ARMv7.apk", ARM32)
                > GitHubReleaseResolver.abiScore(
                "Myspoti-2.4.1-ARMv8.apk", ARM32));
    }

    @Test
    public void unknownAbiPrefersUniversalOverArmAssets() {
        assertTrue(GitHubReleaseResolver.abiScore(
                "Myspoti-2.4.1-universal.apk", new String[]{"unknown"})
                > GitHubReleaseResolver.abiScore(
                "Myspoti-2.4.1-ARMv7.apk", new String[]{"unknown"}));
    }

    @Test
    public void githubAssetsPreferTheDeviceAbi() throws Exception {
        JSONObject release = new JSONObject(
                "{\"tag_name\":\"v1.0.0\",\"assets\":["
                        + "{\"name\":\"App-1.0.0-ARMv7.apk\","
                        + "\"browser_download_url\":\"https://example.com/armv7.apk\"},"
                        + "{\"name\":\"App-1.0.0-ARMv8.apk\","
                        + "\"browser_download_url\":\"https://example.com/armv8.apk\"}]}");
        GitHubReleaseResolver.Candidate candidate =
                GitHubReleaseResolver.assetFor(release, "owner/repo", "apk",
                        ARM64, "", ReleaseRepo.Kind.GITHUB);
        assertNotNull(candidate);
        assertEquals("https://example.com/armv8.apk", candidate.assetUrl);
        assertEquals("apk", candidate.fileType);
    }

    @Test
    public void gitlabAssetLinksAreSupported() throws Exception {
        JSONObject release = new JSONObject(
                "{\"tag_name\":\"v1.0.0\",\"assets\":{\"links\":["
                        + "{\"name\":\"App-1.0.0-universal.apk\","
                        + "\"url\":\"https://gitlab.com/group/repo/-/releases/app.apk\"}]}}");
        GitHubReleaseResolver.Candidate candidate =
                GitHubReleaseResolver.assetFor(release, "https://gitlab.com/group/repo",
                        "apk", ARM64, "", ReleaseRepo.Kind.GITLAB);
        assertNotNull(candidate);
        assertEquals("https://gitlab.com/group/repo/-/releases/app.apk",
                candidate.assetUrl);
    }

    @Test
    public void giteaAssetsUseBrowserDownloadUrl() throws Exception {
        JSONObject release = new JSONObject(
                "{\"tag_name\":\"v1.0.0\",\"assets\":["
                        + "{\"name\":\"App-1.0.0-ARMv8.apk\","
                        + "\"browser_download_url\":\"https://codeberg.org/o/r/app.apk\"}]}");
        GitHubReleaseResolver.Candidate candidate =
                GitHubReleaseResolver.assetFor(release, "https://codeberg.org/o/r",
                        "apk", ARM64, "", ReleaseRepo.Kind.GITEA);
        assertNotNull(candidate);
        assertEquals("https://codeberg.org/o/r/app.apk", candidate.assetUrl);
    }

    @Test
    public void requestedSplitTypeWins() throws Exception {
        JSONObject release = new JSONObject(
                "{\"tag_name\":\"v1.0.0\",\"assets\":["
                        + "{\"name\":\"App-1.0.0.apk\","
                        + "\"browser_download_url\":\"https://example.com/app.apk\"},"
                        + "{\"name\":\"App-1.0.0.xapk\","
                        + "\"browser_download_url\":\"https://example.com/app.xapk\"}]}");
        GitHubReleaseResolver.Candidate candidate =
                GitHubReleaseResolver.assetFor(release, "owner/repo", "xapk",
                        ARM64, "", ReleaseRepo.Kind.GITHUB);
        assertNotNull(candidate);
        assertEquals("xapk", candidate.fileType);
    }

    @Test
    public void splitPassIgnoresAPlainApkWhenNoSplitAssetExists() throws Exception {
        JSONObject release = new JSONObject(
                "{\"tag_name\":\"v1.0.0\",\"assets\":["
                        + "{\"name\":\"App-1.0.0.apk\","
                        + "\"browser_download_url\":\"https://example.com/app.apk\"}]}");
        assertNull(GitHubReleaseResolver.assetFor(
                release, "owner/repo", "xapk", ARM64, "",
                ReleaseRepo.Kind.GITHUB, false));
        GitHubReleaseResolver.Candidate plain = GitHubReleaseResolver.assetFor(
                release, "owner/repo", "xapk", ARM64, "",
                ReleaseRepo.Kind.GITHUB, true);
        assertNotNull(plain);
        assertEquals("apk", plain.fileType);
    }

    @Test
    public void splitPassStillPrefersTheSplitAsset() throws Exception {
        JSONObject release = new JSONObject(
                "{\"tag_name\":\"v1.0.0\",\"assets\":["
                        + "{\"name\":\"App-1.0.0.apk\","
                        + "\"browser_download_url\":\"https://example.com/app.apk\"},"
                        + "{\"name\":\"App-1.0.0.xapk\","
                        + "\"browser_download_url\":\"https://example.com/app.xapk\"}]}");
        GitHubReleaseResolver.Candidate candidate = GitHubReleaseResolver.assetFor(
                release, "owner/repo", "apks", ARM64, "",
                ReleaseRepo.Kind.GITHUB, false);
        assertNotNull(candidate);
        assertEquals("xapk", candidate.fileType);
    }
}
