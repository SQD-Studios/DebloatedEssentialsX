package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import net.ess3.api.TranslatableException;
import net.essentialsx.api.v2.events.WarpModifyEvent;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("delwarp")
@Aliases({"edelwarp", "remwarp", "eremwarp", "rmwarp", "ermwarp"})
@Permission("essentials.delwarp")
public class Commanddelwarp {
    private final Essentials essentials;

    public Commanddelwarp(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender commandSender, @WarpSuggestions @StringArg(WORD) final String warpName) {
        essentials.recordCommand("delwarp");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            if (!essentials.getWarps().isWarp(warpName)) {
                throw new TranslatableException("warpNotExist");
            }
            Location location;
            try {
                location = essentials.getWarps().getWarp(warpName);
            } catch (final Exception ignored) {
                // World is unloaded/deleted
                location = null;
            }
            final WarpModifyEvent event = new WarpModifyEvent(sender.getUser(), warpName, location, null, WarpModifyEvent.WarpModifyCause.DELETE);
            essentials.getServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                return;
            }
            essentials.getWarps().removeWarp(warpName);
            sender.sendTl("deleteWarp", warpName);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "delwarp");
        }
    }

    @CustomSuggestion
    public @interface WarpSuggestions {
    }

    @WarpSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestWarps(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        JavaPlugin.getPlugin(Essentials.class).getWarps().getList().forEach(builder::suggest);
        return builder.buildFuture();
    }
}
