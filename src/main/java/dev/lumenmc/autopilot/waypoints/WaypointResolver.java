package dev.lumenmc.autopilot.waypoints;

import java.util.Optional;

/**
 * Turns a typed waypoint name into coordinates, or into the reason it can not
 * be used.
 */
public final class WaypointResolver {
    public enum Status {
        FOUND, OTHER_DIMENSION, NOT_FOUND, NO_PROVIDER
    }

    /** {@code dimension} is only set for OTHER_DIMENSION. */
    public record Result(Status status, int x, int z, String dimension) {
        static Result found(int x, int z) {
            return new Result(Status.FOUND, x, z, null);
        }
    }

    private WaypointResolver() {
    }

    /**
     * @param source
     *            null when LumenWaypoints is not installed
     */
    public static Result resolve(WaypointSource source, String name) {
        if (source == null) {
            return new Result(Status.NO_PROVIDER, 0, 0, null);
        }
        Optional<WaypointSource.Target> target = source.find(name);
        if (target.isPresent()) {
            return Result.found(target.get().x(), target.get().z());
        }
        String other = source.dimensionOfOther(name);
        if (other != null) {
            return new Result(Status.OTHER_DIMENSION, 0, 0, other);
        }
        return new Result(Status.NOT_FOUND, 0, 0, null);
    }

    /** "minecraft:the_nether" -> "the nether". */
    public static String prettyDimension(String id) {
        String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        return path.replace('_', ' ');
    }
}
