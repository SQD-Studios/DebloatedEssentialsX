package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("night")
@Aliases("enight")
@Permission("essentials.time")
public class Commandnight {
    private final Essentials essentials;

    public Commandnight(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        Commandtime.execute(essentials, sender, null, "night", "night");
    }

    @Executes
    void run(final CommandSender sender, @Commandtime.TimeSuggestions @StringArg(GREEDY) final String arguments) {
        Commandtime.execute(essentials, sender, arguments, null, "night");
    }
}