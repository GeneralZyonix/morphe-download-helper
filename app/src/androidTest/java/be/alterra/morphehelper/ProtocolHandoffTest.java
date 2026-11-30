package be.alterra.morphehelper;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Exercises the Morphe request boundary without a real APK source. Protocol
 * fields, the minimum-SDK gate, and the device build code are all observable
 * in the helper log before any download starts.
 */
@RunWith(AndroidJUnit4.class)
public class ProtocolHandoffTest {

    private static final long WAIT_MS = 8_000L;

    private Context context;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation()
                .getTargetContext();
        HelperLog.init(context);
        HelperLog.clear();
    }

    private Intent request(String pkg, String version, int protocol,
                           long[] versionCodes) {
        Intent intent = new Intent(context, DownloadActivity.class)
                .setAction("app.morphe.manager.action.DOWNLOAD_ORIGINAL_APK")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(MorpheRequest.EXTRA_PACKAGE_NAME, pkg)
                .putExtra(MorpheRequest.EXTRA_VERSION_NAME, version)
                .putExtra(MorpheRequest.EXTRA_FILE_TYPE, "apk")
                .putExtra(MorpheRequest.EXTRA_PROTOCOL_VERSION, protocol)
                .putExtra(MorpheRequest.EXTRA_SUPPORTED_ABIS,
                        new String[]{"x86_64"});
        if (versionCodes != null) {
            intent.putExtra(MorpheRequest.EXTRA_VERSION_CODES, versionCodes);
        }
        return intent;
    }

    @Test
    public void protocolOneStillLooksLikeAMobileRequest() throws Exception {
        Intent intent = request("com.example.protocol1", "1.0", 1, null);
        try (ActivityScenario<DownloadActivity> ignored =
                     ActivityScenario.launch(intent)) {
            String log = waitFor("Request pkg=com.example.protocol1");
            assertTrue(log.contains("protocol=1"));
            assertTrue(log.contains("formFactor=mobile"));
            assertTrue(log.contains("deviceVersionCode=-1"));
            assertTrue(log.contains("minSdk=-1"));
        }
    }

    @Test
    public void protocolThreeFieldsReachTheRequest() throws Exception {
        Intent intent = request("com.example.protocol3", "1.0", 3, null)
                .putExtra(MorpheHelperProtocol.EXTRA_FORM_FACTOR, "tv")
                .putExtra(MorpheHelperProtocol.EXTRA_DEVICE_VERSION_CODE,
                        4242L)
                .putExtra(MorpheHelperProtocol.EXTRA_MIN_SDK, 32)
                .putExtra(MorpheHelperProtocol.EXTRA_APP_COLOR, 0xff123456)
                .putExtra(MorpheHelperProtocol.EXTRA_WEB_SEARCH_URL,
                        "https://invalid.example.invalid/search");
        try (ActivityScenario<DownloadActivity> ignored =
                     ActivityScenario.launch(intent)) {
            String log = waitFor("Request pkg=com.example.protocol3");
            assertTrue(log.contains("protocol=3"));
            assertTrue(log.contains("formFactor=tv"));
            assertTrue(log.contains("deviceVersionCode=4242"));
            assertTrue(log.contains("minSdk=32"));
            assertTrue(log.contains("appColor=ff123456"));
            assertTrue(log.contains(
                    "webSearch=https://invalid.example.invalid/search"));

            // The TV path tries Morphe's web search before the resolver. The
            // invalid host fails fast, which proves the attempt happened.
            String ordered = waitFor("Morphe web search failed");
            assertTrue(ordered.contains("Using deviceVersionCode=4242"));
        }
    }

    @Test
    public void deviceBuildCodeWinsOverTheVersionCodeList() throws Exception {
        Intent intent = request("com.example.devicecode", "1.0", 3,
                new long[]{111, 222})
                .putExtra(MorpheHelperProtocol.EXTRA_DEVICE_VERSION_CODE,
                        222L);
        try (ActivityScenario<DownloadActivity> ignored =
                     ActivityScenario.launch(intent)) {
            String log = waitFor("Using deviceVersionCode=222");
            assertTrue(log.contains("for com.example.devicecode"));
        }
    }

    @Test
    public void newerMinimumSdkFailsBeforeAnySourceRuns() throws Exception {
        Intent intent = request("com.example.minsdk", "1.0", 3, null)
                .putExtra(MorpheHelperProtocol.EXTRA_MIN_SDK,
                        Build.VERSION.SDK_INT + 1);
        try (ActivityScenario<DownloadActivity> ignored =
                     ActivityScenario.launch(intent)) {
            String log = waitFor("This build requires Android API");
            assertTrue(log.contains("device is API " + Build.VERSION.SDK_INT));
            assertFalse(log.contains("Source order:"));
        }
    }

    private String waitFor(String needle) throws Exception {
        long deadline = System.currentTimeMillis() + WAIT_MS;
        String last = "";
        while (System.currentTimeMillis() < deadline) {
            last = readLog();
            if (last.contains(needle)) {
                return last;
            }
            Thread.sleep(100L);
        }
        fail("Log did not contain \"" + needle + "\":\n" + last);
        return last;
    }

    private String readLog() {
        File file = HelperLog.getLogFile();
        if (file == null || !file.isFile()) {
            return "";
        }
        try (FileInputStream input = new FileInputStream(file);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8_192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return output.toString(StandardCharsets.UTF_8.name());
        } catch (Exception error) {
            return "";
        }
    }
}
