package com.pistolwhip.ads;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class TileActionTest {
    @Test
    public void requestsSpecialAccessWhenNotGranted() {
        assertEquals(TileAction.REQUEST_NOTIFICATION_ACCESS,
                TileAction.fromState(false, false));
    }

    @Test
    public void requestsAccessInsteadOfDisablingWhenAccessIsRevoked() {
        assertEquals(TileAction.REQUEST_NOTIFICATION_ACCESS,
                TileAction.fromState(false, true));
    }

    @Test
    public void enablesWhenAccessIsGrantedAndMonitoringIsOff() {
        assertEquals(TileAction.ENABLE_MONITORING,
                TileAction.fromState(true, false));
    }

    @Test
    public void disablesWhenAccessIsGrantedAndMonitoringIsOn() {
        assertEquals(TileAction.DISABLE_MONITORING,
                TileAction.fromState(true, true));
    }
}
