package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("burn")
@Aliases("eburn")
@Permission("essentials.burn")
public class Commandburn {
    private final Essentials essentials;

    public Commandburn(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender commandSender, @BurnPlayerSuggestions @StringArg(WORD) final String playerName,
             @BurnDurationSuggestions @StringArg(WORD) final String duration) {
        essentials.recordCommand("burn");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            final List<Player> matches = essentials.getServer().matchPlayer(playerName);
            if (matches.isEmpty()) {
                throw new PlayerNotFoundException();
            }

            final User target = essentials.getUser(matches.get(0));
            if (commandSender instanceof Player sourcePlayer) {
                final User sourceUser = essentials.getUser(sourcePlayer);
                if (target.isHidden(sourcePlayer) && !sourceUser.canInteractVanished() && target.isHiddenFrom(sourcePlayer)) {
                    throw new PlayerNotFoundException();
                }
            }

            final int seconds = Integer.parseInt(duration);
            final int fireTicks = (int) Math.max(0L, Math.min((long) seconds * 20, Integer.MAX_VALUE));
            target.getBase().setFireTicks(fireTicks);
            sender.sendTl("burnMsg", target.getDisplayName(), Math.max(0, seconds));
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "burn");
        }
    }

    @CustomSuggestion
    public @interface BurnPlayerSuggestions {
    }

    @BurnPlayerSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface BurnDurationSuggestions {
    }

    @BurnDurationSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestDurations(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        CommandSuggestionUtil.COMMON_DURATIONS.forEach(builder::suggest);
        return builder.buildFuture();
    }
}
