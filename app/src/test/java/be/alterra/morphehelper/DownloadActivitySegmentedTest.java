package be.alterra.morphehelper;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DownloadActivitySegmentedTest {

    @Test
    public void skipsUnreliableRangeProbeHosts() {
        assertFalse(DownloadActivity.supportsSegmentedDownload("uptodown.com"));
        assertFalse(DownloadActivity.supportsSegmentedDownload("dw.uptodown.com"));
        assertFalse(DownloadActivity.supportsSegmentedDownload("dw.uptodown.net"));
        assertFalse(DownloadActivity.supportsSegmentedDownload("www.apkmirror.com"));
        assertFalse(DownloadActivity.supportsSegmentedDownload(""));
        assertFalse(DownloadActivity.supportsSegmentedDownload(null));
    }

    @Test
    public void keepsParallelDownloadForRegularCdnHosts() {
        assertTrue(DownloadActivity.supportsSegmentedDownload("github.com"));
        assertTrue(DownloadActivity.supportsSegmentedDownload("objects.githubusercontent.com"));
        assertTrue(DownloadActivity.supportsSegmentedDownload("d.apkpure.com"));
    }
}
