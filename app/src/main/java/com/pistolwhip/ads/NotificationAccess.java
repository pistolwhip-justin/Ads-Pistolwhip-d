package com.pistolwhip.ads;

import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;

final class NotificationAccess {
    private NotificationAccess() {
    }

    static boolean isGranted(Context context) {
        ComponentName listener = new ComponentName(context, AdMuteListenerService.class);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            NotificationManager manager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            return manager != null && manager.isNotificationListenerAccessGranted(listener);
        }

        // API 26 compatibility; NotificationManager's direct check was added in API 27.
        String enabledListeners = Settings.Secure.getString(
                context.getContentResolver(),
                "enabled_notification_listeners"
        );
        if (TextUtils.isEmpty(enabledListeners)) {
            return false;
        }
        for (String entry : enabledListeners.split(":")) {
            ComponentName enabled = ComponentName.unflattenFromString(entry);
            if (listener.equals(enabled)) {
                return true;
            }
        }
        return false;
    }
}
