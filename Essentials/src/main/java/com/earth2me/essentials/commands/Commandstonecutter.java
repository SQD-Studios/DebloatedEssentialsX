package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import net.ess3.provider.ContainerProvider;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@Command("stonecutter")
@Aliases({"estonecutter"})
@Permission("essentials.stonecutter")
public class Commandstonecutter {
    private final Essentials essentials;

    public Commandstonecutter(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender, @Executor final Player player) {
        essentials.recordCommand("stonecutter");
        final ContainerProvider containerProvider = essentials.provider(ContainerProvider.class);

        if (containerProvider == null) {
            essentials.getUser(player).sendTl("unsupportedBrand");
            return;
        }

        containerProvider.openStonecutter(player);
    }
}
