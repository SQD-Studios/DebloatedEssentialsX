package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("walkspeed")
@Aliases({"ewalkspeed", "wspeed", "ewspeed"})
@Permission("essentials.speed")
public class Commandwalkspeed {
    private final Essentials essentials;

    public Commandwalkspeed(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        Commandspeed.execute(essentials, sender, "", false);
    }

    @Executes
    void run(final CommandSender sender, @Commandspeed.SpeedSuggestions @StringArg(GREEDY) final String arguments) {
        Commandspeed.execute(essentials, sender, arguments, false);
    }
}