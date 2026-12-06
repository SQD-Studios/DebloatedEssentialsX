package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.events.TPARequestEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("tpaall")
@Aliases("etpaall")
@Permission("essentials.tpaall")
public class Commandtpaall {
    private final Essentials essentials;

    public Commandtpaall(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void teleportSelf(final CommandSender commandSender) {
        essentials.recordCommand("tpaall");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        if (commandSender instanceof Player player) {
            teleportAllTo(sender, essentials.getUser(player));
        } else {
            essentials.showError(sender, new NotEnoughArgumentsException(), "tpaall");
        }
    }

    @Executes
    void teleportTarget(final CommandSender commandSender, @TpaAllTargetSuggestions @StringArg(WORD) final String targetName) {
        essentials.recordCommand("tpaall");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            final User sourceUser = commandSender instanceof Player player ? essentials.getUser(player) : null;
            final User target = essentials.matchUser(essentials.getServer(), sourceUser, targetName, sourceUser == null || sourceUser.canInteractVanished(), false);
            teleportAllTo(sender, target);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "tpaall");
        }
    }

    private void teleportAllTo(final CommandSource sender, final User target) {
        sender.sendTl("teleportAAll");
        for (final User player : essentials.getOnlineUsers()) {
            if (target == player) {
                continue;
            }
            if (!player.isTeleportEnabled()) {
                continue;
            }
            if (sender.getSender().equals(target.getBase()) && target.getWorld() != player.getWorld() && essentials.getSettings().isWorldTeleportPermissions() && !target.isAuthorized("essentials.worlds." + target.getWorld().getName())) {
                continue;
            }

            try {
                final TPARequestEvent tpaEvent = new TPARequestEvent(sender, player, true);
                essentials.getServer().getPluginManager().callEvent(tpaEvent);
                if (tpaEvent.isCancelled()) {
                    sender.sendTl("teleportRequestCancelled", player.getDisplayName());
                    continue;
                }
                player.requestTeleport(target, true);
                player.sendTl("teleportHereRequest", target.getDisplayName());
                player.sendTl("typeTpaccept");
                if (essentials.getSettings().getTpaAcceptCancellation() != 0) {
                    player.sendTl("teleportRequestTimeoutInfo", essentials.getSettings().getTpaAcceptCancellation());
                }
            } catch (final Exception exception) {
                essentials.showError(sender, exception, "tpaall");
            }
        }
    }

    @CustomSuggestion
    public @interface TpaAllTargetSuggestions {
    }

    @TpaAllTargetSuggestions
    public static CompletableFuture<Suggestions> suggestTargets(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }
}
