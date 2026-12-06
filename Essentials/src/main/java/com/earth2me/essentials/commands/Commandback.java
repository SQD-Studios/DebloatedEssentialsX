package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Trade;
import com.earth2me.essentials.User;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import net.ess3.api.TranslatableException;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("back")
@Aliases({"eback", "return", "ereturn"})
@Permission("essentials.back")
public class Commandback {
    private final Essentials essentials;

    public Commandback(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void backSelf(final CommandSender commandSender) {
        essentials.recordCommand("back");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        if (commandSender instanceof Player player) {
            teleportBack(sender, essentials.getUser(player));
        } else {
            essentials.showError(sender, new NotEnoughArgumentsException(), "back");
        }
    }

    @Executes
    void backTarget(final CommandSender commandSender, @BackPlayerSuggestions @StringArg(WORD) final String targetName) {
        essentials.recordCommand("back");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            if (commandSender instanceof Player player) {
                final User requester = essentials.getUser(player);
                if (!requester.isAuthorized("essentials.back.others")) {
                    teleportBack(sender, requester);
                    return;
                }
                final User target = essentials.matchUser(essentials.getServer(), requester, targetName, true, false);
                sender.sendTl("backOther", target.getName());
                teleportBack(sender, target);
            } else {
                final User target = essentials.matchUser(essentials.getServer(), null, targetName, true, false);
                sender.sendTl("backOther", target.getName());
                teleportBack(sender, target);
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "back");
        }
    }

    private void teleportBack(final CommandSource sender, final User user) {
        try {
            if (user.getLastLocation() == null) {
                throw new TranslatableException("noLocationFound");
            }

            final String lastWorldName = user.getLastLocation().getWorld().getName();
            User requester = null;
            if (sender.isPlayer()) {
                requester = essentials.getUser(sender.getPlayer());
                if (user.getWorld() != user.getLastLocation().getWorld() && essentials.getSettings().isWorldTeleportPermissions() && !user.isAuthorized("essentials.worlds." + lastWorldName)) {
                    throw new TranslatableException("noPerm", "essentials.worlds." + lastWorldName);
                }
                if (!requester.isAuthorized("essentials.back.into." + lastWorldName)) {
                    throw new TranslatableException("noPerm", "essentials.back.into." + lastWorldName);
                }
            }

            if (requester == null) {
                user.getAsyncTeleport().back(null, null, exceptionFuture(sender));
            } else if (!requester.equals(user)) {
                final Trade charge = new Trade("back", essentials);
                charge.isAffordableFor(requester);
                user.getAsyncTeleport().back(requester, charge, exceptionFuture(sender));
            } else {
                final Trade charge = new Trade("back", essentials);
                charge.isAffordableFor(user);
                user.getAsyncTeleport().back(charge, exceptionFuture(sender));
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "back");
        }
    }

    private CompletableFuture<Boolean> exceptionFuture(final CommandSource sender) {
        final CompletableFuture<Boolean> future = new CompletableFuture<>();
        future.exceptionally(exception -> {
            essentials.showError(sender, exception, "back");
            return false;
        });
        return future;
    }

    @CustomSuggestion
    public @interface BackPlayerSuggestions {
    }

    @BackPlayerSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        if (sender.hasPermission("essentials.back.others")) {
            for (final Player player : Bukkit.getOnlinePlayers()) {
                if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                    builder.suggest(player.getName());
                }
            }
        }
        return builder.buildFuture();
    }
}
