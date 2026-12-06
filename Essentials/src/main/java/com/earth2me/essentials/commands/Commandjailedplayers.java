package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.utils.StringUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.stream.Collectors;

@Command("jailedplayers")
@Aliases({"ejailedplayers", "ejailed", "ejp"})
@Permission("essentials.jailedplayers")
public class Commandjailedplayers {
    private final Essentials essentials;

    public Commandjailedplayers(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender commandSender) {
        essentials.recordCommand("jailedplayers");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        if (essentials.getJailedPlayers() != null && !essentials.getJailedPlayers().isEmpty()) {
            sender.sendTl("jailedPlayersList", StringUtil.joinList(", ", essentials.getJailedPlayers().stream().map(Player::getName).collect(Collectors.toList())));
        } else {
            sender.sendTl("jailedPlayersEmpty");
        }
    }
}
