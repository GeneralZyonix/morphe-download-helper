package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.TreeSet;

public class ManualPatchStoreTest {

    @Test
    public void parsesImportedCommaListAndDropsInvalidPackages() {
        Set<String> parsed = ManualPatchStore.parseCommaSeparated(
                " com.example.two,invalid,com.example.one, ,com.example.two");

        assertEquals(new TreeSet<>(Arrays.asList(
                "com.example.one", "com.example.two")), parsed);
    }

    @Test
    public void serializesSortedLinesAndRoundTrips() {
        Set<String> marked = new LinkedHashSet<>(Arrays.asList(
                "com.zeta.app", "com.alpha.app"));
        String serialized = ManualPatchStore.serialize(marked);

        assertEquals("com.alpha.app\ncom.zeta.app", serialized);
        assertEquals(new TreeSet<>(Arrays.asList(
                "com.alpha.app", "com.zeta.app")),
                ManualPatchStore.parseLines(serialized));
    }
}
