package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** JVM tests for repository URL/provider detection. */
public class ReleaseRepoTest {

    @Test
    public void githubKeepsHistoricalShorthand() {
        ReleaseRepo repo = ReleaseRepo.parse("owner/repo");
        assertEquals(ReleaseRepo.Kind.GITHUB, repo.kind);
        assertEquals("owner/repo", repo.canonical);
        assertEquals("https://api.github.com", repo.apiBase());
    }

    @Test
    public void githubReleaseUrlNormalizesToShorthand() {
        ReleaseRepo repo = ReleaseRepo.parse(
                "https://github.com/owner/repo/releases/tag/v1.2.3");
        assertEquals(ReleaseRepo.Kind.GITHUB, repo.kind);
        assertEquals("owner/repo", repo.canonical);
    }

    @Test
    public void gitlabKeepsSubgroups() {
        ReleaseRepo repo = ReleaseRepo.parse(
                "https://gitlab.com/group/sub/repo/-/releases/v1.2.3");
        assertEquals(ReleaseRepo.Kind.GITLAB, repo.kind);
        assertEquals("group/sub/repo", repo.path);
        assertEquals("https://gitlab.com/group/sub/repo", repo.canonical);
        assertEquals("https://gitlab.com/api/v4", repo.apiBase());
    }

    @Test
    public void codebergUsesGiteaApi() {
        ReleaseRepo repo = ReleaseRepo.parse(
                "https://codeberg.org/owner/repo/releases");
        assertEquals(ReleaseRepo.Kind.GITEA, repo.kind);
        assertEquals("owner/repo", repo.path);
        assertEquals("https://codeberg.org/api/v1", repo.apiBase());
        assertEquals("codeberg.org/owner/repo", repo.displayName());
    }

    @Test
    public void selfHostedForgejoIsAccepted() {
        ReleaseRepo repo = ReleaseRepo.parse(
                "https://revera.caruno.wtf/carunodev/Revera");
        assertEquals(ReleaseRepo.Kind.GITEA, repo.kind);
        assertEquals("https://revera.caruno.wtf/api/v1", repo.apiBase());
        assertEquals("carunodev/Revera", repo.path);
    }

    @Test
    public void selfHostedPortIsPreserved() {
        ReleaseRepo repo = ReleaseRepo.parse(
                "https://forge.example:8443/owner/repo");
        assertEquals(ReleaseRepo.Kind.GITEA, repo.kind);
        assertEquals("https://forge.example:8443/api/v1", repo.apiBase());
        assertEquals("https://forge.example:8443/owner/repo", repo.canonical);
    }

    @Test
    public void invalidValuesAreRejected() {
        assertNull(ReleaseRepo.parse(""));
        assertNull(ReleaseRepo.parse("not a repository"));
        assertNull(ReleaseRepo.parse("https://gitlab.com/onlyone"));
    }

    @Test
    public void storeNormalizationUsesProviders() {
        assertEquals("owner/repo",
                GitHubAppStore.normalizeRepo("https://github.com/owner/repo"));
        assertEquals("https://gitlab.com/group/repo",
                GitHubAppStore.normalizeRepo("gitlab.com/group/repo"));
        assertEquals("https://codeberg.org/owner/repo",
                GitHubAppStore.normalizeRepo("codeberg.org/owner/repo"));
        assertTrue(GitHubAppStore.displayName("https://revera.caruno.wtf/carunodev/Revera")
                .startsWith("revera.caruno.wtf/"));
    }
}
