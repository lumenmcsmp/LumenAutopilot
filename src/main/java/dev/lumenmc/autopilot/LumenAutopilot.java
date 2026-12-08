package dev.lumenmc.autopilot;

import dev.lumenmc.autopilot.commands.ClientCommands;
import dev.lumenmc.autopilot.utils.LandingPolicy;
import dev.lumenmc.autopilot.config.ModConfig;
import dev.lumenmc.autopilot.config.OptionsScreen;
import dev.lumenmc.autopilot.input.FlightInputController;
import dev.lumenmc.autopilot.strategy.FastTravelController;
import dev.lumenmc.autopilot.strategy.FlightMode;
import dev.lumenmc.autopilot.strategy.FlightPhase;
import dev.lumenmc.autopilot.strategy.FlightStrategy;
import dev.lumenmc.autopilot.utils.ElytraManager;
import dev.lumenmc.autopilot.utils.FireworkHelper;
import dev.lumenmc.autopilot.utils.FreeCameraState;
import dev.lumenmc.autopilot.utils.Hud;
import dev.lumenmc.autopilot.utils.HudRenderer;
import dev.lumenmc.autopilot.utils.KeyBindings;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static dev.lumenmc.autopilot.utils.ElytraManager.*;

public class LumenAutopilot implements ClientModInitializer {
    public static final String MODID = "lumenautopilot";
    public static final Logger LOGGER = LoggerFactory.getLogger("LumenAutopilot");
    public static Minecraft minecraftClient;
    public static boolean calculateHud;
    public static boolean autoFlight;
    private static final dev.lumenmc.autopilot.utils.CameraSwitcher cameraSwitcher = new dev.lumenmc.autopilot.utils.CameraSwitcher();
    private static final int TAKEOFF_COOLDOWN_TICKS = 5;
    private static int takeoffCooldown = 0;
    private static boolean onTakeoff;
    public static double pitchMod = 1f;

    public static Vec3 previousPosition;
    public static double currentVelocity;
    public static double currentVelocityHorizontal;

    public static boolean isDescending;
    public static boolean pullUp;
    public static boolean pullDown;

    private static double velHigh = 0f;
    private static double velLow = 0f;

    public static int argXpos;
    public static int argZpos;
    public static boolean isChained = false;
    public static boolean isflytoActive = false;
    public static boolean forceLand = false;
    /**
     * Set by "Fly to" from LumenWaypoints: land at the destination even if Auto
     * Landing is off in the config.
     */
    public static boolean landAtDestination = false;
    public static boolean isLanding = false;
    public static float GLIDE_ANGLE = 0.0f;
    public static boolean doGlide = false;
    public static double distance = 0f;
    public static double groundheight;

    // Strategy mode fields
    private static FlightStrategy climbStrategy;
    private static FlightStrategy cruiseStrategy;
    public static FlightPhase strategyPhase = FlightPhase.CLIMB;
    public static int climbTick = 0;
    public static int cruiseTick = 0;
    public static boolean strategyActive = false;

    // Fast Travel mode
    private static final FastTravelController fastTravel = new FastTravelController();
    /**
     * Set when Fast Travel ran out of rockets: the flight continues in Firework
     * Saving.
     */
    public static boolean fastTravelFallback = false;
    /**
     * Set by the frame logic each frame Fast Travel is steering; consumed per tick.
     */
    private static boolean fastTravelRocketsWanted = false;
    private static final double FAST_TRAVEL_NO_ROCKET_DISTANCE = 150;

    /**
     * The player the current flight belongs to; a respawn or another world gives a
     * new one.
     */
    private static LocalPlayer flightPlayer;

