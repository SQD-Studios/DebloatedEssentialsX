package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Console;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.IUser;
import net.ess3.api.TranslatableException;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.BanList;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.logging.Level;

import static com.earth2me.essentials.I18n.tlLiteral;
import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("unban")
@Aliases({"pardon", "eunban", "epardon"})
@Permission("essentials.unban")
public class Commandunban {
    private final Essentials essentials;

    public Commandunban(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void unban(final CommandSender commandSender, @StringArg(WORD) final String playerName) {
        essentials.recordCommand("unban");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            final List<Player> matches = essentials.getServer().matchPlayer(playerName);
            final String name;
            if (!matches.isEmpty()) {
                name = matches.get(0).getName();
            } else {
                final OfflinePlayer player = essentials.getServer().getOfflinePlayer(playerName);
                name = player.getName();
                if (!player.isBanned()) {
                    throw new TranslatableException("playerNeverOnServer", playerName);
                }
            }

            essentials.getServer().getBanList(BanList.Type.NAME).pardon(name);
            final String senderDisplayName = commandSender instanceof Player player ? player.getDisplayName() : Console.displayName();
            essentials.getLogger().log(Level.INFO, essentials.getAdventureFacet().miniToLegacy(tlLiteral("playerUnbanned", senderDisplayName, name)));
            essentials.broadcastTl((IUser) null, "essentials.ban.notify", "playerUnbanned", senderDisplayName, name);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "unban");
        }
    }
}
