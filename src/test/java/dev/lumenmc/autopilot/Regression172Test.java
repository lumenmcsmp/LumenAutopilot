package dev.lumenmc.autopilot;

import com.google.gson.Gson;
import dev.lumenmc.autopilot.config.ConfigMigration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class Regression172Test {
    @Test
    void leavingTheWorldDropsThePendingDestination() {
        LumenAutopilot.isChained = true;
        LumenAutopilot.landAtDestination = true;
        LumenAutopilot.autoFlight = true;
        LumenAutopilot.forceLand = true;
        LumenAutopilot.clearFlightIntent();
        assertFalse(LumenAutopilot.isChained);
        assertFalse(LumenAutopilot.landAtDestination);
        assertFalse(LumenAutopilot.forceLand);
        assertFalse(LumenAutopilot.isBusy());
    }

    @Test
    void mistypedLandingSoundIsSkipped() {
        assertNull(LumenAutopilot.landingSound("Block Pling"));
        assertNull(LumenAutopilot.landingSound(null));
        assertNotNull(LumenAutopilot.landingSound("minecraft:block.note_block.pling"));
    }

    @Test
    void brokenConfigIsKept(@TempDir Path dir) throws Exception {
        Path file = Files.writeString(dir.resolve("lumenautopilot.json"), "{broken");
        assertNull(ConfigMigration.readOrKeepBroken(file, new Gson(), Object.class));
        assertEquals("{broken", Files.readString(file));
        assertEquals("{broken", Files.readString(dir.resolve("lumenautopilot.json.broken")));
    }
}
