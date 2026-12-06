package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Trade;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.LocationUtil;
import net.ess3.provider.WorldInfoProvider;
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

@Command("top")
@Aliases({"etop"})
@Permission("essentials.top")
public class Commandtop {
    private final Essentials essentials;

    public Commandtop(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender, @Executor final Player player) {
        try {
            essentials.recordCommand("top");
            final User user = essentials.getUser(player);
            final int topX = user.getLocation().getBlockX();
            final int topZ = user.getLocation().getBlockZ();
            final float pitch = user.getLocation().getPitch();
            final float yaw = user.getLocation().getYaw();
            final Location unsafe = new Location(user.getWorld(), topX, essentials.provider(WorldInfoProvider.class).getMaxHeight(user.getWorld()), topZ, yaw, pitch);
            final Location safe = LocationUtil.getSafeDestination(essentials, unsafe);
            final CompletableFuture<Boolean> future = new CompletableFuture<>();
            future.exceptionally(e -> {
                essentials.showError(new CommandSource(essentials, sender), e, "top");
                return false;
            });
            future.thenAccept(success -> {
                if (success) {
                    user.sendTl("teleportTop", safe.getWorld().getName(), safe.getBlockX(), safe.getBlockY(), safe.getBlockZ());
                }
            });
            user.getAsyncTeleport().teleport(safe, new Trade("top", essentials), TeleportCause.COMMAND, future);
        } catch (final Exception e) {
            essentials.showError(new CommandSource(essentials, sender), e, "top");
        }
    }
}
