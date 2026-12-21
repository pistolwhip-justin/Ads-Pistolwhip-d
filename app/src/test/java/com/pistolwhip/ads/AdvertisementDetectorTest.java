package com.pistolwhip.ads;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AdvertisementDetectorTest {
    @Test
    public void durationBelowSixtyOneSecondsIsAdvertisement() {
        assertTrue(AdvertisementDetector.isAdvertisement(60_999L, Collections.emptyList()));
    }

    @Test
    public void durationAtSixtyOneSecondsIsNotAdvertisementByDuration() {
        assertFalse(AdvertisementDetector.isAdvertisement(61_000L, Collections.emptyList()));
    }

    @Test
    public void unknownDurationDoesNotTriggerDurationRule() {
        assertFalse(AdvertisementDetector.isAdvertisement(-1L, Collections.emptyList()));
    }

    @Test
    public void anyMetadataValueMayIdentifyAdvertisement() {
        assertTrue(AdvertisementDetector.isAdvertisement(-1L,
                Arrays.asList("A track", "artist", "Advertisement")));
    }

    @Test
    public void markerComparisonIgnoresCaseAndSurroundingWhitespace() {
        assertTrue(AdvertisementDetector.isAdvertisement(-1L,
                Collections.singletonList("  advertisement  ")));
    }

    @Test
    public void compositeMetadataContainingAdvertisementMatches() {
        assertTrue(AdvertisementDetector.isAdvertisement(-1L,
                Arrays.asList("Jerry", "Jerry • Advertisement • 2 of 3")));
    }

    @Test
    public void advertisementSubstringMatchesRegardlessOfCase() {
        assertTrue(AdvertisementDetector.isAdvertisement(-1L,
                Collections.singletonList("Sponsored ADVERTISEMENT content")));
    }

    @Test
    public void unrelatedMetadataDoesNotMatch() {
        assertFalse(AdvertisementDetector.isAdvertisement(-1L,
                Arrays.asList("A track", "An artist", "A podcast")));
    }

    @Test
    public void nullMetadataDoesNotMatch() {
        assertFalse(AdvertisementDetector.isAdvertisement(-1L, null));
    }
}
