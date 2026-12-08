package dev.lumenmc.autopilot.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HudIntervalTest {
    @Test
    void hugeGroundCheckTicksStillKeepsOneSample() {
        assertEquals(1200, Hud.sampleInterval(5000));
        assertEquals(1, Hud.sampleInterval(0));
    }
}
