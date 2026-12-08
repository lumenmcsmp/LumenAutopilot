package dev.lumenmc.autopilot.utils;

import net.minecraft.client.CameraType;
import org.junit.jupiter.api.Test;

import static net.minecraft.client.CameraType.*;
import static org.junit.jupiter.api.Assertions.*;

class CameraSwitcherTest {
    @Test void switchesAndRestores() {
        var s = new CameraSwitcher();
        assertNull(s.tick(false, true, FIRST_PERSON));
        assertEquals(THIRD_PERSON_BACK, s.tick(true, true, FIRST_PERSON));
        assertNull(s.tick(true, true, THIRD_PERSON_BACK));
        assertEquals(FIRST_PERSON, s.tick(false, true, THIRD_PERSON_BACK));
        assertNull(s.tick(false, true, FIRST_PERSON));
    }

    @Test void optionOffDoesNothing() {
        var s = new CameraSwitcher();
        assertNull(s.tick(true, false, FIRST_PERSON));
        assertNull(s.tick(false, false, FIRST_PERSON));
    }

    @Test void alreadyThirdPersonIsLeftAlone() {
        var s = new CameraSwitcher();
        assertNull(s.tick(true, true, THIRD_PERSON_FRONT));
        assertNull(s.tick(false, true, THIRD_PERSON_FRONT));
    }

    @Test void playerChoiceDuringFlightWins() {
        var s = new CameraSwitcher();
        s.tick(true, true, FIRST_PERSON);
        assertNull(s.tick(false, true, THIRD_PERSON_FRONT));
    }

    @Test void resetForgetsState() {
        var s = new CameraSwitcher();
        s.tick(true, true, FIRST_PERSON);
        s.reset();
        assertNull(s.tick(false, true, THIRD_PERSON_BACK));
    }
}
