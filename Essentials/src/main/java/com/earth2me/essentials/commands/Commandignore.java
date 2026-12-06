package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("ignore")
@Permission("essentials.ignore")
public class Commandignore {
    private final Essentials essentials;

    public Commandignore(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void listIgnored(final @Executor Player player) {
        essentials.recordCommand("ignore");
        final User user = essentials.getUser(player);
        final StringBuilder ignored = new StringBuilder();
        for (final UUID uuid : user._getIgnoredPlayers()) {
            final User ignoredUser = essentials.getUser(uuid);
            if (ignoredUser != null && ignoredUser.getName() != null && !ignoredUser.getName().trim().isEmpty()) {
                ignored.append(ignoredUser.getName()).append(' ');
            }
        }
        final String ignoredList = ignored.toString().trim();
        user.sendTl(ignoredList.length() > 0 ? "ignoredList" : "noIgnored", ignoredList);
    }

    @Executes
    void toggleIgnore(final @Executor Player player, @PlayerSuggestions @StringArg(WORD) final String targetName) {
        essentials.recordCommand("ignore");
        final User user = essentials.getUser(player);
        try {
            final User target = essentials.matchUser(essentials.getServer(), user, targetName, false, true);
            if (target.isIgnoreExempt()) {
                user.sendTl("ignoreExempt");
            } else if (user.isIgnoredPlayer(target)) {
                user.setIgnoredPlayer(target, false);
                user.sendTl("unignorePlayer", target.getName());
            } else if (user.getUUID().equals(target.getUUID())) {
                user.sendTl("ignoreYourself");
            } else {
                user.setIgnoredPlayer(target, true);
                user.sendTl("ignorePlayer", target.getName());
            }
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "ignore");
        }
    }

    @CustomSuggestion
    public @interface PlayerSuggestions {
    }

    @PlayerSuggestions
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
}
