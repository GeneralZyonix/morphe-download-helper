package be.alterra.morphehelper;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MorpheRequestTest {

    private static MorpheRequest request(int protocol, String formFactor,
                                         long deviceVersionCode, int minSdk) {
        return new MorpheRequest(
                "com.example.app", "Example", "1.2.3",
                new long[]{1203, 1204}, "apk", new String[]{"arm64-v8a"},
                protocol, "https://example.test/fallback", false,
                formFactor, deviceVersionCode, minSdk, 0xff336699,
                "https://example.test/web-search");
    }

    @Test
    public void protocolOneAndTwoAreStillRecognised() {
        assertFalse(request(1, null, -1, -1).isProtocol3OrNewer());
        assertFalse(request(2, null, -1, -1).isProtocol3OrNewer());
        assertTrue(request(3, "mobile", -1, -1).isProtocol3OrNewer());
    }

    @Test
    public void missingFormFactorMeansPhone() {
        MorpheRequest legacy = request(2, null, -1, -1);
        assertEquals("mobile", legacy.formFactor);
        assertFalse(legacy.isNonPhone());
        assertTrue(request(3, "tv", -1, -1).isNonPhone());
    }

    @Test
    public void deviceBuildCodeOverridesTheVersionCodeList() {
        assertArrayEquals(new long[]{1204},
                request(3, "mobile", 1204, -1).validationCodes());
        assertArrayEquals(new long[]{1203, 1204},
                request(3, "mobile", -1, -1).validationCodes());
    }

    @Test
    public void minimumSdkIsOptional() {
        assertTrue(request(3, "mobile", -1, -1)
                .supportsDevice(36));
        assertTrue(request(3, "mobile", -1, 33)
                .supportsDevice(36));
        assertFalse(request(3, "mobile", -1, 37)
                .supportsDevice(36));
    }
}
