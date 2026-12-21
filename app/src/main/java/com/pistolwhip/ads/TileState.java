package com.pistolwhip.ads;

/** Pure state rule shared by the Quick Settings tile and JVM regression tests. */
final class TileState {
    private TileState() {
    }

    static boolean isActive(boolean enabledPreference, boolean notificationAccessGranted) {
        return enabledPreference && notificationAccessGranted;
    }
}
