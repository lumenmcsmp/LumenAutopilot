package dev.lumenmc.autopilot.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.lumenmc.autopilot.LumenAutopilot;
import dev.lumenmc.autopilot.config.ModConfig;
import dev.lumenmc.autopilot.input.FlightInputController;
import dev.lumenmc.autopilot.strategy.FlightMode;
import dev.lumenmc.autopilot.utils.FreeCameraState;
import dev.lumenmc.autopilot.waypoints.WaypointResolver;
import dev.lumenmc.autopilot.waypoints.WaypointSources;
import dev.lumenmc.autopilot.waypoints.WaypointSuggestionProvider;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

/**
 * All commands live under {@code /autopilot}:
 * <ul>
 * <li>{@code /autopilot flyto <waypoint | X Z>}</li>
 * <li>{@code /autopilot takeoff [waypoint | X Z]}</li>
 * <li>{@code /autopilot land}</li>
 * <li>{@code /autopilot mode <saving|fast>}</li>
 * </ul>
 * Waypoint names come from LumenWaypoints (optional); coordinates always work.
 */
public class ClientCommands {
    private static final int MAX_COORD = 2000000000;

    public static void register(Minecraft minecraftClient) {
        ClientCommandRegistrationCallback.EVENT
                .register((dispatcher,
                        registryAccess) -> dispatcher.register(literal("autopilot")
                                .then(literal("flyto")
                                        .then(argument("Name", StringArgumentType.string())
                                                .suggests(new WaypointSuggestionProvider()).executes(
                                                        context -> withWaypoint(minecraftClient, context,
                                                                (x, z) -> startFlyTo(minecraftClient,
                                                                        context.getSource(), x, z))))
                                        .then(argument("X", IntegerArgumentType.integer(-MAX_COORD, MAX_COORD))
                                                .then(argument("Z", IntegerArgumentType.integer(-MAX_COORD, MAX_COORD))
                                                        .executes(context -> startFlyTo(minecraftClient,
                                                                context.getSource(),
                                                                IntegerArgumentType.getInteger(context, "X"),
                                                                IntegerArgumentType.getInteger(context, "Z"))))))
                                .then(literal("takeoff")
                                        .then(argument("Name",
                                                StringArgumentType.string())
                                                .suggests(new WaypointSuggestionProvider()).executes(
                                                        context -> withWaypoint(
                                                                minecraftClient, context,
                                                                (x, z) -> startTakeoff(x, z))))
                                        .then(argument("X", IntegerArgumentType.integer(-MAX_COORD, MAX_COORD))
                                                .then(argument("Z", IntegerArgumentType.integer(-MAX_COORD, MAX_COORD))
                                                        .executes(context -> startTakeoff(
                                                                IntegerArgumentType.getInteger(context, "X"),
                                                                IntegerArgumentType.getInteger(context, "Z")))))
                                        .executes(context -> { // Without a destination
                                            LumenAutopilot.takeoff();
                                            return 1;
                                        }))
                                .then(literal("mode")
                                        .then(literal("saving").executes(
                                                context -> setMode(minecraftClient, FlightMode.FIREWORK_SAVING)))
                                        .then(literal("fast")
                                                .executes(context -> setMode(minecraftClient, FlightMode.FAST_TRAVEL))))
                                .then(literal("stop").executes(context -> {
                                    LumenAutopilot.stop();
                                    return 1;
                                })).then(literal("land").executes(context -> land(minecraftClient)))));
    }

    private interface Destination {
        int go(int x, int z);
    }

    /**
     * Resolves the typed waypoint name through LumenWaypoints and runs
     * {@code action} on its X/Z.
     */
    private static int withWaypoint(Minecraft minecraftClient, CommandContext<FabricClientCommandSource> context,
            Destination action) {
        LocalPlayer player = minecraftClient.player;
        if (player == null)
            return 0;

        String name = StringArgumentType.getString(context, "Name");
        WaypointResolver.Result result = WaypointResolver.resolve(WaypointSources.current(), name);
        switch (result.status()) {
            case FOUND :
                return action.go(result.x(), result.z());
            case OTHER_DIMENSION :
                player.sendOverlayMessage(
                        Component
                                .translatable("text.lumenautopilot.waypoint.otherDimension", name,
                                        WaypointResolver.prettyDimension(result.dimension()))
                                .withStyle(ChatFormatting.RED));
                return 0;
            case NO_PROVIDER :
                player.sendOverlayMessage(Component.translatable("text.lumenautopilot.waypoint.needsLumenWaypoints")
                        .withStyle(ChatFormatting.RED));
                return 0;
            default :
                player.sendOverlayMessage(Component.translatable("text.lumenautopilot.waypoint.notFound", name)
                        .withStyle(ChatFormatting.RED));
                return 0;
        }
    }

