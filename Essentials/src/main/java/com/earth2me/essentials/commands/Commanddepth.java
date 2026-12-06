package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@Command("depth")
@Permission("essentials.depth")
public class Commanddepth {
    private final Essentials essentials;

    public Commanddepth(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender, @Executor final Player player) {
        essentials.recordCommand("depth");
        final User user = essentials.getUser(player);
        final int depth = user.getLocation().getBlockY() - user.getWorld().getSeaLevel();
        if (depth > 0) {
            user.sendTl("depthAboveSea", depth);
        } else if (depth < 0) {
            user.sendTl("depthBelowSea", -depth);
        } else {
            user.sendTl("depth");
        }
    }
}
