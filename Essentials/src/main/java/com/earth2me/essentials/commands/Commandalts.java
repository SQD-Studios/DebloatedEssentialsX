package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("alts")
@Aliases("ealts")
@Permission("essentials.seen")
public class Commandalts {
    private final Essentials essentials;

    public Commandalts(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender commandSender, @Commandseen.SeenPlayerSuggestions @StringArg(WORD) final String targetName) {
        new Commandseen(essentials).execute(commandSender, targetName, "alts");
    }

    @Executes
    void runWithoutTarget(final CommandSender commandSender) {
        essentials.recordCommand("alts");
        essentials.showError(new CommandSource(essentials, commandSender), new NotEnoughArgumentsException(), "alts");
    }
}
