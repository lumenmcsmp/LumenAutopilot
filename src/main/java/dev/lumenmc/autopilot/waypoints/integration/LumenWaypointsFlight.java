package dev.lumenmc.autopilot.waypoints.integration;

import dev.lumenmc.waypoints.api.FlightController;
import dev.lumenmc.autopilot.LumenAutopilot;
import dev.lumenmc.autopilot.commands.ClientCommands;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Lets LumenWaypoints start and stop flights (entrypoint
 * {@code lumenwaypoints:flight}). Only LumenWaypoints instantiates it, so this
 * class is never loaded when LumenWaypoints is not installed.
 */
public final class LumenWaypointsFlight implements FlightController {
    @Override
    public void flyTo(String name, int x, int z) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null)
            return;
        if (player.isFallFlying()) {
            ClientCommands.flyToNow(Minecraft.getInstance(), x, z, true);
        } else {
            ClientCommands.takeoffToNow(x, z, true);
        }
    }

    @Override
    public boolean isActive() {
        return LumenAutopilot.isBusy();
    }

    @Override
    public void stop() {
        LumenAutopilot.stop();
    }
}
