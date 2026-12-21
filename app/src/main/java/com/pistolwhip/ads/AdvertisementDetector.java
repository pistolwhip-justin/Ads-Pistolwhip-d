package com.pistolwhip.ads;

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
                String candidate = value.toString().trim();
                if (ADVERTISEMENT_MARKER.equalsIgnoreCase(candidate)) {
                    return true;
                }
            }
        }
        return false;
    }
}
