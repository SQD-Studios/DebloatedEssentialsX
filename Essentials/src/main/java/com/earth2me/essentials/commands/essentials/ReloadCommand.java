package com.earth2me.essentials.commands.essentials;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Executes;
import org.bukkit.command.CommandSender;

public class ReloadCommand {
    private final Essentials ess;

    public ReloadCommand(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    public void run(final CommandSender commandSender) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        ess.reload();
        sender.sendTl("essentialsReload", ess.getDescription().getVersion());
    }
}
