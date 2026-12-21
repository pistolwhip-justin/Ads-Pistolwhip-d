package com.pistolwhip.ads;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class AdMuteListenerService extends NotificationListenerService {
    public static final String ACTION_CONFIGURATION_CHANGED =
            "com.pistolwhip.ads.ACTION_CONFIGURATION_CHANGED";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Map<MediaController, MediaController.Callback> callbacks =
            new IdentityHashMap<>();

    private MediaSessionManager sessionManager;
    private AudioManager audioManager;
    private BroadcastReceiver configurationReceiver;
    private boolean monitoring;

    private final MediaSessionManager.OnActiveSessionsChangedListener sessionsChangedListener =
            this::refreshControllers;

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        sessionManager = (MediaSessionManager) getSystemService(Context.MEDIA_SESSION_SERVICE);
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        registerConfigurationReceiver();
        if (AdMutePreferences.isEnabled(this)) {
            startMonitoring();
        }
    }

    @Override
    public void onListenerDisconnected() {
        stopMonitoring();
        super.onListenerDisconnected();
    }

    @Override
    public void onDestroy() {
        stopMonitoring();
        if (configurationReceiver != null) {
            try {
                unregisterReceiver(configurationReceiver);
            } catch (IllegalArgumentException ignored) {
                // Already unregistered.
            }
            configurationReceiver = null;
        }
        super.onDestroy();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification notification) {
        if (monitoring) {
            refreshCurrentSessions();
        }
    }

    private void registerConfigurationReceiver() {
        if (configurationReceiver != null) {
            return;
        }
        configurationReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (AdMutePreferences.isEnabled(AdMuteListenerService.this)) {
                    startMonitoring();
                } else {
                    stopMonitoring();
                }
            }
        };

        IntentFilter filter = new IntentFilter(ACTION_CONFIGURATION_CHANGED);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(configurationReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(configurationReceiver, filter);
        }
    }

    private void startMonitoring() {
        if (sessionManager == null || monitoring || !NotificationAccess.isGranted(this)) {
            return;
        }
        monitoring = true;
        try {
            sessionManager.addOnActiveSessionsChangedListener(
                    sessionsChangedListener,
                    new ComponentName(this, AdMuteListenerService.class),
                    mainHandler
            );
            refreshCurrentSessions();
        } catch (SecurityException exception) {
            monitoring = false;
        }
    }

    private void stopMonitoring() {
        if (monitoring && sessionManager != null) {
            try {
                sessionManager.removeOnActiveSessionsChangedListener(sessionsChangedListener);
            } catch (RuntimeException ignored) {
                // Listener may already have disconnected.
            }
        }
        monitoring = false;
        detachControllerCallbacks();
        restoreMediaVolume();
    }

    private void refreshCurrentSessions() {
        if (!monitoring || sessionManager == null) {
            return;
        }
        try {
            refreshControllers(sessionManager.getActiveSessions(
                    new ComponentName(this, AdMuteListenerService.class)
            ));
        } catch (SecurityException ignored) {
            stopMonitoring();
        }
    }

    private void refreshControllers(List<MediaController> controllers) {
        if (!monitoring) {
            return;
        }
        detachControllerCallbacks();
        if (controllers != null) {
            for (MediaController controller : controllers) {
                MediaController.Callback callback = new MediaController.Callback() {
                    @Override
                    public void onMetadataChanged(MediaMetadata metadata) {
                        evaluateSessions();
                    }

                    @Override
                    public void onPlaybackStateChanged(PlaybackState state) {
                        evaluateSessions();
                    }

                    @Override
                    public void onSessionDestroyed() {
                        evaluateSessions();
                    }
                };
                callbacks.put(controller, callback);
                controller.registerCallback(callback, mainHandler);
            }
        }
        evaluateSessions();
    }

    private void detachControllerCallbacks() {
        for (Map.Entry<MediaController, MediaController.Callback> entry : callbacks.entrySet()) {
            try {
                entry.getKey().unregisterCallback(entry.getValue());
            } catch (RuntimeException ignored) {
                // Session may disappear while detaching.
            }
        }
        callbacks.clear();
    }

    private void evaluateSessions() {
        if (!monitoring) {
            return;
        }
        boolean advertisementPlaying = false;
        for (MediaController controller : new ArrayList<>(callbacks.keySet())) {
            PlaybackState state = controller.getPlaybackState();
            if (state == null || state.getState() != PlaybackState.STATE_PLAYING) {
                continue;
            }
            MediaMetadata metadata = controller.getMetadata();
            if (metadata == null) {
                continue;
            }

            long duration = metadata.containsKey(MediaMetadata.METADATA_KEY_DURATION)
                    ? metadata.getLong(MediaMetadata.METADATA_KEY_DURATION) : -1L;
            List<Object> values = new ArrayList<>();
            Bundle bundle = metadata.getBundle();
            if (bundle != null) {
                for (String key : bundle.keySet()) {
                    values.add(bundle.get(key));
                }
            }
            if (AdvertisementDetector.isAdvertisement(duration, values)) {
                advertisementPlaying = true;
                break;
            }
        }

        if (advertisementPlaying) {
            muteMediaVolume();
        } else {
            restoreMediaVolume();
        }
    }

    private void muteMediaVolume() {
        if (audioManager == null) {
            return;
        }
        if (!AdMutePreferences.wasMutedByApp(this)) {
            AdMutePreferences.saveMuteState(
                    this,
                    audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            );
        }
        if (audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) != 0) {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
        }
    }

    private void restoreMediaVolume() {
        if (audioManager == null || !AdMutePreferences.wasMutedByApp(this)) {
            return;
        }
        int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int previousVolume = Math.max(0, Math.min(AdMutePreferences.previousVolume(this), maxVolume));
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, previousVolume, 0);
        AdMutePreferences.clearMuteState(this);
    }
}
