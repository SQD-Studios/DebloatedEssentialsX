package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Console;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.messaging.IMessageRecipient;
import com.earth2me.essentials.utils.FormatUtil;
import net.ess3.api.IUser;
import net.essentialsx.api.v2.events.HelpopMessageSendEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

import static com.earth2me.essentials.I18n.tlLiteral;
import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("helpop")
@Aliases({"ac", "eac", "amsg", "eamsg", "ehelpop"})
@Permission("essentials.helpop")
public class Commandhelpop {
    private final Essentials essentials;

    public Commandhelpop(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        essentials.recordCommand("helpop");
        essentials.showError(new CommandSource(essentials, sender), new NotEnoughArgumentsException(), "helpop");
    }

    @Executes
    void run(final CommandSender sender, @StringArg(GREEDY) final String message) {
        essentials.recordCommand("helpop");
        final IMessageRecipient from;
        if (sender instanceof Player) {
            final User user = essentials.getUser((Player) sender);
            user.setDisplayNick();
            from = user;
        } else {
            from = Console.getInstance();
        }

        sendMessage(from, message);
    }

    private void sendMessage(final IMessageRecipient from, final String rawMessage) {
        final String message = FormatUtil.stripFormat(rawMessage);
        essentials.getLogger().log(Level.INFO, essentials.getAdventureFacet().miniToLegacy(tlLiteral("helpOp", from.getDisplayName(), message)));

        final List<IUser> recipients = new ArrayList<>();
        for (IUser user : essentials.getOnlineUsers()) {
            if (user.isAuthorized("essentials.helpop.receive")) {
                recipients.add(user);
            }
        }

        final HelpopMessageSendEvent sendEvent = new HelpopMessageSendEvent(from, recipients, message);
        essentials.getServer().getPluginManager().callEvent(sendEvent);

        if (from instanceof IUser) {
            final IUser sender = (IUser) from;
            if (!recipients.contains(sender)) {
                from.sendTl("helpOp", from.getDisplayName(), message);
            }
        }

        for (IUser recipient : sendEvent.getRecipients()) {
            recipient.sendTl("helpOp", from.getDisplayName(), message);
        }
    }
}
