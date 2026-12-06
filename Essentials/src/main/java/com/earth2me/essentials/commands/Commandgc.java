package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.utils.DateUtil;
import com.earth2me.essentials.utils.NumberUtil;
import net.ess3.provider.TileEntityProvider;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.permission.Permission;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.command.CommandSender;

import java.lang.management.ManagementFactory;
import java.util.List;
import java.util.logging.Level;

@Command("gc")
@Aliases({"lag", "elag", "egc", "mem", "emem", "memory", "ememory", "uptime", "euptime", "tps", "etps", "entities", "eentities"})
@Permission("essentials.gc")
public class Commandgc {
    private final Essentials essentials;

    public Commandgc(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender commandSender) {
        essentials.recordCommand("gc");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        final double tps = essentials.getTimer().getAverageTPS();
        final ChatColor color;
        if (tps >= 18.0) {
            color = ChatColor.GREEN;
        } else if (tps >= 15.0) {
            color = ChatColor.YELLOW;
        } else {
            color = ChatColor.RED;
        }

        sender.sendTl("uptime", DateUtil.formatDateDiff(ManagementFactory.getRuntimeMXBean().getStartTime()));
        sender.sendTl("tps", "" + color + NumberUtil.formatDouble(tps));
        sender.sendTl("gcmax", Runtime.getRuntime().maxMemory() / 1024 / 1024);
        sender.sendTl("gctotal", Runtime.getRuntime().totalMemory() / 1024 / 1024);
        sender.sendTl("gcfree", Runtime.getRuntime().freeMemory() / 1024 / 1024);

        final List<World> worlds = essentials.getServer().getWorlds();
        final TileEntityProvider tileEntityProvider = essentials.provider(TileEntityProvider.class);
        for (final World world : worlds) {
            String worldType = "World";
            switch (world.getEnvironment()) {
                case NETHER:
                    worldType = "Nether";
                    break;
                case THE_END:
                    worldType = "The End";
                    break;
            }

            int tileEntities = 0;

            try {
                for (final Chunk chunk : world.getLoadedChunks()) {
                    tileEntities += tileEntityProvider.getTileEntities(chunk).length;
                }
            } catch (final ClassCastException exception) {
                essentials.getLogger().log(Level.SEVERE, "Corrupted chunk data on world " + world, exception);
            }

            sender.sendTl("gcWorld", worldType, world.getName(), world.getLoadedChunks().length, world.getEntities().size(), tileEntities);
        }
    }
}
