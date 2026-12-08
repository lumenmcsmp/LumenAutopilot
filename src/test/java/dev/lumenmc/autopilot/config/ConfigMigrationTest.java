package dev.lumenmc.autopilot.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigMigrationTest {
    @Test
    void copiesLegacyOnceAndKeepsOld(@TempDir Path dir) throws Exception {
        Path legacy = dir.resolve(ConfigMigration.LEGACY_NAME);
        Files.writeString(legacy, "{\"a\":1}");
        assertTrue(ConfigMigration.migrate(dir));
        assertEquals("{\"a\":1}", Files.readString(dir.resolve(ConfigMigration.CURRENT_NAME)));
        assertTrue(Files.exists(legacy));
    }

    @Test
    void doesNotOverwriteExistingNewConfig(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve(ConfigMigration.LEGACY_NAME), "old");
        Files.writeString(dir.resolve(ConfigMigration.CURRENT_NAME), "new");
        assertFalse(ConfigMigration.migrate(dir));
        assertEquals("new", Files.readString(dir.resolve(ConfigMigration.CURRENT_NAME)));
    }

    @Test
    void nothingToDoWithoutLegacy(@TempDir Path dir) {
        assertFalse(ConfigMigration.migrate(dir));
        assertFalse(Files.exists(dir.resolve(ConfigMigration.CURRENT_NAME)));
    }
}