    @Override
    public void onInitializeClient() {
        minecraftClient = Minecraft.getInstance();

        // Load precomputed pitch strategies
        climbStrategy = FlightStrategy.loadResource("climb.csv", 254);
        cruiseStrategy = FlightStrategy.loadResource("cruise.csv", 357);
        if (climbStrategy == null || cruiseStrategy == null) {
            LOGGER.warn("Strategy mode unavailable — falling back to classic mode. "
                    + "Check that strategy CSV resources are present in the mod JAR.");
        }

        KeyBindings.init();
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MODID, "hud"), (context, tickCounter) -> {
            LumenAutopilot.this.onScreenTick();
            HudRenderer.drawHud(context, tickCounter);
        });

        ClientTickEvents.END_CLIENT_TICK.register(e -> this.onClientTick());
        // Registered after onClientTick so it sees this tick's final autoFlight value.
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) {
                var restore = cameraSwitcher.tick(false, false, mc.options.getCameraType());
                if (restore != null)
                    mc.options.setCameraType(restore);
                cameraSwitcher.reset();
                return;
            }
            var next = cameraSwitcher.tick(autoFlight, ModConfig.INSTANCE.thirdPersonOnAutoflight,
                    mc.options.getCameraType());
            if (next != null)
                mc.options.setCameraType(next);
        });

        ClientCommands.register(minecraftClient);
    }

    public static String getModId() {
        return MODID;
    }

    public static void takeoff() {
        LocalPlayer player = minecraftClient.player;
        if (!onTakeoff) {
            if (player != null) {
                if (ModConfig.INSTANCE.elytraAutoSwap) {
                    ItemStack worn = ElytraManager.getChestplateSlot(player);
                    boolean wornIsGood = worn.is(Items.ELYTRA)
                            && worn.getMaxDamage() - worn.getDamageValue() > ModConfig.INSTANCE.elytraReplaceDurability;
                    // An elytra already on is enough: no spare is needed to take off with it
                    if (!wornIsGood && !equipElytra(player) && !worn.is(Items.ELYTRA)) {
                        player.sendOverlayMessage(
                                Component.translatable("text." + MODID + ".takeoffFail.noElytraInInventory")
                                        .withStyle(ChatFormatting.RED));
                        return;
                    }
                } else {
                    ItemStack itemStack = ElytraManager.getChestplateSlot(player);

                    if (itemStack.getItem() != Items.ELYTRA) {
                        player.sendOverlayMessage(
                                Component.translatable("text." + MODID + ".takeoffFail.noElytraEquipped")
                                        .withStyle(ChatFormatting.RED));
                        return;
                    }
                    int elytraDamage = itemStack.getMaxDamage() - itemStack.getDamageValue();
                    if (elytraDamage == 1) {
                        player.sendOverlayMessage(Component.translatable("text." + MODID + ".takeoffFail.elytraBroken")
                                .withStyle(ChatFormatting.RED));
                        return;
                    }
                }
                Item itemMain = player.getMainHandItem().getItem();
                Item itemOff = player.getOffhandItem().getItem();
                var chestplateSlot = ElytraManager.getChestplateSlot(player);
                Item itemChest = chestplateSlot.getItem();
                int elytraDamage = chestplateSlot.getMaxDamage() - chestplateSlot.getDamageValue();
                if (itemChest != Items.ELYTRA) {
                    player.sendOverlayMessage(Component.translatable("text.lumenautopilot.takeoffFail.noElytraEquipped")
                            .withStyle(ChatFormatting.RED));
                    return;
                }
                if (elytraDamage == 1) {
                    player.sendOverlayMessage(Component.translatable("text.lumenautopilot.takeoffFail.elytraBroken")
                            .withStyle(ChatFormatting.RED));
                    return;
                }
                if (itemMain != Items.FIREWORK_ROCKET && itemOff != Items.FIREWORK_ROCKET) {
                    player.sendOverlayMessage(Component.translatable("text.lumenautopilot.takeoffFail.fireworkRequired")
                            .withStyle(ChatFormatting.RED));
                    return;
                }

                Level world = player.level();
                Vec3 clientPos = player.position();
                int l = world.getMaxY();
                int n = 2;
                double c = clientPos.y();
                for (double i = c; i < l; i++) {
                    BlockPos blockPos = BlockPos.containing(clientPos.x(), clientPos.y() + n, clientPos.z());
                    if (!world.getBlockState(blockPos).isAir()) {
                        player.sendOverlayMessage(
                                Component.translatable("text.lumenautopilot.takeoffFail.clearSkyNeeded")
                                        .withStyle(ChatFormatting.RED));
                        return;
                    }
                    n++;
                }
                takeoffCooldown = TAKEOFF_COOLDOWN_TICKS;
                FlightInputController.requestTakeoffJump();
            }
            return;
        }
        if (player != null) {
            if (groundheight > ModConfig.INSTANCE.minHeight) {
                completeTakeoff(player);
                return;
            }
            boolean boost = currentVelocity < 0.75f && player.getXRot() <= -89.5f;
            FlightInputController.requestTakeoff(boost);
        }
    }

    /** True while a take-off or an auto flight is in progress. */
    public static boolean isBusy() {
        return autoFlight || onTakeoff || takeoffCooldown > 0;
    }

    /**
     * Cancels take-off / auto flight and gives control back to the player (same
     * state changes as the abort key).
     */
    public static void stop() {
        onTakeoff = false;
        takeoffCooldown = 0;
        autoFlight = false;
        isChained = false;
        isflytoActive = false;
        landAtDestination = false;
        fastTravelFallback = false;
        FlightInputController.reset();
        doGlide = true;
    }

    /**
     * Forgets everything about the current take-off / flight, including a pending
     * destination. Plain state only; keys and items are handled by the caller.
     */
    static void clearFlightIntent() {
        autoFlight = false;
        onTakeoff = false;
        takeoffCooldown = 0;
        isChained = false;
        isflytoActive = false;
        landAtDestination = false;
        forceLand = false;
        isLanding = false;
        fastTravelFallback = false;
        fastTravelRocketsWanted = false;
    }

    /**
     * A landing sound from the config; a mistyped id is silently skipped instead of
     * crashing mid-air.
     */
    public static Identifier landingSound(String id) {
        return id == null || id.isBlank() ? null : Identifier.tryParse(id);
    }

    public static void playLandingSound(Player player) {
        Identifier id = landingSound(ModConfig.INSTANCE.playSoundOnLanding);
        if (id != null)
            player.playSound(SoundEvent.createVariableRangeEvent(id), 1.3f, 1f);
    }

    private static void completeTakeoff(LocalPlayer player) {
        onTakeoff = false;
        FlightInputController.reset();
        autoFlight = true;
        fastTravel.reset();
        fastTravelFallback = false;
        pitchMod = 3f;
        if (ModConfig.INSTANCE.strategyMode && climbStrategy != null && cruiseStrategy != null) {
            strategyPhase = player.position().y >= ModConfig.INSTANCE.cruiseAltitudeMax
                    ? FlightPhase.CRUISE
                    : FlightPhase.CLIMB;
            climbTick = 0;
            cruiseTick = 0;
        }
        FreeCameraState.init();
        if (isChained) {
            isflytoActive = true;
            isChained = false;
            player.sendOverlayMessage(Component.translatable("text.lumenautopilot.flyto", argXpos, argZpos)
                    .withStyle(ChatFormatting.GREEN));
        }
    }

    private static void abortTakeoff(LocalPlayer player) {
        onTakeoff = false;
        takeoffCooldown = 0;
        isChained = false;
        landAtDestination = false;
        FlightInputController.reset();
        player.sendOverlayMessage(
                Component.translatable("text.lumenautopilot.takeoffAbort.noFirework").withStyle(ChatFormatting.RED));
        doGlide = true;
    }

    private void onScreenTick() // Once every screen frame
    {
        // Stops logic when paused.
        if (minecraftClient.isPaused()) {
            doGlide = false;
            if (minecraftClient.isLocalServer())
                return;
        }

        // Player is null when it isn't currently in a world. Optimization spot here.
        Player player = minecraftClient.player;
        if (player == null)
            return;

        // Fps adaptation (not perfect but works nicely most of the time)
        float fps_delta = minecraftClient.getDeltaTracker().getGameTimeDeltaTicks();
        float fps_result = 20 / fps_delta;
        double speedMod = 60 / fps_result; // Adapt to base 60 FPS

        // Calculate hard coded flight modes based on pitch.
        float pitch = player.getXRot();
        // if (doGlide) {
        // if (pitch < GLIDE_ANGLE) {
        // player.setPitch((float) (pitch +
        // ModConfig.INSTANCE.pullDownSpeed*speedMod*3));
        // pitch = player.getPitch();
        // if (pitch >= GLIDE_ANGLE) {
        // player.setPitch(GLIDE_ANGLE);
        // doGlide = false;
        // }
        // }
        // else if (pitch > GLIDE_ANGLE){
        // player.setPitch((float) (pitch -
        // ModConfig.INSTANCE.pullDownSpeed*speedMod)*3);
        // pitch = player.getPitch();
        // if (pitch <= GLIDE_ANGLE) {
        // player.setPitch(GLIDE_ANGLE);
        // doGlide = false;
        // }
        // }
        // }
        if (onTakeoff) {
            if (pitch > -90f) {
                player.setXRot((float) (pitch - ModConfig.INSTANCE.takeOffPull * speedMod));
                pitch = player.getXRot();
            }
            if (pitch <= -90f)
                player.setXRot(-90f); // Very stiff and unnatural movement
        }
        if (autoFlight) {
            // Flyto behavior
            if (isflytoActive || forceLand) {
                if (isLanding || forceLand) {
                    if (!LandingPolicy.shouldLand(forceLand, ModConfig.INSTANCE.autoLanding, landAtDestination)) {
                        isflytoActive = false;
                        isLanding = false;
                        return;
                    }
                    isDescending = true;
                    if (ModConfig.INSTANCE.riskyLanding && groundheight > 60) {
                        riskyLanding(player, speedMod);
                    } else {
                        smoothLanding(player, speedMod);
                    }
                } else {
                    Vec3 playerPosition = player.position();
                    double f = (double) argXpos - playerPosition.x;
                    double d = (double) argZpos - playerPosition.z;
                    float targetYaw = Mth.wrapDegrees((float) (Mth.atan2(d, f) * 57.2957763671875D) - 90.0F);
                    float yaw = Mth.wrapDegrees(player.getYRot());
                    if (Math.abs(yaw - targetYaw) < ModConfig.INSTANCE.turningSpeed * 2 * speedMod)
                        player.setYRot(targetYaw);
                    else {
                        if (yaw < targetYaw)
                            player.setYRot((float) (yaw + ModConfig.INSTANCE.turningSpeed * speedMod));
                        if (yaw > targetYaw)
                            player.setYRot((float) (yaw - ModConfig.INSTANCE.turningSpeed * speedMod));
                    }
                    distance = Math.sqrt(f * f + d * d);
                    if (distance < 20) {
                        minecraftClient.player.sendOverlayMessage(
                                Component.translatable("text.lumenautopilot.landing").withStyle(ChatFormatting.BLUE));
                        playLandingSound(player);
                        isLanding = true;
                    }
                }
            }
            // Flight pitch behavior (classic mode only — strategy mode controls
            // pitch in onClientTick at 20 TPS)
            if (pullUp && !(isLanding || forceLand) && !strategyActive) {
                player.setXRot((float) (pitch - ModConfig.INSTANCE.pullUpSpeed * speedMod));
                pitch = player.getXRot();
                if (pitch <= ModConfig.INSTANCE.pullUpAngle) {
                    player.setXRot((float) ModConfig.INSTANCE.pullUpAngle);
                }
            }
            if (pullDown && !(isLanding || forceLand) && !strategyActive) {
                player.setXRot((float) (pitch + ModConfig.INSTANCE.pullDownSpeed * pitchMod * speedMod));
                pitch = player.getXRot();
                if (pitch >= ModConfig.INSTANCE.pullDownAngle) {
                    player.setXRot((float) ModConfig.INSTANCE.pullDownAngle);
                }
            }
        } else {
            velHigh = 0f;
            velLow = 0f;
            isLanding = false;
            forceLand = false;
            if (!onTakeoff && takeoffCooldown == 0 && !isChained)
                landAtDestination = false; // keep it while a "Fly to" take-off is still in progress
            isflytoActive = false;
            pullUp = false;
            pitchMod = 1f;
            pullDown = false;
            strategyActive = false;
            fastTravelFallback = false;
            FreeCameraState.reset();
        }
    }

    private void onClientTick() // 20 times a second, before first screen tick
    {
        if (!(minecraftClient.isPaused() && minecraftClient.isLocalServer()))
            Hud.tick();
        double velMod;

        LocalPlayer player = minecraftClient.player;

        if (player == null) {
            clearFlightIntent();
            flightPlayer = null;
            ElytraManager.autoSwapIsActive = false;
            FireworkHelper.clearRestore();
            FlightInputController.reset();
            return;
        }

        // Died, respawned or changed world: nothing of the old flight may carry over
        if (player != flightPlayer || !player.isAlive()) {
            flightPlayer = player;
            clearFlightIntent();
            FireworkHelper.clearRestore();
            FlightInputController.reset();
        }

        if (player.isFallFlying())
            calculateHud = true;
        else {
            calculateHud = false;
            autoFlight = false;
            groundheight = -1f;
            climbTick = 0;
            cruiseTick = 0;
            strategyActive = false;
            if (!onTakeoff && takeoffCooldown == 0) {
                FlightInputController.reset();
            }
        }

        KeyBindings.pollCancelInScreen(minecraftClient);
        if (KeyBindings.consumeCancelPress() && isBusy()) {
            stop();
            player.sendOverlayMessage(
                    Component.translatable("text.lumenautopilot.cancelled").withStyle(ChatFormatting.YELLOW));
            return;
        }

        double altitude;
        if (autoFlight) {
            var durability = getElytraDurability(player);
            if (ModConfig.INSTANCE.emergencyLand && durability < ModConfig.INSTANCE.elytraReplaceDurability) {
                if (ModConfig.INSTANCE.elytraAutoSwap) {
                    if (canRestockElytra(player)) {
                        forceLand = !tryRestockElytra(player);
                    } else {
                        forceLand = true;
                    }
                } else {
                    forceLand = true;
                }
            }

            altitude = player.position().y;

            if (player.isInWater() || player.isInLava()) {
                isflytoActive = false;
                isLanding = false;
                autoFlight = false;
                FlightInputController.reset();
                return;
            }

            if (ModConfig.INSTANCE.flightMode == FlightMode.FAST_TRAVEL && !fastTravelFallback && !onTakeoff
                    && !isLanding && !forceLand) {
                if (FireworkHelper.countFireworks(player) < ModConfig.INSTANCE.fastTravelMinRockets) {
                    fastTravelFallback = true;
                    strategyActive = false;
                    isDescending = true;
                    player.sendOverlayMessage(Component.translatable("text.lumenautopilot.fastTravel.noFireworks")
                            .withStyle(ChatFormatting.RED));
                }
            }
            if (ModConfig.INSTANCE.flightMode == FlightMode.FAST_TRAVEL && !fastTravelFallback && !onTakeoff
                    && !isLanding && !forceLand) {
                // Fast Travel: hold the set altitude and fire rockets on an interval
                strategyActive = true;
                double pitch = FastTravelController.pitchFor(altitude, ModConfig.INSTANCE.fastTravelAltitude,
                        ModConfig.INSTANCE.fastTravelMaxPitch);
                player.setXRot((float) pitch);
                // Rockets are counted in onClientTick (20 TPS), not here (per frame)
                fastTravelRocketsWanted = !(isflytoActive && distance < FAST_TRAVEL_NO_ROCKET_DISTANCE);
            } else if (ModConfig.INSTANCE.strategyMode && climbStrategy != null && cruiseStrategy != null && !onTakeoff
                    && !isLanding && !forceLand) {
                // Strategy mode: altitude-based phase switching + precomputed pitch waveform
                strategyActive = true;

                // Hysteresis phase switching based on absolute altitude
                if (strategyPhase == FlightPhase.CLIMB && altitude >= ModConfig.INSTANCE.cruiseAltitudeMax) {
                    strategyPhase = FlightPhase.CRUISE;
                    cruiseTick = 0;
                } else if (strategyPhase == FlightPhase.CRUISE && altitude <= ModConfig.INSTANCE.cruiseAltitudeMin) {
                    strategyPhase = FlightPhase.CLIMB;
                    climbTick = 0;
                }

                // Apply precomputed pitch for the current phase
                FlightStrategy strategy;
                int tick;
                if (strategyPhase == FlightPhase.CLIMB) {
                    strategy = climbStrategy;
                    tick = climbTick;
                } else {
                    strategy = cruiseStrategy;
                    tick = cruiseTick;
                }
                double angle = strategy.angleAt(tick);
                player.setXRot((float) Math.max(-90.0, Math.min(90.0, -angle)));

                // Advance the waveform tick index
                if (strategyPhase == FlightPhase.CLIMB) {
                    climbTick = strategy.nextTick(climbTick);
                } else {
                    cruiseTick = strategy.nextTick(cruiseTick);
                }
            } else {
                // Classic mode: velocity-thresholded hysteresis controller
                strategyActive = false;
                if (isDescending) {
                    pullUp = false;
                    pullDown = true;
                    if (altitude > ModConfig.INSTANCE.maxHeight) {
                        velHigh = 0.3f;
                    } else if (altitude > ModConfig.INSTANCE.maxHeight - 10) {
                        velLow = 0.28475f;
                    }
                    velMod = Math.max(velHigh, velLow);
                    if (currentVelocity >= ModConfig.INSTANCE.pullDownMaxVelocity + velMod) {
                        isDescending = false;
                        pullDown = false;
                        pullUp = true;
                        pitchMod = 1f;
                    }
                } else {
                    velHigh = 0f;
                    velLow = 0f;
                    pullUp = true;
                    pullDown = false;
                    if (currentVelocity <= ModConfig.INSTANCE.pullUpMinVelocity
                            || altitude > ModConfig.INSTANCE.maxHeight - 10) {
                        isDescending = true;
                        pullDown = true;
                        pullUp = false;
                    }
                }
            }
        }
        if (KeyBindings.consumeTakeoffPress()) {
            if (onTakeoff) {
                onTakeoff = false;
                takeoffCooldown = 0;
                isChained = false;
                landAtDestination = false;
                FlightInputController.reset();
                doGlide = true;
            } else {
                takeoff();
            }
        }

        if (KeyBindings.consumeLandPress() && autoFlight) {
            player.sendOverlayMessage(
                    Component.translatable("text.lumenautopilot.landing").withStyle(ChatFormatting.BLUE));
            playLandingSound(player);
            FlightInputController.reset();
            forceLand = true;
        }

        if (KeyBindings.consumeConfigPress()) {
            if (player.isFallFlying()) {
                if (!autoFlight && groundheight < ModConfig.INSTANCE.minHeight) {
                    player.sendOverlayMessage(Component.translatable("text.lumenautopilot.autoFlightFail.tooLow")
                            .withStyle(ChatFormatting.RED));
                    doGlide = true;
                } else {
                    // If the player is flying an elytra, we start the auto flight
                    autoFlight = !autoFlight;
                    FlightInputController.reset();
                    if (autoFlight) {
                        fastTravel.reset();
                        fastTravelFallback = false;
                        isDescending = true;
                        pitchMod = 3f;
                        FreeCameraState.init();
                        // Initialize strategy phase based on current altitude
                        if (ModConfig.INSTANCE.strategyMode && climbStrategy != null && cruiseStrategy != null) {
                            strategyPhase = player.position().y >= ModConfig.INSTANCE.cruiseAltitudeMax
                                    ? FlightPhase.CRUISE
                                    : FlightPhase.CLIMB;
                            climbTick = 0;
                            cruiseTick = 0;
                        }
                    }
                }
            } else {
                // Otherwise, we open the settings
                Screen configScreen = OptionsScreen.create(minecraftClient.gui.screen());
                minecraftClient.gui.setScreen(configScreen);
            }
        }

        if (takeoffCooldown > 0) {
            if (--takeoffCooldown == 0)
                onTakeoff = true;
        }

        if (onTakeoff) {
            takeoff();
        }

        tickFlightInput(player);

        if (calculateHud) {
            computeVelocity();
            Hud.drawHud(player);
        } else {
            previousPosition = null;
            Hud.clearHud();
        }
    }

    private static void tickFlightInput(LocalPlayer player) {
        if (fastTravelRocketsWanted) {
            fastTravelRocketsWanted = false;
            if (autoFlight && fastTravel.tickRocket(ModConfig.INSTANCE.fastTravelRocketInterval)) {
                FlightInputController.requestRocket();
            }
        }
        if (takeoffCooldown > 0) {
            FlightInputController.requestTakeoffJump();
        }
        if (autoFlight && !onTakeoff && !isLanding && !forceLand && !strategyActive && ModConfig.INSTANCE.poweredFlight
                && currentVelocity < 1.25f) {
            FlightInputController.requestPoweredFlight();
        }
        FlightInputController.tick(minecraftClient);
        if (autoFlight && strategyActive && ModConfig.INSTANCE.flightMode == FlightMode.FAST_TRAVEL
                && FlightInputController.consumeRocketFailure()) {
            fastTravelFallback = true;
            strategyActive = false;
            isDescending = true;
            player.sendOverlayMessage(
                    Component.translatable("text.lumenautopilot.fastTravel.noFireworks").withStyle(ChatFormatting.RED));
        }
        if (onTakeoff && FlightInputController.consumeTakeoffFireworkFailure()) {
            abortTakeoff(player);
        }
    }

    private static boolean tryRestockElytra(LocalPlayer player) {
        if (ModConfig.INSTANCE.elytraHotswap) {
            return equipElytra(player);
        }
        return false;
    }

    private static boolean canRestockElytra(LocalPlayer player) {
        var result = getElytraIndex(player);
        return result != -100;
    }

    private void computeVelocity() {
        Vec3 newPosition;
        Player player = minecraftClient.player;
        if (player != null && !(minecraftClient.isPaused() && minecraftClient.isLocalServer())) {
            newPosition = player.position();
            if (previousPosition == null)
                previousPosition = newPosition;

            Vec3 difference = new Vec3(newPosition.x - previousPosition.x, newPosition.y - previousPosition.y,
                    newPosition.z - previousPosition.z);
            Vec3 difference_horizontal = new Vec3(newPosition.x - previousPosition.x, 0,
                    newPosition.z - previousPosition.z);
            previousPosition = newPosition;

            currentVelocity = difference.length();
            currentVelocityHorizontal = difference_horizontal.length();
        }
    }

    private void smoothLanding(Player player, double speedMod) {
        float yaw = Mth.wrapDegrees(player.getYRot());
        float pitch = Mth.wrapDegrees(player.getXRot());
        float fallPitchMax = 50f;
        float fallPitchMin = 30f;
        float fallPitch;
        if (groundheight > 50) {
            fallPitch = fallPitchMax;
        } else if (groundheight < 20) {
            fallPitch = fallPitchMin;
        } else {
            fallPitch = (float) ((groundheight - 20) / 30) * 20 + fallPitchMin;
        }
        pitchMod = 3f;
        player.setYRot((float) (yaw + ModConfig.INSTANCE.autoLandSpeed * speedMod));
        player.setXRot((float) (pitch + ModConfig.INSTANCE.pullDownSpeed * pitchMod * speedMod));
        pitch = player.getXRot();
        if (pitch >= fallPitch) {
            player.setXRot(fallPitch);
        }
    }

    private void riskyLanding(Player player, double speedMod) {
        float pitch = player.getXRot();
        player.setXRot((float) (pitch + ModConfig.INSTANCE.takeOffPull * speedMod));
        pitch = player.getXRot();
        if (pitch > 90f)
            player.setXRot(90f);
    }
}
