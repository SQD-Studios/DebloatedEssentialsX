package com.earth2me.essentials.commands;

import com.earth2me.essentials.ChargeException;
import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Trade;
import com.earth2me.essentials.User;
import net.ess3.api.TranslatableException;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;

@Command("break")
@Aliases("ebreak")
@Permission("essentials.break")
public class Commandbreak {
    private final Essentials essentials;

    public Commandbreak(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender, @Executor final Player player) {
        essentials.recordCommand("break");
        final User user = essentials.getUser(player);
        final Trade charge = new Trade("break", essentials);
        try {
            charge.isAffordableFor(user);
            final Block block = user.getTargetBlock(20);
            if (block.getType() == Material.AIR) {
                return;
            }
            if (block.getType() == Material.BEDROCK && !user.isAuthorized("essentials.break.bedrock")) {
                essentials.showError(new CommandSource(essentials, sender), new TranslatableException("noBreakBedrock"), "break");
                return;
            }
            final BlockBreakEvent event = new BlockBreakEvent(block, user.getBase());
            essentials.getServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                return;
            }
            block.setType(Material.AIR);
            charge.charge(user);
        } catch (final ChargeException exception) {
            essentials.showError(new CommandSource(essentials, sender), exception, "break");
        }
    }
}
