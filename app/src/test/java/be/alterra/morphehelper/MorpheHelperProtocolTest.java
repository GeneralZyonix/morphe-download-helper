package be.alterra.morphehelper;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MorpheHelperProtocolTest {

    @Test
    public void formFactorDefaultsToMobile() {
        assertEquals("mobile", MorpheHelperProtocol.normalizeFormFactor(null));
        assertEquals("mobile", MorpheHelperProtocol.normalizeFormFactor(""));
        assertEquals("mobile", MorpheHelperProtocol.normalizeFormFactor("phone"));
        assertEquals("mobile", MorpheHelperProtocol.normalizeFormFactor("unknown"));
    }

    @Test
    public void formFactorAcceptsProtocolThreeValues() {
        assertEquals("mobile", MorpheHelperProtocol.normalizeFormFactor("mobile"));
        assertEquals("tv", MorpheHelperProtocol.normalizeFormFactor("TV"));
        assertEquals("wearable", MorpheHelperProtocol.normalizeFormFactor("Wearable"));
        assertEquals("automotive", MorpheHelperProtocol.normalizeFormFactor(" automotive "));
    }

    @Test
    public void deviceVersionCodeWinsWhenPresent() {
        long[] requestCodes = new long[]{100, 101, 102};
        assertArrayEquals(new long[]{101},
                MorpheHelperProtocol.preferredVersionCodes(requestCodes, 101));
        assertArrayEquals(requestCodes,
                MorpheHelperProtocol.preferredVersionCodes(requestCodes, -1));
        assertArrayEquals(requestCodes,
                MorpheHelperProtocol.preferredVersionCodes(requestCodes, 0));
    }

    @Test
    public void minimumSdkIsCheckedAgainstTheDevice() {
        assertTrue(MorpheHelperProtocol.supportsDevice(-1, 36));
        assertTrue(MorpheHelperProtocol.supportsDevice(33, 36));
        assertTrue(MorpheHelperProtocol.supportsDevice(36, 36));
        assertFalse(MorpheHelperProtocol.supportsDevice(37, 36));
    }
}
