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
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("tpall")
@Aliases("etpall")
@Permission("essentials.tpall")
public class Commandtpall {
    private final Essentials essentials;

    public Commandtpall(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void teleportSelf(final CommandSender commandSender) {
        final CommandSource sender = new CommandSource(essentials, commandSender);
        essentials.recordCommand("tpall");
        if (commandSender instanceof Player player) {
            teleportAllPlayers(sender, essentials.getUser(player));
        } else {
            essentials.showError(sender, new NotEnoughArgumentsException(), "tpall");
        }
    }

    @Executes
    void teleportToTarget(final CommandSender commandSender, @TpAllTargetSuggestions @StringArg(WORD) final String targetName) {
        final CommandSource sender = new CommandSource(essentials, commandSender);
        essentials.recordCommand("tpall");
        try {
            final List<Player> matches = essentials.getServer().matchPlayer(targetName);
            if (matches.isEmpty()) {
                throw new PlayerNotFoundException();
            }
            teleportAllPlayers(sender, essentials.getUser(matches.get(0)));
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "tpall");
        }
    }

    private void teleportAllPlayers(final CommandSource sender, final User target) {
        sender.sendTl("teleportAll");
        final Location loc = target.getLocation();
        for (final User player : essentials.getOnlineUsers()) {
            if (target == player) {
                continue;
            }
            if (sender.getSender().equals(target.getBase()) && target.getWorld() != player.getWorld() && essentials.getSettings().isWorldTeleportPermissions() && !target.isAuthorized("essentials.worlds." + target.getWorld().getName())) {
                continue;
            }
            final CompletableFuture<Boolean> future = new CompletableFuture<>();
            future.exceptionally(exception -> {
                essentials.showError(sender, exception, "tpall");
                return false;
            });
            player.getAsyncTeleport().now(loc, false, TeleportCause.COMMAND, future);
        }
    }

    @CustomSuggestion
    public @interface TpAllTargetSuggestions {
    }

    @TpAllTargetSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestTargets(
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
