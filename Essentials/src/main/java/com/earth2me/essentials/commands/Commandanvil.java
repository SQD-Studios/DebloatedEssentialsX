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

@Command("anvil")
@Aliases("eanvil")
@Permission("essentials.anvil")
public class Commandanvil {
    private final Essentials essentials;

    public Commandanvil(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender, @Executor final Player player) {
        essentials.recordCommand("anvil");
        final ContainerProvider containerProvider = essentials.provider(ContainerProvider.class);

        if (containerProvider == null) {
            essentials.getUser(player).sendTl("unsupportedBrand");
            return;
        }

        containerProvider.openAnvil(player);
    }
}
