package com.earth2me.essentials.commands;

import com.earth2me.essentials.AsyncTeleport;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.IUser;
import com.earth2me.essentials.Trade;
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
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("tpaccept")
@Aliases({"etpaccept", "tpyes", "etpyes"})
@Permission("essentials.tpaccept")
public class Commandtpaccept {
    private final Essentials essentials;

    public Commandtpaccept(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        accept(player, null);
    }

    @Executes
    void run(final @Executor Player player, @RequestSuggestions @StringArg(WORD) final String requesterName) {
        accept(player, requesterName);
    }

    private void accept(final Player player, final String requesterName) {
        essentials.recordCommand("tpaccept");
        final User user = essentials.getUser(player);
        try {
            final boolean acceptAll = requesterName != null && (requesterName.equals("*") || requesterName.equalsIgnoreCase("all"));
            if (!user.hasPendingTpaRequests(true, acceptAll)) {
                throw new TranslatableException("noPendingRequest");
            }

            if (requesterName != null) {
                if (acceptAll) {
                    acceptAllRequests(user);
                    return;
                }
                final User requester = essentials.matchUser(essentials.getServer(), user, requesterName, user.canInteractVanished(), false);
                user.sendTl("requestAccepted");
                handleTeleport(user, user.getOutstandingTpaRequest(requester.getName(), true));
                return;
            }

            user.sendTl("requestAccepted");
            handleTeleport(user, user.getNextTpaRequest(true, false, false));
        } catch (final Exception exception) {
            essentials.showError(user.getSource(), exception, "tpaccept");
        }
    }

    private void acceptAllRequests(final User user) {
        IUser.TpaRequest request;
        int count = 0;
        while ((request = user.getNextTpaRequest(true, true, true)) != null) {
            try {
                handleTeleport(user, request);
                count++;
            } catch (final Exception exception) {
                essentials.showError(user.getSource(), exception, "tpaccept");
            } finally {
                user.removeTpaRequest(request.getName());
            }
        }
        user.sendTl("requestAcceptedAll", count);
    }

    @CustomSuggestion
    public @interface RequestSuggestions {
    }

    @RequestSuggestions
    public static CompletableFuture<Suggestions> suggestRequests(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        if (sender instanceof Player player) {
            essentials.getUser(player).getPendingTpaKeys().forEach(builder::suggest);
        }
        builder.suggest("*");
        return builder.buildFuture();
    }

    private void handleTeleport(final User user, final IUser.TpaRequest request) throws Exception {
        if (request == null) {
            throw new TranslatableException("noPendingRequest");
        }
        final User requester = essentials.getUser(request.getRequesterUuid());

        if (!requester.getBase().isOnline()) {
            user.removeTpaRequest(request.getName());
            throw new TranslatableException("noPendingRequest");
        }

        if (request.isHere() && ((!requester.isAuthorized("essentials.tpahere") && !requester.isAuthorized("essentials.tpaall")) || (user.getWorld() != requester.getWorld() && essentials.getSettings().isWorldTeleportPermissions() && !user.isAuthorized("essentials.worlds." + user.getWorld().getName())))) {
            throw new TranslatableException("noPendingRequest");
        }

        if (!request.isHere() && (!requester.isAuthorized("essentials.tpa") || (user.getWorld() != requester.getWorld() && essentials.getSettings().isWorldTeleportPermissions() && !user.isAuthorized("essentials.worlds." + requester.getWorld().getName())))) {
            throw new TranslatableException("noPendingRequest");
        }

        final TeleportRequestResponseEvent event = new TeleportRequestResponseEvent(user, requester, request, true);
        essentials.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            if (essentials.getSettings().isDebug()) {
                essentials.getLogger().info("TPA accept cancelled by API for " + user.getName() + " (requested by " + requester.getName() + ")");
            }
            return;
        }

        final Trade charge = new Trade("tpaccept", essentials);
        requester.sendTl("requestAcceptedFrom", user.getDisplayName());

        final CompletableFuture<Boolean> future = new CompletableFuture<>();
        future.exceptionally(exception -> {
            essentials.showError(requester.getSource(), exception, "tpaccept");
            return false;
        });
        future.exceptionally(e -> {
            user.sendTl("pendingTeleportCancelled");
            return false;
        });
        if (request.isHere()) {
            final Location loc = request.getLocation();
            final AsyncTeleport teleport = requester.getAsyncTeleport();
            teleport.setTpType(AsyncTeleport.TeleportType.TPA);
            future.thenAccept(success -> {
                if (success) {
                    requester.sendTl("teleporting", loc.getWorld().getName(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
                }
            });
            teleport.teleportPlayer(user, loc, charge, TeleportCause.COMMAND, future);
        } else {
            final AsyncTeleport teleport = requester.getAsyncTeleport();
            teleport.setTpType(AsyncTeleport.TeleportType.TPA);
            teleport.teleport(user.getBase(), charge, TeleportCause.COMMAND, future);
        }
        user.removeTpaRequest(request.getName());
    }
}
