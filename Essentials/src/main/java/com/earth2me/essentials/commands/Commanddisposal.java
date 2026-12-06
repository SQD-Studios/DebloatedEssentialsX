package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@Command("disposal")
@Aliases({"edisposal", "trash", "etrash"})
@Permission("essentials.disposal")
public class Commanddisposal {
    private final Essentials essentials;

    public Commanddisposal(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender, @Executor final Player player) {
        essentials.recordCommand("disposal");
        final User user = essentials.getUser(player);
        user.sendTl("openingDisposal");
        final String title = essentials.getAdventureFacet().miniToLegacy(user.playerTl("disposal"));
        player.openInventory(essentials.getServer().createInventory(player, 36, title));
    }
}
