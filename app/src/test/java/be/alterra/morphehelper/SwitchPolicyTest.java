package be.alterra.morphehelper;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SwitchPolicyTest {

    @Test
    public void stoppedWorkerRestartsImmediately() {
        assertTrue(SwitchPolicy.canRestartImmediately(false));
    }

    @Test
    public void runningWorkerMustUnwindFirst() {
        assertFalse(SwitchPolicy.canRestartImmediately(true));
    }
}
