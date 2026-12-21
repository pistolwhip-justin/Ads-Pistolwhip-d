package com.pistolwhip.ads;

import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class AdMuteTileService extends TileService {
    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();

        if (!NotificationAccess.isGranted(this)) {
            // A revoked grant must never leave the UI or stored preference enabled.
            AdMutePreferences.setEnabled(this, false);
            notifyConfigurationChanged();
            updateTile();
            openNotificationAccessSettings();
            return;
        }

        boolean enabled = !AdMutePreferences.isEnabled(this);
        AdMutePreferences.setEnabled(this, enabled);
        notifyConfigurationChanged();
        updateTile();
    }

    private void notifyConfigurationChanged() {
        sendBroadcast(new Intent(AdMuteListenerService.ACTION_CONFIGURATION_CHANGED)
                .setPackage(getPackageName()));
    }

    private void openNotificationAccessSettings() {
        Intent settingsIntent = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
        settingsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                PendingIntent pendingIntent = PendingIntent.getActivity(
                        this,
                        0,
                        settingsIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );
                // Android 14+ rejects the Intent overload with UnsupportedOperationException.
                startActivityAndCollapse(pendingIntent);
            } else {
                startActivityAndCollapse(settingsIntent);
            }
        } catch (ActivityNotFoundException | SecurityException exception) {
            openGeneralSettings();
        }
    }

    private void openGeneralSettings() {
        Intent fallback = new Intent(Settings.ACTION_SETTINGS);
        fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    this,
                    1,
                    fallback,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            startActivityAndCollapse(pendingIntent);
        } else {
            startActivityAndCollapse(fallback);
        }
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }

        boolean accessGranted = NotificationAccess.isGranted(this);
        boolean enabled = TileState.isActive(
                AdMutePreferences.isEnabled(this),
                accessGranted
        );
        tile.setState(enabled ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(getString(R.string.tile_label));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle(accessGranted
                    ? (enabled ? "Enabled" : "Disabled")
                    : "Notification access required");
        }
        tile.updateTile();
    }
}
