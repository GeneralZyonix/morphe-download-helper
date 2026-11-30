package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.util.Collection;

/** Smoke tests for the Morphe shell. */
@RunWith(AndroidJUnit4.class)
public class MorphePreviewTest {

    private Context context;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
    }

    @After
    public void tearDown() {
        if (context != null) {
            DownloadHistory.clear(context);
        }
        PatchSourceCatalog.clearTestOverride();
    }

    @Test
    public void shellShowsTheFiveDestinationsAndHero() {
        try (ActivityScenario<MorphePreviewActivity> scenario =
                     ActivityScenario.launch(MorphePreviewActivity.class)) {
            scenario.onActivity(activity -> {
                View root = activity.getWindow().getDecorView();
                assertTrue(containsText(root, "Home"));
                assertTrue(containsText(root, "Downloads"));
                assertTrue(containsText(root, "Sources"));
                assertTrue(containsText(root, "Patches"));
                assertTrue(containsText(root, "Settings"));
                assertTrue(containsText(root, "Fetch the original APK."));
            });
        }
    }

    @Test
    public void patchesTabRendersAFakeCatalog() throws Exception {
        PatchSourceCatalog catalog = PatchSourceCatalog.parse("{"
                + "\"version\":1,\"dataHash\":\"test\","
                + "\"generatedAt\":\"2026-11-21T03:49:50Z\","
                + "\"sources\":[{\"source\":\"github\","
                + "\"repo\":\"MorpheApp/morphe-patches\",\"name\":\"MorpheApp\","
                + "\"description\":\"Official patches\",\"avatar\":\"\","
                + "\"updatedAt\":1795182964000,\"stars\":5000,"
                + "\"isPreRelease\":false,\"isArchived\":false,"
                + "\"isOfficial\":true}],"
                + "\"apps\":{\"com.google.android.youtube\":{"
                + "\"name\":\"YouTube\",\"icon\":\"\",\"installs\":10000000000,"
                + "\"sources\":[[0,1795182964000,121]]}}}");
        PatchSourceCatalog.setTestOverride(catalog);
        try (ActivityScenario<MorphePreviewActivity> scenario =
                     ActivityScenario.launch(MorphePreviewActivity.class)) {
            scenario.onActivity(activity -> clickTab(activity, "Patches"));
            waitForTabSlide();
            scenario.onActivity(activity -> {
                View root = activity.getWindow().getDecorView();
                assertTrue(containsText(root, "YouTube"));
            });
        } finally {
            PatchSourceCatalog.clearTestOverride();
        }
    }

    @Test
    public void downloadsTabShowsTheLocalApkList() {
        DownloadHistory.clear(context);
        try (ActivityScenario<MorphePreviewActivity> scenario =
                     ActivityScenario.launch(MorphePreviewActivity.class)) {
            scenario.onActivity(activity -> {
                clickTab(activity, "Downloads");
                assertTrue(containsText(activity.getWindow().getDecorView(),
                        activity.getString(R.string.preview_downloads_subtitle)));
            });
        }
    }

    @Test
    public void downloadHistoryPersistsAndRemovesEntries() {
        DownloadHistory.clear(context);
        File first = new File(context.getCacheDir(), "history-one.apk");
        File second = new File(context.getCacheDir(), "history-two.apk");
        DownloadHistory.record(context, "History One", "com.example.one",
                "1.0", "apk", "Test source", first);
        DownloadHistory.record(context, "History Two", "com.example.two",
                "2.0", "apk", "Test source", second);

        assertEquals(2, DownloadHistory.list(context).size());
        String firstId = DownloadHistory.list(context).get(1).id;
        DownloadHistory.remove(context, firstId);
        assertEquals(1, DownloadHistory.list(context).size());
        DownloadHistory.clear(context);
        assertTrue(DownloadHistory.list(context).isEmpty());
    }

    @Test
    public void removedHistoryEntryStillAppearsInDownloads() {
        DownloadHistory.clear(context);
        File missing = new File(context.getCacheDir(), "missing-history.apk");
        DownloadHistory.record(context, "Missing History App", "com.example.missing",
                "3.0", "apk", "Test source", missing);
        try (ActivityScenario<MorphePreviewActivity> scenario =
                     ActivityScenario.launch(MorphePreviewActivity.class)) {
            scenario.onActivity(activity -> {
                clickTab(activity, "Downloads");
                View root = activity.getWindow().getDecorView();
                assertTrue(containsText(root, "Missing History App"));
                assertTrue(containsPartialText(root, "Removed"));
            });
        } finally {
            DownloadHistory.clear(context);
        }
    }

    @Test
    public void sourcesTabEmbedsTheSourceControls() {
        try (ActivityScenario<MorphePreviewActivity> scenario =
                     ActivityScenario.launch(MorphePreviewActivity.class)) {
            scenario.onActivity(activity -> {
                clickTab(activity, "Sources");
                View root = activity.getWindow().getDecorView();
                assertTrue(containsText(root, "Changes apply immediately."));
                assertTrue(containsText(root, "Morphe link"));
                assertTrue(containsText(root,
                        "Play catalogue search with a specific build and ABI"));
            });
        }
    }

    @Test
    public void settingsTabStaysInsideTheShell() {
        try (ActivityScenario<MorphePreviewActivity> scenario =
                     ActivityScenario.launch(MorphePreviewActivity.class)) {
            scenario.onActivity(activity -> {
                clickTab(activity, "Settings");
                View root = activity.getWindow().getDecorView();
                assertTrue(containsText(root,
                        "Choose a section. It opens in a sheet over this screen."));
                assertTrue(containsText(root, "Downloads & storage"));
            });
        }
    }

    @Test
    public void settingsSectionOpensASheetOnly() {
        try (ActivityScenario<MorphePreviewActivity> scenario =
                     ActivityScenario.launch(MorphePreviewActivity.class)) {
            scenario.onActivity(activity -> clickTab(activity, "Settings"));
            waitForTabSlide();
            scenario.onActivity(activity -> clickTab(activity, "Downloads & storage"));
            SettingsActivity settings = awaitSettingsActivity();
            assertNotNull("SettingsActivity was not resumed", settings);
            assertTrue("Section sheet did not use sheet-only mode",
                    settings.getIntent().getBooleanExtra(
                            SettingsActivity.EXTRA_SHEET_ONLY, false));
            settings.finish();
        }
    }

    @Test
    public void backFromAnotherTabReturnsHome() {
        try (ActivityScenario<MorphePreviewActivity> scenario =
                     ActivityScenario.launch(MorphePreviewActivity.class)) {
            scenario.onActivity(activity -> clickTab(activity, "Settings"));
            waitForTabSlide();
            scenario.onActivity(MorphePreviewActivity::onBackPressed);
            waitForTabSlide();
            scenario.onActivity(activity -> assertTrue(containsText(
                    activity.getWindow().getDecorView(),
                    "Fetch the original APK.")));
        }
    }

    private static SettingsActivity awaitSettingsActivity() {
        long deadline = SystemClock.uptimeMillis() + 3000L;
        while (SystemClock.uptimeMillis() < deadline) {
            final SettingsActivity[] found = new SettingsActivity[1];
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                Collection<Activity> resumed = ActivityLifecycleMonitorRegistry
                        .getInstance().getActivitiesInStage(Stage.RESUMED);
                for (Activity activity : resumed) {
                    if (activity instanceof SettingsActivity) {
                        found[0] = (SettingsActivity) activity;
                        return;
                    }
                }
            });
            if (found[0] != null) {
                return found[0];
            }
            SystemClock.sleep(100L);
        }
        return null;
    }

    private static void waitForTabSlide() {
        try {
            Thread.sleep(350);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    private static void clickTab(MorphePreviewActivity activity, String label) {
        TextView view = findText(activity.getWindow().getDecorView(), label);
        assertNotNull("Missing tab label: " + label, view);
        View target = view;
        while (target != null && !target.isClickable()) {
            target = target.getParent() instanceof View
                    ? (View) target.getParent() : null;
        }
        assertNotNull("Tab label is not clickable: " + label, target);
        target.performClick();
    }

    private static boolean containsText(View view, String text) {
        return findText(view, text) != null;
    }

    private static boolean containsPartialText(View view, String text) {
        if (view instanceof TextView) {
            CharSequence value = ((TextView) view).getText();
            if (value != null && value.toString().contains(text)) {
                return true;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (containsPartialText(group.getChildAt(i), text)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static TextView findText(View view, String text) {
        if (view instanceof TextView) {
            CharSequence value = ((TextView) view).getText();
            if (value != null && text.contentEquals(value)) {
                return (TextView) view;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView match = findText(group.getChildAt(i), text);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }
}
