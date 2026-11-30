package be.alterra.morphehelper;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SwitchPolicyTest {

    @Test
    public void inactiveWorkerRestartsImmediately() {
        assertTrue(SwitchPolicy.canRestartImmediately(false, false, false));
        assertTrue(SwitchPolicy.canRestartImmediately(false, true, false));
        assertTrue(SwitchPolicy.canRestartImmediately(false, false, true));
    }

    @Test
    public void webViewOnlyFlowRestartsImmediately() {
        assertTrue(SwitchPolicy.canRestartImmediately(true, true, false));
    }

    @Test
    public void nativeTransferMustUnwindFirst() {
        assertFalse(SwitchPolicy.canRestartImmediately(true, false, true));
        assertFalse(SwitchPolicy.canRestartImmediately(true, true, true));
    }

    @Test
    public void activeWorkerWithoutTransferWaits() {
        assertFalse(SwitchPolicy.canRestartImmediately(true, false, false));
    }
}
