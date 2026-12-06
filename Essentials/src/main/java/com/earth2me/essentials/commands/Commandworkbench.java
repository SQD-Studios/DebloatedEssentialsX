package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@Command("workbench")
@Aliases({"craft", "ecraft", "wb", "ewb", "wbench", "ewbench", "eworkbench"})
@Permission("essentials.workbench")
public class Commandworkbench {
    private final Essentials essentials;

    public Commandworkbench(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender, @Executor final Player player) {
        essentials.recordCommand("workbench");
        player.openWorkbench(null, true);
    }
}
