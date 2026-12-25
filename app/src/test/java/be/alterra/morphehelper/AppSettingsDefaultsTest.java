package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** JVM tests for the storage defaults applied to new installs and upgrades. */
public class AppSettingsDefaultsTest {

    @Test
    public void newInstallsDefaultToInternalCacheAndOneHourCleanup() {
        assertEquals(AppSettings.LOCATION_INTERNAL,
                AppSettings.defaultLocation(false, 35));
        assertEquals(AppSettings.LOCATION_INTERNAL,
                AppSettings.defaultLocation(false, 28));
        assertEquals(AppSettings.HOUR_1, AppSettings.defaultRetention(false));
    }

    @Test
    public void existingInstallsKeepThePreviousDefaults() {
        assertEquals(AppSettings.LOCATION_PUBLIC,
                AppSettings.defaultLocation(true, 35));
        assertEquals(AppSettings.LOCATION_INTERNAL,
                AppSettings.defaultLocation(true, 28));
        assertEquals(AppSettings.KEEP, AppSettings.defaultRetention(true));
    }
}
