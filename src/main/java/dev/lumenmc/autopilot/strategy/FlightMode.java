package dev.lumenmc.autopilot.strategy;

/** How the autopilot spends fireworks. */
public enum FlightMode {
    /** Few rockets: climbs and dives to gain net altitude. */
    FIREWORK_SAVING,
    /** Fastest trip: holds a set altitude and fires rockets on an interval. */
    FAST_TRAVEL
}
