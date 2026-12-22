package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class AbiCompatibilityTest {

    @Test
    public void recognisesAbiTokensInSplitNames() {
        assertEquals("arm64-v8a",
                AbiCompatibility.abiInName("config.arm64_v8a.apk"));
        assertEquals("armeabi-v7a",
                AbiCompatibility.abiInName("config.armeabi_v7a.apk"));
        assertEquals("x86_64",
                AbiCompatibility.abiInName("split_config.x86_64.apk"));
        assertEquals("x86",
                AbiCompatibility.abiInName("split_config.x86.apk"));
        assertEquals("", AbiCompatibility.abiInName("config.xxhdpi.apk"));
        assertEquals("", AbiCompatibility.abiInName("com.morpheus.reader.apk"));
    }

    @Test
    public void checksNativeAbisAgainstSupportedDeviceAbis() {
        Set<String> arm64 = new HashSet<>(Arrays.asList("arm64-v8a"));
        Set<String> v7a = new HashSet<>(Arrays.asList("armeabi-v7a"));

        assertTrue(AbiCompatibility.isCompatible(
                arm64, new String[]{"arm64-v8a"}));
        assertFalse(AbiCompatibility.isCompatible(
                v7a, new String[]{"arm64-v8a"}));
        assertTrue(AbiCompatibility.isCompatible(
                new HashSet<>(), new String[]{"arm64-v8a"}));
        assertTrue(AbiCompatibility.isCompatible(
                v7a, new String[]{"arm64-v8a", "armeabi-v7a"}));
        assertTrue(AbiCompatibility.isCompatible(v7a, new String[0]));
        assertFalse(AbiCompatibility.isCompatible(
                arm64, new String[]{"x86_64"}));
    }

    @Test
    public void extractsNativeAbisFromStandaloneApk() throws Exception {
        byte[] bytes = zipBytes(
                "AndroidManifest.xml", "manifest",
                "lib/armeabi-v7a/libfoo.so", "native");
        File apk = writeTemp(".apk", bytes);
        try {
            assertEquals(new HashSet<>(Arrays.asList("armeabi-v7a")),
                    DownloadedFileValidator.nativeAbis(apk));
        } finally {
            //noinspection ResultOfMethodCallIgnored
            apk.delete();
        }
    }

    @Test
    public void extractsAbiFromSplitArchiveEntryNames() throws Exception {
        byte[] bytes = zipBytes(
                "manifest.json", "{}",
                "base.apk", "base",
                "config.armeabi_v7a.apk", "abi",
                "config.xxhdpi.apk", "dpi");
        File xapk = writeTemp(".xapk", bytes);
        try {
            assertEquals(new HashSet<>(Arrays.asList("armeabi-v7a")),
                    DownloadedFileValidator.nativeAbis(xapk));
        } finally {
            //noinspection ResultOfMethodCallIgnored
            xapk.delete();
        }
    }

    @Test
    public void readsNestedApkWhenArchiveNamesDoNotIdentifyAbi() throws Exception {
        byte[] nested = zipBytes(
                "AndroidManifest.xml", "manifest",
                "lib/arm64-v8a/libfoo.so", "native");
        java.io.ByteArrayOutputStream outer = new java.io.ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(outer)) {
            zip.putNextEntry(new ZipEntry("base.apk"));
            zip.write(nested);
            zip.closeEntry();
        }
        File archive = writeTemp(".apks", outer.toByteArray());
        try {
            assertEquals(new HashSet<>(Arrays.asList("arm64-v8a")),
                    DownloadedFileValidator.nativeAbis(archive));
        } finally {
            //noinspection ResultOfMethodCallIgnored
            archive.delete();
        }
    }

    private static byte[] zipBytes(String... namesAndValues) throws Exception {
        java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            for (int i = 0; i + 1 < namesAndValues.length; i += 2) {
                zip.putNextEntry(new ZipEntry(namesAndValues[i]));
                zip.write(namesAndValues[i + 1].getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        return output.toByteArray();
    }

    private static File writeTemp(String suffix, byte[] bytes) throws Exception {
        File file = File.createTempFile("morphe-abi-", suffix);
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write(bytes);
        }
        return file;
    }
}
