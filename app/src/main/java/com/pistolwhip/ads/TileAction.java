package com.pistolwhip.ads;

/** The user action selected from the current permission and monitoring state. */
enum TileAction {
    REQUEST_NOTIFICATION_ACCESS,
    ENABLE_MONITORING,
    DISABLE_MONITORING;

    static TileAction fromState(boolean notificationAccessGranted, boolean monitoringEnabled) {
        if (!notificationAccessGranted) {
            return REQUEST_NOTIFICATION_ACCESS;
        }
        return monitoringEnabled ? DISABLE_MONITORING : ENABLE_MONITORING;
    }
}
