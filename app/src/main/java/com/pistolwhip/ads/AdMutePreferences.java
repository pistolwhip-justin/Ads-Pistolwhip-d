package com.pistolwhip.ads;

import android.content.Context;
import android.content.SharedPreferences;

final class AdMutePreferences {
    private static final String PREFS = "ad_mute_state";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_MUTED = "muted_by_app";
    private static final String KEY_PREVIOUS_VOLUME = "previous_media_volume";

    private AdMutePreferences() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean isEnabled(Context context) {
        return prefs(context).getBoolean(KEY_ENABLED, false);
    }

    static void setEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    static boolean wasMutedByApp(Context context) {
        return prefs(context).getBoolean(KEY_MUTED, false);
    }

    static int previousVolume(Context context) {
        return prefs(context).getInt(KEY_PREVIOUS_VOLUME, 0);
    }

    static void saveMuteState(Context context, int previousVolume) {
        prefs(context).edit().putBoolean(KEY_MUTED, true)
                .putInt(KEY_PREVIOUS_VOLUME, previousVolume).apply();
    }

    static void clearMuteState(Context context) {
        prefs(context).edit().putBoolean(KEY_MUTED, false).remove(KEY_PREVIOUS_VOLUME).apply();
    }
}
