package dev.lumenmc.autopilot.config;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import dev.lumenmc.autopilot.strategy.FlightMode;
import dev.lumenmc.autopilot.utils.HudAnchor;
import net.fabricmc.loader.api.FabricLoader;

public class ModConfig {

    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeNulls().create();

    public static final Path CONFIG_FILE = resolveConfigFile();

    public static ModConfig INSTANCE = loadConfig(CONFIG_FILE.toFile());

    private static Path resolveConfigFile() {
        Path dir = FabricLoader.getInstance().getConfigDir();
        ConfigMigration.migrate(dir);
        return dir.resolve(ConfigMigration.CURRENT_NAME);
    }

    // Gui defaults
    public static final boolean showGuiDefault = true;
    public static final int guiScaleDefault = 100;
    public static final int minGuiScale = 0;
    public static final int maxGuiScale = 1000;
    public static final int guiXDefault = 5;
    public static final int minGuiX = -1000;
    public static final int maxGuiX = 1000;
    public static final int guiYDefault = 5;
    public static final int minGuiY = -1000;
    public static final int maxGuiY = 1000;

    // Info lines
    public static final boolean showEnabledDefault = true;
    public static final boolean showAltitudeDefault = true;
    public static final boolean showHeightDefault = true;
    public static final boolean showHeightReqDefault = true;
    public static final boolean showSpeedDefault = true;
    public static final boolean showAvgSpeedDefault = true;
    public static final boolean showHorizontalSpeedDefault = true;
    public static final boolean showFlyToDefault = true;
    public static final boolean showEtaDefault = true;
    public static final boolean showAutoLandDefault = true;
    public static final boolean showLandingStatusDefault = true;
    public static final boolean useCycleAvgSpeedDefault = true;
    public static final boolean smoothEtaDefault = true;

    // Flight profile defaults
    public static final int maxHeightDefault = 360;
    public static final int minHeightDefault = 180;
    public static final int maxMaxHeight = 10000;
    public static final int minMaxHeight = 0;
    public static final int maxMinHeight = 10000;
    public static final int minMinHeight = 0;
    public static final boolean autoLandingDefault = true;
    public static final String playSoundOnLandingDefault = "minecraft:block.note_block.pling";
    public static final double autoLandSpeedDefault = 3.0;
    public static final double turningSpeedDefault = 3.0;
    public static final double takeOffPullDefault = 10.0;
    public static final boolean riskyLandingDefault = false;
    public static final boolean poweredFlightDefault = false;
    public static final boolean elytraHotswapDefault = true;
    public static final boolean fireworkHotswapDefault = true;
    public static final int elytraReplaceDurabilityDefault = 20;
    public static final boolean emergencyLandDefault = true;
    public static final boolean elytraAutoSwapDefault = false;
    public static final boolean cameraDecoupledDefault = false;
    public static final boolean thirdPersonOnAutoflightDefault = false;
    public static final boolean rocketsWithGuiOpenDefault = true;

    // Strategy mode defaults
    public static final boolean strategyModeDefault = false;
    public static final int cruiseAltitudeMinDefault = 320;
    public static final int cruiseAltitudeMaxDefault = 480;
    public static final int maxCruiseAltitude = 10000;
    public static final int minCruiseAltitude = 0;

    // Flight mode / Fast Travel defaults
    public static final FlightMode flightModeDefault = FlightMode.FAST_TRAVEL;
    public static final int fastTravelAltitudeDefault = 300;
    public static final int fastTravelRocketIntervalDefault = 40;
    public static final int minFastTravelRocketInterval = 5;
    public static final int maxFastTravelRocketInterval = 400;
    public static final int fastTravelMinRocketsDefault = 8;
    public static final double fastTravelMaxPitchDefault = 30.0;

    // Advanced defaults
    public static final int groundCheckTicksDefault = 1;
    public static final double pullUpAngleDefault = -46.63;
    public static final double pullDownAngleDefault = 37.20;
    public static final double pullUpMinVelocityDefault = 1.91;
    public static final double pullDownMaxVelocityDefault = 2.33;
    public static final double pullUpSpeedDefault = 2.16;
    public static final double pullDownSpeedDefault = 0.21;

