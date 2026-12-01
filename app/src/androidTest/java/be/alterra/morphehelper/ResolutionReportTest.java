package be.alterra.morphehelper;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ResolutionReportTest {

    @Test
    public void tracksSourceTimeouts() {
        Context context = InstrumentationRegistry.getInstrumentation()
                .getTargetContext();
        ResolutionReport report = new ResolutionReport(context, "MovieBox",
                "com.community.oneroom", "4.0.04.1127.03", "apk",
                "arm64-v8a");
        assertFalse(report.hasTimeoutFailure());

        report.record(SourceSettings.UPTODOWN, false,
                "Connection timed out");
        assertTrue(report.hasTimeoutFailure());
    }
}
