package dev.lumenmc.autopilot.waypoints;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import java.util.concurrent.CompletableFuture;

/**
 * Suggests the LumenWaypoints waypoints of the current dimension, quoted so
 * names with spaces work.
 */
public class WaypointSuggestionProvider implements SuggestionProvider<FabricClientCommandSource> {
    @Override
    public CompletableFuture<Suggestions> getSuggestions(CommandContext<FabricClientCommandSource> context,
            SuggestionsBuilder builder) {
        WaypointSource source = WaypointSources.current();
        if (source != null) {
            for (WaypointSource.Target target : source.list()) {
                builder.suggest('"' + target.name().replace("\"", "") + '"');
            }
        }
        return builder.buildFuture();
    }
}
