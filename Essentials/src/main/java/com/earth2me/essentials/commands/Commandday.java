package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("day")
@Aliases("eday")
@Permission("essentials.time")
public class Commandday {
    private final Essentials essentials;

    public Commandday(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        Commandtime.execute(essentials, sender, null, "day", "day");
    }

    @Executes
    void run(final CommandSender sender, @Commandtime.TimeSuggestions @StringArg(GREEDY) final String arguments) {
        Commandtime.execute(essentials, sender, arguments, null, "day");
    }
}