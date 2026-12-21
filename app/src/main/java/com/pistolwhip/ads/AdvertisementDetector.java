package com.pistolwhip.ads;

import java.util.Locale;

public final class AdvertisementDetector {
    public static final long ADVERTISEMENT_DURATION_LIMIT_MS = 61_000L;
    public static final String ADVERTISEMENT_MARKER = "Advertisement";

    private AdvertisementDetector() {
    }

    public static boolean isAdvertisement(long durationMs, Iterable<?> metadataValues) {
        if (durationMs >= 0 && durationMs < ADVERTISEMENT_DURATION_LIMIT_MS) {
            return true;
        }
        if (metadataValues == null) {
            return false;
        }
        for (Object value : metadataValues) {
            if (value instanceof CharSequence) {
                String candidate = value.toString();
                if (candidate.toLowerCase(Locale.ROOT)
                        .contains(ADVERTISEMENT_MARKER.toLowerCase(Locale.ROOT))) {
                    return true;
                }
            }
        }
        return false;
    }
}
