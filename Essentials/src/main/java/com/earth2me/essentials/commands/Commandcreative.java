package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("creative")
@Aliases({"ecreative", "eecreative", "creativemode", "ecreativemode", "gmc", "egmc"})
@Permission("essentials.gamemode")
public class Commandcreative {
    private final Essentials essentials;

    public Commandcreative(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        Commandgamemode.execute(essentials, sender, "", GameMode.CREATIVE, true);
    }

    @Executes
    void run(final CommandSender sender, @Commandgamemode.GamemodeSuggestions @StringArg(GREEDY) final String arguments) {
        Commandgamemode.execute(essentials, sender, arguments, GameMode.CREATIVE, true);
    }
}