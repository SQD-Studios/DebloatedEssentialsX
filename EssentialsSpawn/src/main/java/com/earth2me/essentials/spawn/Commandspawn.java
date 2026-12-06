package com.earth2me.essentials.spawn;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Console;
import com.earth2me.essentials.Trade;
import com.earth2me.essentials.User;
import net.ess3.api.IEssentials;
import net.essentialsx.api.v2.events.UserTeleportSpawnEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import java.util.concurrent.CompletableFuture;

@Command("spawn")
@Aliases("espawn")
@Permission("essentials.spawn")
public class Commandspawn {
    private final EssentialsSpawn plugin;

    public Commandspawn(final EssentialsSpawn plugin) {
        this.plugin = plugin;
    }

    @Executes
    void spawn(final CommandSender sender, @Executor final Player player) {
        final IEssentials ess = plugin.getEssentials();
        final User user = ess.getUser(player);
        plugin.markCommand("spawn");
        final Trade charge = new Trade("spawn", ess);
        try {
            charge.isAffordableFor(user);
            respawn(ess, user.getSource(), user, user, charge, new CompletableFuture<>());
        } catch (final Exception exception) {
            ess.showError(new CommandSource((Essentials) ess, sender), exception, "spawn");
        }
    }

    @Executes
    void spawnOther(final CommandSender sender, final Player target) {
        final IEssentials ess = plugin.getEssentials();
        plugin.markCommand("spawn");
        if (sender instanceof Player) {
            final User owner = ess.getUser(sender);
            if (!owner.isAuthorized("essentials.spawn.others")) {
                final Trade charge = new Trade("spawn", ess);
                try {
                    charge.isAffordableFor(owner);
                    respawn(ess, owner.getSource(), owner, owner, charge, new CompletableFuture<>());
                } catch (final Exception exception) {
                    ess.showError(new CommandSource((Essentials) ess, sender), exception, "spawn");
                }
                return;
            }
            final User otherUser = ess.getUser(target);
            final Trade charge = new Trade("spawn", ess);
            final CompletableFuture<Boolean> future = new CompletableFuture<>();
            future.thenAccept(success -> {
                if (success && !otherUser.equals(owner)) {
                    otherUser.sendTl("teleportAtoB", owner.getDisplayName(), "spawn");
                }
            });
            try {
                charge.isAffordableFor(owner);
                respawn(ess, owner.getSource(), owner, otherUser, charge, future);
            } catch (final Exception exception) {
                ess.showError(new CommandSource((Essentials) ess, sender), exception, "spawn");
            }
            return;
        }

        final User user = ess.getUser(target);
        final CommandSource source = new CommandSource((Essentials) ess, sender);
        final CompletableFuture<Boolean> future = new CompletableFuture<>();
        future.thenAccept(success -> {
            if (success) {
                user.sendTl("teleportAtoB", Console.displayName(), "spawn");
            }
        });
        try {
            respawn(ess, source, null, user, null, future);
        } catch (final Exception exception) {
            ess.showError(source, exception, "spawn");
        }
    }

    private void respawn(final IEssentials ess, final CommandSource sender, final User teleportOwner, final User teleportee, final Trade charge, final CompletableFuture<Boolean> future) throws Exception {
        final Location spawn = plugin.getSpawnStorage().getSpawn(teleportee.getGroup());
        if (spawn == null) {
            return;
        }
        future.exceptionally(e -> {
            ess.showError(sender, e, "spawn");
            return false;
        });
        final UserTeleportSpawnEvent spawnEvent = new UserTeleportSpawnEvent(teleportee, teleportOwner, teleportee.getGroup(), spawn);
        ess.getServer().getPluginManager().callEvent(spawnEvent);
        if (spawnEvent.isCancelled()) {
            return;
        }
        if (teleportOwner == null) {
            teleportee.getAsyncTeleport().now(spawn, false, TeleportCause.COMMAND, future);
        } else {
            teleportOwner.getAsyncTeleport().teleportPlayer(teleportee, spawn, charge, TeleportCause.COMMAND, future);
        }
        future.thenAccept(success -> {
            if (success) {
                sender.sendTl("teleporting", spawn.getWorld().getName(), spawn.getBlockX(), spawn.getBlockY(), spawn.getBlockZ());
            }
        });

    }
}
