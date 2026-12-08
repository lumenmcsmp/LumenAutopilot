package dev.lumenmc.autopilot.strategy;

/**
 * Pure logic of the Fast Travel mode: proportional pitch toward a target
 * altitude and a rocket interval counter.
 */
public final class FastTravelController {
    /** Degrees of pitch per block of altitude error. */
    static final double GAIN = 0.15;

    private int ticksSinceRocket;

    /**
     * Minecraft pitch (negative = up) that steers toward {@code targetAltitude}.
     */
    public static double pitchFor(double altitude, double targetAltitude, double maxPitch) {
        double limit = Math.abs(maxPitch);
        double up = (targetAltitude - altitude) * GAIN;
        return -Math.max(-limit, Math.min(limit, up));
    }

    /** Call once per tick; true when a rocket should be fired now. */
    public boolean tickRocket(int intervalTicks) {
        if (++ticksSinceRocket >= Math.max(1, intervalTicks)) {
            ticksSinceRocket = 0;
            return true;
        }
        return false;
    }

    public void reset() {
        ticksSinceRocket = Integer.MAX_VALUE / 2; // fire as soon as the mode starts
    }
}
