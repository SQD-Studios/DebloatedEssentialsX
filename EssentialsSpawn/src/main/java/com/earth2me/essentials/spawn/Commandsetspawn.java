package com.earth2me.essentials.spawn;

import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.entity.Player;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("setspawn")
@Aliases("esetspawn")
@Permission("essentials.setspawn")
public class Commandsetspawn {
    private final EssentialsSpawn plugin;

    public Commandsetspawn(final EssentialsSpawn plugin) {
        this.plugin = plugin;
    }

    @Executes
    void setSpawn(final @Executor Player player) {
        setSpawn(player, "default");
    }

    @Executes
    void setSpawn(final @Executor Player player, @StringArg(GREEDY) final String group) {
        plugin.markCommand("setspawn");
        plugin.getSpawnStorage().setSpawn(player.getLocation(), group);
        plugin.getEssentials().getUser(player).sendTl("spawnSet", group);
    }
}
