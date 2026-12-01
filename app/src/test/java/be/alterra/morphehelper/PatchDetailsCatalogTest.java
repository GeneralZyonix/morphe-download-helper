package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PatchDetailsCatalogTest {

    @Test
    public void comparesNumericVersionParts() {
        assertTrue(PatchDetailsCatalog.compareVersionNames(
                "21.30.216", "21.29.999") > 0);
        assertTrue(PatchDetailsCatalog.compareVersionNames(
                "2.0", "1.999") > 0);
        assertEquals(0, PatchDetailsCatalog.compareVersionNames(
                "1.2.3", "1.2.3.0"));
        assertEquals(0, PatchDetailsCatalog.compareVersionNames(
                "1.2.551000-stub", "1.2.551000"));
        assertTrue(PatchDetailsCatalog.compareVersionNames(
                "2025.03.02.732962214.Release",
                "2025.03.01.999999999") > 0);
    }

    @Test
    public void treatsMissingVersionsAsZero() {
        assertEquals(0, PatchDetailsCatalog.compareVersionNames(null, ""));
        assertTrue(PatchDetailsCatalog.compareVersionNames("1", null) > 0);
    }
}
