package dev.lumenmc.autopilot.waypoints.integration;

import dev.lumenmc.waypoints.api.LumenWaypointsApi;
import dev.lumenmc.autopilot.waypoints.WaypointSource;

import java.util.List;
import java.util.Optional;

/**
 * The only class that references the LumenWaypoints API. Never load it unless
 * LumenWaypoints is installed.
 */
public final class LumenWaypointsBridge implements WaypointSource {
    @Override
    public List<Target> list() {
        return LumenWaypointsApi.flyable().stream().map(p -> new Target(p.name(), p.x(), p.z())).toList();
    }

    @Override
    public Optional<Target> find(String name) {
        return LumenWaypointsApi.find(name).map(p -> new Target(p.name(), p.x(), p.z()));
    }

    @Override
    public String dimensionOfOther(String name) {
        return LumenWaypointsApi.dimensionOfOther(name);
    }
}
