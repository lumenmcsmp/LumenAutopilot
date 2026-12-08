package dev.lumenmc.autopilot.config;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import dev.lumenmc.ui.config.ConfigBuilder;
import dev.lumenmc.autopilot.strategy.FlightMode;
import dev.lumenmc.autopilot.utils.HudAnchor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The settings screen, built with LumenUI's {@link ConfigBuilder}. Every change
 * is applied right away and saved on leaving.
 */
public final class OptionsScreen {
    private static final String K = "config.lumenautopilot.";

    /**
     * The settings screen most recently opened, so the InvMove module can tell it
     * apart from other LumenUI screens.
     */
    private static Screen current;

    public static boolean isCurrent(Screen screen) {
        return screen != null && screen == current;
    }

    private OptionsScreen() {
    }

    public static Screen create(Screen parent) {
        ModConfig c = ModConfig.INSTANCE;
        ConfigBuilder b = ConfigBuilder.create(Component.translatable(K + "title"))
                .onSave(() -> ModConfig.INSTANCE.saveConfig(ModConfig.CONFIG_FILE.toFile()));

        b.section(text(K + "gui"));
        toggle(b, "gui.showgui", () -> c.showGui, v -> c.showGui = v, ModConfig.showGuiDefault);
        integer(b, "gui.guiScale", () -> c.guiScale, v -> c.guiScale = v, ModConfig.guiScaleDefault,
                ModConfig.minGuiScale, ModConfig.maxGuiScale);
        b.action(Component.translatable(K + "gui.editPosition.button"), () -> openHudEditor(parent))
                .tooltip(Component.translatable(K + "gui.editPosition.desc"));
        b.choice(Component.translatable(K + "gui.anchorX"), List.of(HudAnchor.values()), () -> c.guiAnchorX,
                v -> c.guiAnchorX = v, HudAnchor.START, v -> HudEditScreen.anchorName(v, false))
                .tooltip(Component.translatable(K + "gui.anchorX.desc"));
        integer(b, "gui.guiX", () -> c.guiX, v -> c.guiX = v, ModConfig.guiXDefault, ModConfig.minGuiX,
                ModConfig.maxGuiX);
        b.choice(Component.translatable(K + "gui.anchorY"), List.of(HudAnchor.values()), () -> c.guiAnchorY,
                v -> c.guiAnchorY = v, HudAnchor.START, v -> HudEditScreen.anchorName(v, true))
                .tooltip(Component.translatable(K + "gui.anchorY.desc"));
        integer(b, "gui.guiY", () -> c.guiY, v -> c.guiY = v, ModConfig.guiYDefault, ModConfig.minGuiY,
                ModConfig.maxGuiY);
        toggle(b, "gui.enabled", () -> c.showEnabled, v -> c.showEnabled = v, ModConfig.showEnabledDefault);
        toggle(b, "gui.altitude", () -> c.showAltitude, v -> c.showAltitude = v, ModConfig.showAltitudeDefault);
        toggle(b, "gui.height", () -> c.showHeight, v -> c.showHeight = v, ModConfig.showHeightDefault);
        toggle(b, "gui.heightreq", () -> c.showHeightReq, v -> c.showHeightReq = v, ModConfig.showHeightReqDefault);
        toggle(b, "gui.speed", () -> c.showSpeed, v -> c.showSpeed = v, ModConfig.showSpeedDefault);
        toggle(b, "gui.avgspeed", () -> c.showAvgSpeed, v -> c.showAvgSpeed = v, ModConfig.showAvgSpeedDefault);
        toggle(b, "gui.horizontalspeed", () -> c.showHorizontalSpeed, v -> c.showHorizontalSpeed = v,
                ModConfig.showHorizontalSpeedDefault);
        toggle(b, "gui.flyto", () -> c.showFlyTo, v -> c.showFlyTo = v, ModConfig.showFlyToDefault);
        toggle(b, "gui.eta", () -> c.showEta, v -> c.showEta = v, ModConfig.showEtaDefault);
        toggle(b, "gui.useCycleAvgSpeed", () -> c.useCycleAvgSpeed, v -> c.useCycleAvgSpeed = v,
                ModConfig.useCycleAvgSpeedDefault);
        toggle(b, "gui.smoothEta", () -> c.smoothEta, v -> c.smoothEta = v, ModConfig.smoothEtaDefault);
        toggle(b, "gui.autoland", () -> c.showAutoLand, v -> c.showAutoLand = v, ModConfig.showAutoLandDefault);
        toggle(b, "gui.landingstatus", () -> c.showLandingStatus, v -> c.showLandingStatus = v,
                ModConfig.showLandingStatusDefault);

        b.section(text(K + "flightprofile"));
        integer(b, "flightprofile.maxHeight", () -> c.maxHeight, v -> c.maxHeight = v, ModConfig.maxHeightDefault,
                ModConfig.minMaxHeight, ModConfig.maxMaxHeight);
        integer(b, "flightprofile.minHeight", () -> c.minHeight, v -> c.minHeight = v, ModConfig.minHeightDefault,
                ModConfig.minMinHeight, ModConfig.maxMinHeight);
        toggle(b, "flightprofile.autoLanding", () -> c.autoLanding, v -> c.autoLanding = v,
                ModConfig.autoLandingDefault);
        b.text(Component.translatable(K + "flightprofile.playSoundOnLanding"), () -> c.playSoundOnLanding,
                v -> c.playSoundOnLanding = v, ModConfig.playSoundOnLandingDefault, 128)
                .tooltip(Component.translatable(K + "flightprofile.playSoundOnLanding.desc"));
        decimal(b, "flightprofile.autoLandSpeed", () -> c.autoLandSpeed, v -> c.autoLandSpeed = v,
                ModConfig.autoLandSpeedDefault);
        decimal(b, "flightprofile.turningSpeed", () -> c.turningSpeed, v -> c.turningSpeed = v,
                ModConfig.turningSpeedDefault);
        decimal(b, "flightprofile.takeOffPull", () -> c.takeOffPull, v -> c.takeOffPull = v,
                ModConfig.takeOffPullDefault);
        toggle(b, "flightprofile.riskyLanding", () -> c.riskyLanding, v -> c.riskyLanding = v,
                ModConfig.riskyLandingDefault);
        toggle(b, "flightprofile.poweredFlight", () -> c.poweredFlight, v -> c.poweredFlight = v,
                ModConfig.poweredFlightDefault);
        toggle(b, "flightprofile.elytraHotswap", () -> c.elytraHotswap, v -> c.elytraHotswap = v,
                ModConfig.elytraHotswapDefault);
        toggle(b, "flightprofile.fireworkHotswap", () -> c.fireworkHotswap, v -> c.fireworkHotswap = v,
                ModConfig.fireworkHotswapDefault);
        toggle(b, "flightprofile.emergencyLand", () -> c.emergencyLand, v -> c.emergencyLand = v,
                ModConfig.emergencyLandDefault);
        integer(b, "flightprofile.elytraReplaceDurability", () -> c.elytraReplaceDurability,
                v -> c.elytraReplaceDurability = v, ModConfig.elytraReplaceDurabilityDefault, 3, 430);
        toggle(b, "flightprofile.elytraAutoSwap", () -> c.elytraAutoSwap, v -> c.elytraAutoSwap = v,
                ModConfig.elytraAutoSwapDefault);
        toggle(b, "flightprofile.cameraDecoupled", () -> c.cameraDecoupled, v -> c.cameraDecoupled = v,
                ModConfig.cameraDecoupledDefault);
        toggle(b, "flightprofile.thirdPersonOnAutoflight", () -> c.thirdPersonOnAutoflight,
                v -> c.thirdPersonOnAutoflight = v, ModConfig.thirdPersonOnAutoflightDefault);
        toggle(b, "flightprofile.rocketsWithGuiOpen", () -> c.rocketsWithGuiOpen, v -> c.rocketsWithGuiOpen = v,
                ModConfig.rocketsWithGuiOpenDefault);

        b.section(text(K + "mode"));
        b.choice(Component.translatable(K + "mode.flightMode"), List.of(FlightMode.values()), () -> c.flightMode,
                v -> c.flightMode = v, ModConfig.flightModeDefault,
                v -> Component
                        .translatable("text.lumenautopilot.mode." + (v == FlightMode.FAST_TRAVEL ? "fast" : "saving")))
                .tooltip(Component.translatable(K + "mode.flightMode.desc"));
        integer(b, "mode.fastTravelAltitude", () -> c.fastTravelAltitude, v -> c.fastTravelAltitude = v,
                ModConfig.fastTravelAltitudeDefault, ModConfig.minCruiseAltitude, ModConfig.maxCruiseAltitude);
        integer(b, "mode.fastTravelRocketInterval", () -> c.fastTravelRocketInterval,
                v -> c.fastTravelRocketInterval = v, ModConfig.fastTravelRocketIntervalDefault,
                ModConfig.minFastTravelRocketInterval, ModConfig.maxFastTravelRocketInterval);
        integer(b, "mode.fastTravelMinRockets", () -> c.fastTravelMinRockets, v -> c.fastTravelMinRockets = v,
                ModConfig.fastTravelMinRocketsDefault, 0, 2304);
        decimal(b, "mode.fastTravelMaxPitch", () -> c.fastTravelMaxPitch, v -> c.fastTravelMaxPitch = v,
                ModConfig.fastTravelMaxPitchDefault);

        b.section(text(K + "strategy"));
        toggle(b, "strategy.strategyMode", () -> c.strategyMode, v -> c.strategyMode = v,
                ModConfig.strategyModeDefault);
        integer(b, "strategy.cruiseAltitudeMin", () -> c.cruiseAltitudeMin, v -> c.cruiseAltitudeMin = v,
                ModConfig.cruiseAltitudeMinDefault, ModConfig.minCruiseAltitude, ModConfig.maxCruiseAltitude);
        integer(b, "strategy.cruiseAltitudeMax", () -> c.cruiseAltitudeMax, v -> c.cruiseAltitudeMax = v,
                ModConfig.cruiseAltitudeMaxDefault, ModConfig.minCruiseAltitude, ModConfig.maxCruiseAltitude);

        b.section(text(K + "advanced"));
        integer(b, "advanced.groundCheckTicks", () -> c.groundCheckTicks, v -> c.groundCheckTicks = v,
                ModConfig.groundCheckTicksDefault, 0, Integer.MAX_VALUE);
        decimal(b, "advanced.pullUpAngle", () -> c.pullUpAngle, v -> c.pullUpAngle = v, ModConfig.pullUpAngleDefault);
        decimal(b, "advanced.pullDownAngle", () -> c.pullDownAngle, v -> c.pullDownAngle = v,
                ModConfig.pullDownAngleDefault);
        decimal(b, "advanced.pullUpMinVelocity", () -> c.pullUpMinVelocity, v -> c.pullUpMinVelocity = v,
                ModConfig.pullUpMinVelocityDefault);
        decimal(b, "advanced.pullDownMaxVelocity", () -> c.pullDownMaxVelocity, v -> c.pullDownMaxVelocity = v,
                ModConfig.pullDownMaxVelocityDefault);
        decimal(b, "advanced.pullUpSpeed", () -> c.pullUpSpeed, v -> c.pullUpSpeed = v, ModConfig.pullUpSpeedDefault);
        decimal(b, "advanced.pullDownSpeed", () -> c.pullDownSpeed, v -> c.pullDownSpeed = v,
                ModConfig.pullDownSpeedDefault);

        Screen screen = b.build(parent);
        current = screen;
        return screen;
    }

