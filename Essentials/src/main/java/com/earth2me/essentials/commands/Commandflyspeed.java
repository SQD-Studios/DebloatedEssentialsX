package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("flyspeed")
@Aliases({"eflyspeed", "fspeed", "efspeed"})
@Permission("essentials.speed")
public class Commandflyspeed {
    private final Essentials essentials;

    public Commandflyspeed(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        Commandspeed.execute(essentials, sender, "", true);
    }

    @Executes
    void run(final CommandSender sender, @Commandspeed.SpeedSuggestions @StringArg(GREEDY) final String arguments) {
        Commandspeed.execute(essentials, sender, arguments, true);
    }
}