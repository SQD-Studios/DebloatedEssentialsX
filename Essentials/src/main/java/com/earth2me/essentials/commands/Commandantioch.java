package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.LocationUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

// This command has a in theme message that only shows if you supply a parameter #EasterEgg
@Command("antioch")
@Aliases({"eantioch", "grenade", "egrenade", "tnt", "etnt"})
@Permission("essentials.antioch")
public class Commandantioch {
    private final Essentials essentials;

    public Commandantioch(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        runAntioch(player, null);
    }

    @Executes
    void runWithMessage(final @Executor Player player, @StringArg(GREEDY) final String message) {
        runAntioch(player, message);
    }

    private void runAntioch(final Player player, final String message) {
        essentials.recordCommand("antioch");
        final User user = essentials.getUser(player);
        if (message != null) {
            essentials.broadcastMessage(user, "...lobbest thou thy Holy Hand Grenade of Antioch towards thy foe,");
            essentials.broadcastMessage(user, "who being naughty in My sight, shall snuff it.");
        }
        try {
            final Location loc = LocationUtil.getTarget(user.getBase());
            loc.getWorld().spawn(loc, TNTPrimed.class);
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "antioch");
        }
    }
}
