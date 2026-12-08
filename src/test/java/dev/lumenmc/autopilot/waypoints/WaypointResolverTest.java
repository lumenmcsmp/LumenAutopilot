package dev.lumenmc.autopilot.waypoints;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WaypointResolverTest {
    /** Player is in the Overworld; "Fortress" only exists in the Nether. */
    private static final WaypointSource SOURCE = new WaypointSource() {
        private final List<Target> here = List.of(new Target("Home", 100, -200), new Target("Mi base", 5, 6));

        @Override
        public List<Target> list() {
            return here;
        }

        @Override
        public Optional<Target> find(String name) {
            return here.stream().filter(t -> t.name().equalsIgnoreCase(name)).findFirst();
        }

        @Override
        public String dimensionOfOther(String name) {
            return name.equalsIgnoreCase("Fortress") ? "minecraft:the_nether" : null;
        }
    };

    @Test
    void foundByNameIgnoringCase() {
        var r = WaypointResolver.resolve(SOURCE, "home");
        assertEquals(WaypointResolver.Status.FOUND, r.status());
        assertEquals(100, r.x());
        assertEquals(-200, r.z());
    }

    @Test
    void namesWithSpacesWork() {
        assertEquals(WaypointResolver.Status.FOUND, WaypointResolver.resolve(SOURCE, "Mi base").status());
    }

    @Test
    void otherDimensionIsReportedNotFlown() {
        var r = WaypointResolver.resolve(SOURCE, "Fortress");
        assertEquals(WaypointResolver.Status.OTHER_DIMENSION, r.status());
        assertEquals("the nether", WaypointResolver.prettyDimension(r.dimension()));
    }

    @Test
    void unknownName() {
        assertEquals(WaypointResolver.Status.NOT_FOUND, WaypointResolver.resolve(SOURCE, "nope").status());
    }

    @Test
    void withoutLumenWaypoints() {
        assertEquals(WaypointResolver.Status.NO_PROVIDER, WaypointResolver.resolve(null, "Home").status());
    }
}
