package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.ess3.api.TranslatableException;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("tpoffline")
@Aliases({"otp", "offlinetp", "tpoff", "etpoffline"})
@Permission("essentials.tpoffline")
public class Commandtpoffline {
    private final Essentials essentials;

    public Commandtpoffline(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        execute(player, null);
    }

    @Executes
    void run(final @Executor Player player, @StringArg(WORD) final String targetName) {
        execute(player, targetName);
    }

    private void execute(final Player player, final String targetName) {
        essentials.recordCommand("tpoffline");
        final CommandSource source = new CommandSource(essentials, player);
        try {
            if (targetName == null) {
                throw new NotEnoughArgumentsException();
            }

            final User user = essentials.getUser(player);
            final User target = essentials.matchUser(essentials.getServer(), user, targetName, true, true);
            final Location logout = target.getLogoutLocation();
            if (logout == null) {
                user.sendTl("teleportOfflineUnknown", target.getDisplayName());
                return;
            }

            if (user.getWorld() != logout.getWorld() && essentials.getSettings().isWorldTeleportPermissions() && !user.isAuthorized("essentials.worlds." + logout.getWorld().getName())) {
                throw new TranslatableException("noPerm", "essentials.worlds." + logout.getWorld().getName());
            }

            user.sendTl("teleporting", logout.getWorld().getName(), logout.getBlockX(), logout.getBlockY(), logout.getBlockZ());
            final CompletableFuture<Boolean> exceptionFuture = new CompletableFuture<>();
            exceptionFuture.exceptionally(exception -> {
                essentials.showError(source, exception, "tpoffline");
                return false;
            });
            user.getAsyncTeleport().now(logout, false, PlayerTeleportEvent.TeleportCause.COMMAND, exceptionFuture);
        } catch (final Exception exception) {
            essentials.showError(source, exception, "tpoffline");
        }
    }
}

