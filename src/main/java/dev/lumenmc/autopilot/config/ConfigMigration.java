package dev.lumenmc.autopilot.config;

import com.google.gson.Gson;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * One-time copy of the pre-rename config file. The old file is never deleted.
 */
public final class ConfigMigration {
    public static final String LEGACY_NAME = "fabric-elytra-autopilot.json";
    public static final String CURRENT_NAME = "lumenautopilot.json";

    private ConfigMigration() {
    }

    /**
     * The parsed file, or null when it cannot be read; the file is then left as it
     * is, with a copy in {@code <name>.broken}.
     */
    public static <T> T readOrKeepBroken(Path file, Gson gson, Class<T> type) {
        try {
            T value = gson.fromJson(Files.readString(file), type);
            if (value != null) {
                return value;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[LumenAutopilot] Could not read " + file.getFileName() + ": " + e);
        }
        try {
            Files.copy(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("[LumenAutopilot] Could not keep a copy: " + e);
        }
        return null;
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
