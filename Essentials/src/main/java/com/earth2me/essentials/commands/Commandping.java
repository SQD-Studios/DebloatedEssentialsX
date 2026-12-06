package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.utils.FormatUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("ping")
@Aliases({"echo", "eecho", "eping", "pong", "epong"})
@Permission("essentials.ping")
public class Commandping {
    private final Essentials essentials;

    public Commandping(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        essentials.recordCommand("ping");
        new CommandSource(essentials, sender).sendTl("pong");
    }

    @Executes
    void echo(final CommandSender sender, @StringArg(GREEDY) final String message) {
        essentials.recordCommand("ping");
        sender.sendMessage(FormatUtil.replaceFormat(message));
    }
}
