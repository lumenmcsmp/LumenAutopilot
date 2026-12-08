package dev.lumenmc.autopilot.utils;

/**
 * Pure decision logic for "do we land at the destination?", kept separate so it
 * can be unit tested.
 */
public final class LandingPolicy {
    private LandingPolicy() {
    }

    /**
     * @param forceLand
     *            landing was requested explicitly (key or command)
     * @param autoLandingConfig
     *            the Auto Landing option in the config
     * @param landAtDestination
     *            the flight was started from LumenWaypoints, which always lands
     */
    public static boolean shouldLand(boolean forceLand, boolean autoLandingConfig, boolean landAtDestination) {
        return forceLand || autoLandingConfig || landAtDestination;
    }
}
