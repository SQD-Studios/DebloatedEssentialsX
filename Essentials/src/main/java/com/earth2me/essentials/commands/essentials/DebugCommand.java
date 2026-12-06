package com.earth2me.essentials.commands.essentials;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;

import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import org.bukkit.command.CommandSender;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

public class DebugCommand {
    private final Essentials ess;

    public DebugCommand(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    public void run(final CommandSender commandSender) {
        run(commandSender, "");
    }

    @Executes
    public void run(final CommandSender commandSender, @StringArg(GREEDY) final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
        final boolean newDebugState;

        if (args.length > 0) {
            if (args[0].equalsIgnoreCase("on") || args[0].equalsIgnoreCase("true")) {
                newDebugState = true;
            } else if (args[0].equalsIgnoreCase("off") || args[0].equalsIgnoreCase("false")) {
                newDebugState = false;
            } else {
                newDebugState = !ess.getSettings().isDebug();
            }
        } else {
            newDebugState = !ess.getSettings().isDebug();
        }

        ess.getSettings().setDebug(newDebugState);
        sender.sendMessage("Essentials " + ess.getDescription().getVersion() + " debug mode " + (ess.getSettings().isDebug() ? "enabled" : "disabled"));
    }

}
