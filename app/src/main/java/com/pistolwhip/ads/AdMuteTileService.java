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

        TileAction action = TileAction.fromState(
                NotificationAccess.isGranted(this),
                AdMutePreferences.isEnabled(this)
        );

        if (action == TileAction.REQUEST_NOTIFICATION_ACCESS) {
            // Do not persist an enabled state until Android grants special access.
            AdMutePreferences.setEnabled(this, false);
            notifyConfigurationChanged();
            updateTile();
            openNotificationAccessSettings();
            return;
        }

        AdMutePreferences.setEnabled(this, action == TileAction.ENABLE_MONITORING);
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
        } catch (ActivityNotFoundException | SecurityException | IllegalStateException exception) {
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

        int subtitleId = accessGranted
                ? (enabled ? R.string.tile_state_enabled : R.string.tile_state_disabled)
                : R.string.tile_state_access_required;
        int descriptionId = accessGranted
                ? (enabled ? R.string.tile_description_enabled : R.string.tile_description_disabled)
                : R.string.tile_description_access_required;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle(getString(subtitleId));
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            tile.setStateDescription(getString(subtitleId));
        }
        tile.setContentDescription(getString(descriptionId));
        tile.updateTile();
    }
}
