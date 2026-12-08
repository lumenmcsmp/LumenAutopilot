package dev.lumenmc.autopilot.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LandingPolicyTest {
    @Test
    void configOffAndNothingElseMeansNoLanding() {
        assertFalse(LandingPolicy.shouldLand(false, false, false));
    }

    @Test
    void autoLandingConfigLands() {
        assertTrue(LandingPolicy.shouldLand(false, true, false));
    }

    @Test
    void flyToFromLumenWaypointsAlwaysLands() {
        assertTrue(LandingPolicy.shouldLand(false, false, true));
    }

    @Test
    void explicitLandAlwaysWorks() {
        assertTrue(LandingPolicy.shouldLand(true, false, false));
    }
}
