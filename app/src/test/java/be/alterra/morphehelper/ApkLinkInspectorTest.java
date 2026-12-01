package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class ApkLinkInspectorTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void distinguishesDirectFilesFromRepositoryPages() {
        assertTrue(ApkLinkInspector.looksLikeDirectFile(
                "https://files.example.com/api/shares/abc/files/123?download=true"));
        assertTrue(ApkLinkInspector.looksLikeDirectFile(
                "https://example.com/download/app.apk"));
        assertTrue(ApkLinkInspector.looksLikeDirectFile(
                "https://example.com/download/app.xapk"));
        assertFalse(ApkLinkInspector.looksLikeDirectFile(
                "https://github.com/owner/repo"));
        assertFalse(ApkLinkInspector.looksLikeDirectFile(
                "https://github.com/owner/repo/releases/tag/v1.0"));
        assertFalse(ApkLinkInspector.looksLikeDirectFile(
                "https://revera.caruno.wtf/carunodev/Revera"));
        assertFalse(ApkLinkInspector.looksLikeDirectFile(
                "https://revera.caruno.wtf/carunodev/Revera/releases/tag/v1.0.10"));
    }

    @Test
    public void detectsSplitArchiveLinks() {
        assertTrue(ApkLinkInspector.isSplitArchive(
                "https://example.com/app.xapk"));
        assertTrue(ApkLinkInspector.isSplitArchive(
                "https://example.com/app.APKS?download=1"));
        assertTrue(ApkLinkInspector.isSplitArchive(
                "https://example.com/app.apkm#fragment"));
        assertFalse(ApkLinkInspector.isSplitArchive(
                "https://example.com/app.apk"));
        assertFalse(ApkLinkInspector.isSplitArchive(
                "https://github.com/owner/repo/releases/tag/v1.0"));
    }

    @Test
    public void findsRootBaseApkBeforeConfigSplits() throws Exception {
        File zip = archive("base.apk", "config.arm64_v8a.apk", "manifest.json");
        try (ZipFile file = new ZipFile(zip)) {
            assertEquals("base.apk", ApkLinkInspector.findBaseApkEntry(file));
        }
    }

    @Test
    public void findsMasterSplitInApks() throws Exception {
        File zip = archive("splits/base-master.apk",
                "splits/base-arm64_v8a.apk", "toc.pb");
        try (ZipFile file = new ZipFile(zip)) {
            assertEquals("splits/base-master.apk",
                    ApkLinkInspector.findBaseApkEntry(file));
        }
    }

    @Test
    public void ignoresConfigOnlyArchives() throws Exception {
        File zip = archive("config.arm64_v8a.apk", "config.en.apk");
        try (ZipFile file = new ZipFile(zip)) {
            assertNull(ApkLinkInspector.findBaseApkEntry(file));
        }
    }

    private File archive(String... names) throws Exception {
        File file = folder.newFile("archive.zip");
        try (ZipOutputStream output =
                     new ZipOutputStream(new FileOutputStream(file))) {
            for (String name : names) {
                output.putNextEntry(new ZipEntry(name));
                output.write(new byte[]{1, 2, 3});
                output.closeEntry();
            }
        }
        return file;
    }
}
