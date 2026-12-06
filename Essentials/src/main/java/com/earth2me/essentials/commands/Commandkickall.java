package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.utils.FormatUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static com.earth2me.essentials.I18n.tlLiteral;
import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("kickall")
@Aliases("ekickall")
@Permission("essentials.kickall")
public class Commandkickall {
    private final Essentials essentials;

    public Commandkickall(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender commandSender) {
        kickAll(commandSender, essentials.getAdventureFacet().miniToLegacy(tlLiteral("kickDefault")));
    }

    @Executes
    void runWithReason(final CommandSender commandSender, @StringArg(GREEDY) final String reason) {
        kickAll(commandSender, reason);
    }

    private void kickAll(final CommandSender commandSender, final String reason) {
        final CommandSource sender = new CommandSource(essentials, commandSender);
        String kickReason = reason;
        kickReason = FormatUtil.replaceFormat(kickReason.replace("\\n", "\n").replace("|", "\n"));

        for (final Player onlinePlayer : essentials.getOnlinePlayers()) {
            if (!sender.isPlayer() || !onlinePlayer.getName().equalsIgnoreCase(sender.getPlayer().getName())) {
                if (!essentials.getUser(onlinePlayer).isAuthorized("essentials.kickall.exempt")) {
                    onlinePlayer.kickPlayer(kickReason);
                }
            }
        }
        sender.sendTl("kickedAll");
    }
}