    /**
     * Opens the HUD editor on top of the settings screen; the position is written
     * straight to the config.
     */
    private static void openHudEditor(Screen settings) {
        ModConfig c = ModConfig.INSTANCE;
        Minecraft.getInstance().gui.setScreen(new HudEditScreen(settings, c.guiAnchorX, c.guiAnchorY, c.guiX, c.guiY,
                c.guiScale, (anchorX, anchorY, x, y) -> {
                    c.guiAnchorX = anchorX;
                    c.guiAnchorY = anchorY;
                    c.guiX = x;
                    c.guiY = y;
                    c.saveConfig(ModConfig.CONFIG_FILE.toFile());
                }));
    }

    private static String text(String key) {
        return Component.translatable(key).getString();
    }

    private static void toggle(ConfigBuilder b, String key, BooleanSupplier get, Consumer<Boolean> set, boolean def) {
        b.toggle(Component.translatable(K + key), get, set, def).tooltip(Component.translatable(K + key + ".desc"));
    }

    private static void integer(ConfigBuilder b, String key, IntSupplier get, IntConsumer set, int def, int min,
            int max) {
        b.integer(Component.translatable(K + key), get, set, def, min, max)
                .tooltip(Component.translatable(K + key + ".desc"));
    }

    private static void decimal(ConfigBuilder b, String key, DoubleSupplier get, DoubleConsumer set, double def) {
        b.decimal(Component.translatable(K + key), get, set, def, -1000, 1000)
                .tooltip(Component.translatable(K + key + ".desc"));
    }
}
