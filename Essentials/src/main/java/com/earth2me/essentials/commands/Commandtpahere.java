package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import net.ess3.api.events.TPARequestEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("tpahere")
@Aliases("etpahere")
@Permission("essentials.tpahere")
public class Commandtpahere {
    private final Essentials essentials;

    public Commandtpahere(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void requestTeleportHere(final @Executor Player player, @TpaHereTargetSuggestions @StringArg(WORD) final String targetName) {
        essentials.recordCommand("tpahere");
        final User user = essentials.getUser(player);
        final CommandSource sender = new CommandSource(essentials, player);
        try {
            final User target = essentials.matchUser(essentials.getServer(), user, targetName, user.canInteractVanished(), false);
            requestTeleportHere(sender, user, target);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "tpahere");
        }
    }

    private void requestTeleportHere(final CommandSource sender, final User user, final User target) throws Exception {
        if (user.getName().equalsIgnoreCase(target.getName())) {
            throw new NotEnoughArgumentsException();
        }
        if (!target.isAuthorized("essentials.tpaccept")) {
            throw new TranslatableException("teleportNoAcceptPermission", target.getDisplayName());
        }
        if (!target.isTeleportEnabled()) {
            throw new TranslatableException("teleportDisabled", target.getDisplayName());
        }
        if (user.getWorld() != target.getWorld() && essentials.getSettings().isWorldTeleportPermissions() && !user.isAuthorized("essentials.worlds." + user.getWorld().getName())) {
            throw new TranslatableException("noPerm", "essentials.worlds." + user.getWorld().getName());
        }

        if (target.hasOutstandingTpaRequest(user.getName(), true)) {
            throw new TranslatableException("requestSentAlready", target.getDisplayName());
        }

        if (!target.isIgnoredPlayer(user)) {
            final TPARequestEvent tpaEvent = new TPARequestEvent(user.getSource(), target, true);
            essentials.getServer().getPluginManager().callEvent(tpaEvent);
            if (tpaEvent.isCancelled()) {
                throw new TranslatableException("teleportRequestCancelled", target.getDisplayName());
            }
            target.requestTeleport(user, true);
            target.sendTl("teleportHereRequest", user.getDisplayName());
            target.sendTl("typeTpaccept");
            target.sendTl("typeTpdeny");
            if (essentials.getSettings().getTpaAcceptCancellation() != 0) {
                target.sendTl("teleportRequestTimeoutInfo", essentials.getSettings().getTpaAcceptCancellation());
            }
        }
        user.sendTl("requestSent", target.getDisplayName());
        user.sendTl("typeTpacancel");
    }

    @CustomSuggestion
    public @interface TpaHereTargetSuggestions {
    }

    @TpaHereTargetSuggestions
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
