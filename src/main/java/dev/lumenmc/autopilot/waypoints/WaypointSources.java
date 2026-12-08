package dev.lumenmc.autopilot.waypoints;

import dev.lumenmc.autopilot.waypoints.integration.LumenWaypointsBridge;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Finds the waypoint provider. LumenWaypoints is optional, so its classes are
 * only touched when it is loaded.
 */
public final class WaypointSources {
    private static final boolean LUMEN_WAYPOINTS = FabricLoader.getInstance().isModLoaded("lumenwaypoints");
    private static WaypointSource cached;

    private WaypointSources() {
    }

    /** The provider, or null if LumenWaypoints is not installed. */
    public static WaypointSource current() {
        if (!LUMEN_WAYPOINTS) {
            return null;
        }
        if (cached == null) {
            cached = new LumenWaypointsBridge(); // only here is the LumenWaypoints API class loaded
        }
        return cached;
    }
}
