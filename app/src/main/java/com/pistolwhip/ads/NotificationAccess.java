package com.pistolwhip.ads;

import android.content.ComponentName;
import android.content.Context;
import android.provider.Settings;
import android.text.TextUtils;

final class NotificationAccess {
    private NotificationAccess() {
    }

    static boolean isGranted(Context context) {
        String enabledListeners = Settings.Secure.getString(
                context.getContentResolver(),
                "enabled_notification_listeners"
        );
        if (TextUtils.isEmpty(enabledListeners)) {
            return false;
        }
        ComponentName listener = new ComponentName(context, AdMuteListenerService.class);
        for (String entry : enabledListeners.split(":")) {
            ComponentName enabled = ComponentName.unflattenFromString(entry);
            if (listener.equals(enabled)) {
                return true;
            }
        }
        return false;
    }
}
