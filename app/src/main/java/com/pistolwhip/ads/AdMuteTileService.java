package com.pistolwhip.ads;

import android.content.Intent;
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
            Intent settingsIntent = new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
            settingsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivityAndCollapse(settingsIntent);
            return;
        }

        boolean enabled = !AdMutePreferences.isEnabled(this);
        AdMutePreferences.setEnabled(this, enabled);
        sendBroadcast(new Intent(AdMuteListenerService.ACTION_CONFIGURATION_CHANGED)
                .setPackage(getPackageName()));
        updateTile();
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        boolean enabled = AdMutePreferences.isEnabled(this);
        tile.setState(enabled ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(getString(R.string.tile_label));
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            tile.setSubtitle(enabled ? "Enabled" : "Disabled");
        }
        tile.updateTile();
    }
}
