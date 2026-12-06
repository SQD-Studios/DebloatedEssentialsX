package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.permission.Permission;
import net.strokkur.commands.paper.Executor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@Command("compass")
@Aliases({"ecompass", "direction", "edirection"})
@Permission("essentials.compass")
public class Commandcompass {
    private final Essentials essentials;

    public Commandcompass(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender, @Executor final Player player) {
        essentials.recordCommand("compass");
        final User user = essentials.getUser(player);
        final int bearing = (int) (user.getLocation().getYaw() + 180 + 360) % 360;
        final String dir;
        if (bearing < 23) {
            dir = user.playerTl("north");
        } else if (bearing < 68) {
            dir = user.playerTl("northEast");
        } else if (bearing < 113) {
            dir = user.playerTl("east");
        } else if (bearing < 158) {
            dir = user.playerTl("southEast");
        } else if (bearing < 203) {
            dir = user.playerTl("south");
        } else if (bearing < 248) {
            dir = user.playerTl("southWest");
        } else if (bearing < 293) {
            dir = user.playerTl("west");
        } else if (bearing < 338) {
            dir = user.playerTl("northWest");
        } else {
            dir = user.playerTl("north");
        }
        user.sendTl("compassBearing", dir, bearing);
    }
}
