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
import org.bukkit.Statistic;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("rest")
@Aliases("erest")
@Permission("essentials.rest")
public class Commandrest {
    private final Essentials essentials;

    public Commandrest(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void restSelf(final CommandSender commandSender) {
        essentials.recordCommand("rest");
        if (commandSender instanceof Player player) {
            restPlayer(essentials.getUser(player));
        } else {
            essentials.showError(new CommandSource(essentials, commandSender), new NotEnoughArgumentsException(), "rest");
        }
    }

    @Executes
    void restTarget(final CommandSender commandSender, @RestTargetSuggestions @StringArg(WORD) final String searchTerm) {
        essentials.recordCommand("rest");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            if (commandSender instanceof Player player && !essentials.getUser(player).isAuthorized("essentials.rest.others")) {
                restPlayer(essentials.getUser(player));
                return;
            }

            if (searchTerm.isEmpty()) {
                throw new PlayerNotFoundException();
            }
            if (sender.isPlayer() && (searchTerm.equals("@s") || searchTerm.equals("@p"))) {
                restOther(sender, essentials.getUser(sender.getPlayer()));
                return;
            }

            final boolean skipHidden = sender.isPlayer() && !essentials.getUser(sender.getPlayer()).canInteractVanished();
            if (searchTerm.equals("*") || searchTerm.equals("**")) {
                for (final User user : essentials.getOnlineUsers()) {
                    if (skipHidden && user.isHidden(sender.getPlayer()) && user.isHiddenFrom(sender.getPlayer())) {
                        continue;
                    }
                    restOther(sender, user);
                }
                return;
            }

            final User sourceUser = sender.isPlayer() ? essentials.getUser(sender.getPlayer()) : null;
            final boolean getHidden = sourceUser == null || sourceUser.canInteractVanished();
            restOther(sender, essentials.matchUser(essentials.getServer(), sourceUser, searchTerm, getHidden, false));
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "rest");
        }
    }

    private void restOther(final CommandSource sender, final User user) {
        restPlayer(user);
        sender.sendTl("restOther", user.getDisplayName());
    }

    private void restPlayer(final User user) {
        user.getBase().setStatistic(Statistic.TIME_SINCE_REST, 0);
        user.sendTl("rest");
    }

    @CustomSuggestion
    public @interface RestTargetSuggestions {
    }

    @RestTargetSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestTargets(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        if (sender.hasPermission("essentials.rest.others")) {
            for (final Player player : Bukkit.getOnlinePlayers()) {
                if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                    builder.suggest(player.getName());
                }
            }
            builder.suggest("*");
            builder.suggest("**");
        }
        return builder.buildFuture();
    }
}
