package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.IUser;
import com.earth2me.essentials.User;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import net.essentialsx.api.v2.events.TeleportRequestResponseEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("tpdeny")
@Aliases({"etpdeny", "tpno", "etpno"})
@Permission("essentials.tpdeny")
public class Commandtpdeny {
    private final Essentials essentials;

    public Commandtpdeny(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void denyNext(final @Executor Player player) {
        essentials.recordCommand("tpdeny");
        deny(player, null);
    }

    @Executes
    void denyRequest(final @Executor Player player, @PendingRequestSuggestions @StringArg(WORD) final String requesterName) {
        essentials.recordCommand("tpdeny");
        deny(player, requesterName);
    }

    private void deny(final Player player, final String requesterName) {
        final CommandSource sender = new CommandSource(essentials, player);
        try {
            final User user = essentials.getUser(player);
            if (!user.hasPendingTpaRequests(false, false)) {
                throw new TranslatableException("noPendingRequest");
            }

            if (requesterName != null && (requesterName.equals("*") || requesterName.equalsIgnoreCase("all"))) {
                denyAllRequests(user);
                return;
            }

            final IUser.TpaRequest request;
            if (requesterName == null) {
                request = user.getNextTpaRequest(false, true, false);
            } else {
                final User requester = getRequester(player, requesterName);
                request = user.getOutstandingTpaRequest(requester.getName(), false);
            }

            if (request == null) {
                throw new TranslatableException("noPendingRequest");
            }
            final User requester = essentials.getUser(request.getRequesterUuid());
            if (requester == null || !requester.getBase().isOnline()) {
                throw new TranslatableException("noPendingRequest");
            }
            if (sendEvent(user, requester, request)) {
                return;
            }

            user.sendTl("requestDenied");
            requester.sendTl("requestDeniedFrom", user.getDisplayName());
            user.removeTpaRequest(request.getName());
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "tpdeny");
        }
    }

    private User getRequester(final Player sender, final String requesterName) throws PlayerNotFoundException {
        final List<Player> matches = essentials.getServer().matchPlayer(requesterName);
        for (final Player requester : matches) {
            if (sender.canSee(requester)) {
                return essentials.getUser(requester);
            }
        }
        throw new PlayerNotFoundException();
    }

    private void denyAllRequests(final User user) {
        IUser.TpaRequest request;
        int count = 0;
        while ((request = user.getNextTpaRequest(false, true, false)) != null) {
            final User requester = essentials.getUser(request.getRequesterUuid());
            if (sendEvent(user, requester, request)) {
                continue;
            }
            if (requester != null && requester.getBase().isOnline()) {
                requester.sendTl("requestDeniedFrom", user.getDisplayName());
            }
            user.removeTpaRequest(request.getName());
            count++;
        }
        user.sendTl("requestDeniedAll", count);
    }

    private boolean sendEvent(final User user, final User requester, final IUser.TpaRequest request) {
        final TeleportRequestResponseEvent event = new TeleportRequestResponseEvent(user, requester, request, false);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled() && essentials.getSettings().isDebug()) {
            essentials.getLogger().info("TPA deny cancelled by API for " + user.getName() + " (requested by " + requester.getName() + ")");
        }
        return event.isCancelled();
    }

    @CustomSuggestion
    public @interface PendingRequestSuggestions {
    }

    @PendingRequestSuggestions
    public static CompletableFuture<Suggestions> suggestPendingRequests(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Player player = (Player) context.getSource().getSender();
        final Essentials essentials = (Essentials) Bukkit.getPluginManager().getPlugin("Essentials");
        if (essentials == null) {
            return builder.buildFuture();
        }
        final User user = essentials.getUser(player);
        for (final String requester : user.getPendingTpaKeys()) {
            builder.suggest(requester);
        }
        builder.suggest("*");
        return builder.buildFuture();
    }
}