    private static int startFlyTo(Minecraft minecraftClient, FabricClientCommandSource source, int x, int z) {
        return flyToNow(minecraftClient, x, z, false) ? 1 : 0;
    }

    private static int startTakeoff(int x, int z) {
        takeoffToNow(x, z, false);
        return 1;
    }

    /**
     * Starts the fly-to autopilot toward X/Z. Needs the player to be flying
     * already, high enough.
     *
     * @param landAtDestination
     *            land on arrival even if Auto Landing is off in the config
     * @return false (after telling the player why) if it could not start
     */
    public static boolean flyToNow(Minecraft minecraftClient, int x, int z, boolean landAtDestination) {
        LocalPlayer player = minecraftClient.player;
        if (player == null)
            return false;

        if (!player.isFallFlying()) {
            player.sendOverlayMessage(Component.translatable("text.lumenautopilot.flytoFail.flyingRequired")
                    .withStyle(ChatFormatting.RED));
            return false;
        }
        if (LumenAutopilot.groundheight <= ModConfig.INSTANCE.minHeight) {
            player.sendOverlayMessage(
                    Component.translatable("text.lumenautopilot.autoFlightFail.tooLow").withStyle(ChatFormatting.RED));
            return false;
        }

        LumenAutopilot.landAtDestination = landAtDestination;
        LumenAutopilot.autoFlight = true;
        LumenAutopilot.argXpos = x;
        LumenAutopilot.argZpos = z;
        LumenAutopilot.isflytoActive = true;
        LumenAutopilot.pitchMod = 3f;
        FreeCameraState.init();

        player.sendOverlayMessage(
                Component.translatable("text.lumenautopilot.flyto", x, z).withStyle(ChatFormatting.GREEN));
        return true;
    }

    /**
     * Takes off (with the usual elytra / firework / sky checks), then chains the
     * fly-to toward X/Z.
     */
    public static void takeoffToNow(int x, int z, boolean landAtDestination) {
        LumenAutopilot.landAtDestination = landAtDestination;
        LumenAutopilot.argXpos = x;
        LumenAutopilot.argZpos = z;
        LumenAutopilot.isChained = true; // Chains fly-to command
        LumenAutopilot.takeoff();
        if (!LumenAutopilot.isBusy()) {
            // The take-off was refused (no fireworks, no elytra...): do not leave the chain
            // armed for the next take-off.
            LumenAutopilot.isChained = false;
            LumenAutopilot.landAtDestination = false;
        }
    }

    private static int setMode(Minecraft minecraftClient, FlightMode mode) {
        ModConfig.INSTANCE.flightMode = mode;
        LumenAutopilot.fastTravelFallback = false;
        ModConfig.INSTANCE.saveConfig(ModConfig.CONFIG_FILE.toFile());
        if (minecraftClient.player != null) {
            minecraftClient.player
                    .sendOverlayMessage(
                            Component
                                    .translatable("text.lumenautopilot.mode.set",
                                            Component.translatable(mode == FlightMode.FAST_TRAVEL
                                                    ? "text.lumenautopilot.mode.fast"
                                                    : "text.lumenautopilot.mode.saving"))
                                    .withStyle(ChatFormatting.GREEN));
        }
        return 1;
    }

    private static int land(Minecraft minecraftClient) {
        if (!LumenAutopilot.autoFlight)
            return 0;
        LocalPlayer player = minecraftClient.player;
        if (player == null)
            return 0;
        player.sendOverlayMessage(Component.translatable("text.lumenautopilot.landing").withStyle(ChatFormatting.BLUE));
        SoundEvent soundEvent = SoundEvent
                .createVariableRangeEvent(Identifier.parse(ModConfig.INSTANCE.playSoundOnLanding));
        player.playSound(soundEvent, 1.3f, 1f);
        FlightInputController.reset();
        LumenAutopilot.forceLand = true;
        return 1;
    }
}
