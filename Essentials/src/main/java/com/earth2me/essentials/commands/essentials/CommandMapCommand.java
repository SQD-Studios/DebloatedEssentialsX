package com.earth2me.essentials.commands.essentials;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;

import java.util.Map;
import net.strokkur.commands.Executes;
import org.bukkit.command.CommandSender;

public class CommandMapCommand {
    private final Essentials ess;

    public CommandMapCommand(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    public void run(final CommandSender commandSender) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        if (ess.getAlternativeCommandsHandler().disabledCommands().size() == 0) {
            sender.sendTl("blockListEmpty");
            return;
        }

        sender.sendTl("blockList");
        for (final Map.Entry<String, String> entry : ess.getAlternativeCommandsHandler().disabledCommands().entrySet()) {
            sender.sendMessage(entry.getKey() + " => " + entry.getValue());
        }
    }
}