    // Gui values
    public boolean showGui = showGuiDefault;
    public int guiScale = guiScaleDefault;
    public int guiX = guiXDefault;
    public int guiY = guiYDefault;
    public HudAnchor guiAnchorX = HudAnchor.START;
    public HudAnchor guiAnchorY = HudAnchor.START;

    // Info lines
    public boolean showEnabled = showEnabledDefault;
    public boolean showAltitude = showAltitudeDefault;
    public boolean showHeight = showHeightDefault;
    public boolean showHeightReq = showHeightReqDefault;
    public boolean showSpeed = showSpeedDefault;
    public boolean showAvgSpeed = showAvgSpeedDefault;
    public boolean showHorizontalSpeed = showHorizontalSpeedDefault;
    public boolean showFlyTo = showFlyToDefault;
    public boolean showEta = showEtaDefault;
    public boolean showAutoLand = showAutoLandDefault;
    public boolean showLandingStatus = showLandingStatusDefault;
    public boolean useCycleAvgSpeed = useCycleAvgSpeedDefault;
    public boolean smoothEta = smoothEtaDefault;

    // Flight profile values
    public int maxHeight = maxHeightDefault;
    public int minHeight = minHeightDefault;
    public boolean autoLanding = autoLandingDefault;
    public String playSoundOnLanding = playSoundOnLandingDefault;
    public double autoLandSpeed = autoLandSpeedDefault;
    public double turningSpeed = turningSpeedDefault;
    public double takeOffPull = takeOffPullDefault;
    public boolean riskyLanding = riskyLandingDefault;
    public boolean poweredFlight = poweredFlightDefault;
    public boolean elytraHotswap = elytraHotswapDefault;
    public boolean fireworkHotswap = fireworkHotswapDefault;
    public boolean emergencyLand = emergencyLandDefault;
    public boolean elytraAutoSwap = elytraAutoSwapDefault;
    public boolean cameraDecoupled = cameraDecoupledDefault;
    public boolean thirdPersonOnAutoflight = thirdPersonOnAutoflightDefault;
    /**
     * Keep firing rockets while an inventory-style screen is open (movement-in-GUI
     * mods). Text screens always block.
     */
    public boolean rocketsWithGuiOpen = rocketsWithGuiOpenDefault;

    // Strategy mode values
    public boolean strategyMode = strategyModeDefault;
    public int cruiseAltitudeMin = cruiseAltitudeMinDefault;
    public int cruiseAltitudeMax = cruiseAltitudeMaxDefault;

    // Flight mode / Fast Travel values
    public FlightMode flightMode = flightModeDefault;
    public int fastTravelAltitude = fastTravelAltitudeDefault;
    public int fastTravelRocketInterval = fastTravelRocketIntervalDefault;
    public int fastTravelMinRockets = fastTravelMinRocketsDefault;
    public double fastTravelMaxPitch = fastTravelMaxPitchDefault;

    // Advanced values
    public int groundCheckTicks = groundCheckTicksDefault;
    public double pullUpAngle = pullUpAngleDefault;
    public double pullDownAngle = pullDownAngleDefault;
    public double pullUpMinVelocity = pullUpMinVelocityDefault;
    public double pullDownMaxVelocity = pullDownMaxVelocityDefault;
    public double pullUpSpeed = pullUpSpeedDefault;
    public double pullDownSpeed = pullDownSpeedDefault;
    public int elytraReplaceDurability = elytraReplaceDurabilityDefault;

    public void saveConfig(File file) {
        Logger logger = LoggerFactory.getLogger("LumenAutopilot");
        logger.info(GSON.toString());
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static ModConfig loadConfig(File file) {
        ModConfig config = null;

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                config = GSON.fromJson(reader, ModConfig.class);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        if (config == null) {
            config = new ModConfig();
        }

        // Gson leaves enums null for unrecognised values, e.g. a typo in a hand-edited
        // config
        if (config.guiAnchorX == null) {
            config.guiAnchorX = HudAnchor.START;
        }
        if (config.guiAnchorY == null) {
            config.guiAnchorY = HudAnchor.START;
        }

        if (config.flightMode == null) {
            config.flightMode = ModConfig.flightModeDefault;
        }

        config.saveConfig(file);
        return config;
    }
}
