package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Console;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.IUser;
import com.earth2me.essentials.utils.FormatUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.BanList;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.logging.Level;

import static com.earth2me.essentials.I18n.tlLiteral;
import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("unbanip")
@Aliases({"eunbanip", "pardonip", "epardonip"})
@Permission("essentials.unbanip")
public class Commandunbanip {
    private final Essentials essentials;

    public Commandunbanip(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void unban(final CommandSender commandSender, @StringArg(WORD) final String target) {
        essentials.recordCommand("unbanip");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        String ipAddress;
        if (FormatUtil.validIP(target)) {
            ipAddress = target;
        } else {
            final List<Player> matches = essentials.getServer().matchPlayer(target);
            if (!matches.isEmpty()) {
                ipAddress = essentials.getUser(matches.get(0)).getLastLoginAddress();
            } else {
                ipAddress = target;
            }
        }

        if (ipAddress.isEmpty()) {
            essentials.showError(sender, new PlayerNotFoundException(), "unbanip");
            return;
        }

        essentials.getServer().getBanList(BanList.Type.IP).pardon(ipAddress);
        final String senderDisplayName = commandSender instanceof Player player ? player.getDisplayName() : Console.displayName();
        essentials.getLogger().log(Level.INFO, essentials.getAdventureFacet().miniToLegacy(tlLiteral("playerUnbanIpAddress", senderDisplayName, ipAddress)));

        essentials.broadcastTl((IUser) null, "essentials.banip.notify", "playerUnbanIpAddress", senderDisplayName, ipAddress);
    }
}
