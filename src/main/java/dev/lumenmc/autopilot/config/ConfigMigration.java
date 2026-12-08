package dev.lumenmc.autopilot.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * One-time copy of the pre-rename config file. The old file is never deleted.
 */
public final class ConfigMigration {
    public static final String LEGACY_NAME = "fabric-elytra-autopilot.json";
    public static final String CURRENT_NAME = "lumenautopilot.json";

    private ConfigMigration() {
    }

    /**
     * Copies the legacy file to the new name if the new one does not exist yet.
     * Returns true if copied.
     */
    public static boolean migrate(Path configDir) {
        Path legacy = configDir.resolve(LEGACY_NAME);
        Path current = configDir.resolve(CURRENT_NAME);
        if (Files.exists(current) || !Files.isRegularFile(legacy)) {
            return false;
        }
        try {
            Files.copy(legacy, current);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
