package com.pistolwhip.ads;

import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TileStateTest {
    @Test
    public void activeWhenEnabledAndNotificationAccessGranted() {
        assertTrue(TileState.isActive(true, true));
    }

    @Test
    public void inactiveWhenUserHasNotEnabledMonitoring() {
        assertFalse(TileState.isActive(false, true));
    }

    @Test
    public void inactiveWhenNotificationAccessIsMissing() {
        assertFalse(TileState.isActive(true, false));
    }

    @Test
    public void inactiveWhenDisabledAndAccessIsMissing() {
        assertFalse(TileState.isActive(false, false));
    }
}
