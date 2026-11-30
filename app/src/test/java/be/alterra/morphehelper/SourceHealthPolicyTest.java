package be.alterra.morphehelper;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SourceHealthPolicyTest {

    @Test
    public void connectionFailuresCount() {
        assertTrue(SourceHealthPolicy.isTransportFailure(
                "timeout"));
        assertTrue(SourceHealthPolicy.isTransportFailure(
                "Failed to connect to apkmirror.com"));
        assertTrue(SourceHealthPolicy.isTransportFailure(
                "Unable to resolve host \"api.example.com\""));
        assertTrue(SourceHealthPolicy.isTransportFailure(
                "HTTP 503 from APKPure API"));
        assertTrue(SourceHealthPolicy.isTransportFailure(
                "HTTP 429 from APKPure API"));
        assertTrue(SourceHealthPolicy.isTransportFailure(
                "SSL handshake failed"));
        assertTrue(SourceHealthPolicy.isTransportFailure(
                "unexpected end of stream"));
    }

    @Test
    public void packageAndVersionMissesDoNotCount() {
        assertFalse(SourceHealthPolicy.isTransportFailure(
                "Requested version not found on F-Droid"));
        assertFalse(SourceHealthPolicy.isTransportFailure(
                "APKPure API returned no versions"));
        assertFalse(SourceHealthPolicy.isTransportFailure(
                "No matching APK found"));
        assertFalse(SourceHealthPolicy.isTransportFailure(
                "Version mismatch: expected 123, got 456"));
        assertFalse(SourceHealthPolicy.isTransportFailure(
                "Appteka returned a different package"));
        assertFalse(SourceHealthPolicy.isTransportFailure(
                "HTTP 404 from APKMirror"));
    }

    @Test
    public void cancellationDoesNotCount() {
        assertFalse(SourceHealthPolicy.isTransportFailure("Cancelled"));
        assertFalse(SourceHealthPolicy.isTransportFailure("interrupted"));
        assertFalse(SourceHealthPolicy.isTransportFailure(null));
        assertFalse(SourceHealthPolicy.isTransportFailure(""));
    }

    @Test
    public void pauseHappensAfterFiveConsecutiveFailures() {
        assertFalse(SourceHealthPolicy.shouldPause(0));
        assertFalse(SourceHealthPolicy.shouldPause(4));
        assertTrue(SourceHealthPolicy.shouldPause(5));
        assertTrue(SourceHealthPolicy.shouldPause(9));
    }
}
