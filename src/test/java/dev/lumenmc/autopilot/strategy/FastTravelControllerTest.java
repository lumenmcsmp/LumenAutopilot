package dev.lumenmc.autopilot.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FastTravelControllerTest {
    @Test
    void belowTargetPitchesUp() {
        assertTrue(FastTravelController.pitchFor(280, 300, 30) < 0);
    }

    @Test
    void aboveTargetPitchesDown() {
        assertTrue(FastTravelController.pitchFor(320, 300, 30) > 0);
    }

    @Test
    void atTargetIsLevel() {
        assertEquals(0, FastTravelController.pitchFor(300, 300, 30), 1e-9);
    }

    @Test
    void pitchIsClamped() {
        assertEquals(-30, FastTravelController.pitchFor(0, 300, 30), 1e-9);
        assertEquals(30, FastTravelController.pitchFor(1000, 300, 30), 1e-9);
    }

    @Test
    void firesOnInterval() {
        FastTravelController c = new FastTravelController();
        c.reset();
        assertTrue(c.tickRocket(3));
        assertFalse(c.tickRocket(3));
        assertFalse(c.tickRocket(3));
        assertTrue(c.tickRocket(3));
    }
}
