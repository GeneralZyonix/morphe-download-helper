package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SourceHealthPauseTest {

    private static final String KEY = "test-source";

    private Context context;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation()
                .getTargetContext();
        SourceHealth.clear(context);
    }

    @After
    public void tearDown() {
        SourceHealth.clear(context);
    }

    @Test
    public void fiveTransportFailuresPauseTheSource() {
        for (int i = 0; i < 4; i++) {
            SourceHealth.record(context, KEY, false, "timeout", 100L, true);
        }
        assertFalse(SourceHealth.isPaused(context, KEY));

        SourceHealth.record(context, KEY, false, "timeout", 100L, true);
        assertTrue(SourceHealth.isPaused(context, KEY));
        assertEquals(5, SourceHealth.stats(context, KEY)
                .consecutiveTransportFailures);
    }

    @Test
    public void missingPackagesDoNotPauseTheSource() {
        for (int i = 0; i < 8; i++) {
            SourceHealth.record(context, KEY, false,
                    "Requested version not found", 100L, false);
        }
        assertFalse(SourceHealth.isPaused(context, KEY));
    }

    @Test
    public void aSuccessClearsTheStreakAndPause() {
        for (int i = 0; i < 5; i++) {
            SourceHealth.record(context, KEY, false, "HTTP 503", 100L, true);
        }
        assertTrue(SourceHealth.isPaused(context, KEY));

        SourceHealth.record(context, KEY, true, "HTTP 200", 100L, false);
        assertFalse(SourceHealth.isPaused(context, KEY));
        assertEquals(0, SourceHealth.stats(context, KEY)
                .consecutiveTransportFailures);
    }

    @Test
    public void resumeClearsThePauseButKeepsCounters() {
        for (int i = 0; i < 5; i++) {
            SourceHealth.record(context, KEY, false, "timeout", 100L, true);
        }
        int failures = SourceHealth.stats(context, KEY).failures;

        SourceHealth.resume(context, KEY);

        assertFalse(SourceHealth.isPaused(context, KEY));
        assertEquals(0, SourceHealth.stats(context, KEY)
                .consecutiveTransportFailures);
        assertEquals(failures, SourceHealth.stats(context, KEY).failures);
    }
}
