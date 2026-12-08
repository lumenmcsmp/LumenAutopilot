package dev.lumenmc.autopilot.waypoints;

import java.util.List;
import java.util.Optional;

/**
 * Where named flight targets come from. Deliberately free of Minecraft and
 * LumenWaypoints classes.
 */
public interface WaypointSource {
    record Target(String name, int x, int z) {
    }

    /** Targets usable from the player's current dimension. */
    List<Target> list();

    /** A target of this dimension by name (case-insensitive). */
    Optional<Target> find(String name);

    /**
     * If a same-named waypoint exists only in another dimension, that dimension's
     * id, otherwise null.
     */
    String dimensionOfOther(String name);
}
