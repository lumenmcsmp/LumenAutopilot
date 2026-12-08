package dev.lumenmc.autopilot.utils;

import net.minecraft.client.CameraType;

/**
 * Switches to third person when auto flight starts and gives the camera back
 * when it ends. Pure edge logic (no Minecraft state), driven once per client
 * tick.
 */
public final class CameraSwitcher {
    private boolean wasFlying;
    /** Camera we replaced, or null when we did not change anything. */
    private CameraType restoreTo;
    /** Camera we set, so we can tell if the player changed it during the flight. */
    private CameraType applied;

    /** @return the camera type to set now, or null to leave it alone. */
    public CameraType tick(boolean autoFlight, boolean enabled, CameraType current) {
        CameraType result = null;
        if (autoFlight && !wasFlying) {
            if (enabled && current == CameraType.FIRST_PERSON) {
                restoreTo = current;
                applied = CameraType.THIRD_PERSON_BACK;
                result = applied;
            }
        } else if (!autoFlight && wasFlying) {
            // Only restore if the player did not pick another view in the meantime.
            if (restoreTo != null && current == applied)
                result = restoreTo;
            restoreTo = null;
            applied = null;
        }
        wasFlying = autoFlight;
        return result;
    }

    public void reset() {
        wasFlying = false;
        restoreTo = null;
        applied = null;
    }
}
