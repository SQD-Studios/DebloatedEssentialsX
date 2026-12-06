package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("unmute")
@Aliases("eunmute")
@Permission("essentials.mute")
public class Commandunmute {
    private final Essentials essentials;

    public Commandunmute(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        Commandmute.execute(essentials, sender, "", true, "unmute");
    }

    @Executes
    void run(final CommandSender sender, @Commandmute.MuteSuggestions @StringArg(GREEDY) final String arguments) {
        Commandmute.execute(essentials, sender, arguments, true, "unmute");
    }
}