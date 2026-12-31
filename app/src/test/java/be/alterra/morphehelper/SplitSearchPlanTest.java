package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

/** JVM tests for the split-then-plain source passes. */
public class SplitSearchPlanTest {

    @Test
    public void splitTypesSearchForASplitBeforeAPlainApk() {
        for (String type : new String[]{"xapk", "XAPK", "apks", "apkm"}) {
            assertEquals(java.util.Arrays.asList(
                            SplitSearchPlan.Pass.SPLIT, SplitSearchPlan.Pass.PLAIN),
                    SplitSearchPlan.passes(type));
            assertFalse(SplitSearchPlan.acceptPlain(type, SplitSearchPlan.Pass.SPLIT));
            assertTrue(SplitSearchPlan.acceptPlain(type, SplitSearchPlan.Pass.PLAIN));
        }
    }

    @Test
    public void plainRequestsStayOnOnePass() {
        assertEquals(java.util.Collections.singletonList(SplitSearchPlan.Pass.PLAIN),
                SplitSearchPlan.passes("apk"));
        assertEquals(java.util.Collections.singletonList(SplitSearchPlan.Pass.PLAIN),
                SplitSearchPlan.passes(null));
        assertTrue(SplitSearchPlan.acceptPlain("apk", SplitSearchPlan.Pass.SPLIT));
    }

    @Test
    public void plainPassAsksForTheStandaloneAssetType() {
        assertEquals("apk", SplitSearchPlan.lookupFileType(
                "xapk", SplitSearchPlan.Pass.PLAIN));
        assertEquals("apk", SplitSearchPlan.lookupFileType(
                "apks", SplitSearchPlan.Pass.PLAIN));
        assertEquals("xapk", SplitSearchPlan.lookupFileType(
                "xapk", SplitSearchPlan.Pass.SPLIT));
        assertEquals("apk", SplitSearchPlan.lookupFileType(
                "apk", SplitSearchPlan.Pass.PLAIN));
    }

    @Test
    public void preferredManualPlainLinkIsNotDeferredOnTheSplitPass() {
        assertFalse(SplitSearchPlan.shouldDeferManualPlainLink(
                "apks", SplitSearchPlan.Pass.SPLIT, true, true));
        assertTrue(SplitSearchPlan.shouldDeferManualPlainLink(
                "apks", SplitSearchPlan.Pass.SPLIT, false, true));
        assertFalse(SplitSearchPlan.shouldDeferManualPlainLink(
                "apks", SplitSearchPlan.Pass.PLAIN, false, true));
        assertFalse(SplitSearchPlan.shouldDeferManualPlainLink(
                "apks", SplitSearchPlan.Pass.SPLIT, false, false));
        assertFalse(SplitSearchPlan.shouldDeferManualPlainLink(
                "apk", SplitSearchPlan.Pass.SPLIT, false, true));
    }

    @Test
    public void deferredSourceIsNotAnAttempt() {
        Set<String> attempted = new HashSet<>();
        attempted.add("apkmirror");
        attempted.add("apkpure");

        SplitSearchPlan.releaseIfDeferred(attempted, "apkmirror", true);
        SplitSearchPlan.releaseIfDeferred(attempted, "apkpure", false);

        assertFalse(attempted.contains("apkmirror"));
        assertTrue(attempted.contains("apkpure"));
    }

    @Test
    public void plainApkUrlsAreNotSplitArchives() {
        assertTrue(SplitSearchPlan.isPlainApkUrl(
                "https://example.test/app-1.0.0.apk"));
        assertTrue(SplitSearchPlan.isPlainApkUrl(
                "https://example.test/app.apk?token=1"));
        assertFalse(SplitSearchPlan.isPlainApkUrl(
                "https://example.test/app-1.0.0.xapk"));
        assertFalse(SplitSearchPlan.isPlainApkUrl(
                "https://example.test/app.apks"));
        assertFalse(SplitSearchPlan.isPlainApkUrl(
                "https://example.test/app.apkm"));
        assertTrue(SplitSearchPlan.isSplitUrl(
                "https://example.test/app-1.0.0.xapk"));
    }
}
