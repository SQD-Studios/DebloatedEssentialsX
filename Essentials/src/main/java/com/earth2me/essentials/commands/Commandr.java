package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Console;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.messaging.IMessageRecipient;
import com.earth2me.essentials.utils.FormatUtil;
import net.ess3.api.TranslatableException;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("r")
@Aliases({"er", "reply", "ereply"})
@Permission("essentials.msg")
public class Commandr {
    private final Essentials essentials;

    public Commandr(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void reply(final CommandSender commandSender, @StringArg(GREEDY) String message) {
        essentials.recordCommand("r");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        final IMessageRecipient messageSender;
        if (commandSender instanceof Player player) {
            final User user = essentials.getUser(player);
            message = FormatUtil.formatMessage(user, "essentials.msg", message);
            messageSender = user;
        } else {
            message = FormatUtil.replaceFormat(message);
            messageSender = Console.getInstance();
        }

        final IMessageRecipient target = messageSender.getReplyRecipient();
        if (target == null || (!essentials.getSettings().isReplyToVanished() && commandSender instanceof Player player && target.isHiddenFrom(player))) {
            messageSender.setReplyRecipient(null);
            essentials.showError(sender, new TranslatableException("foreverAlone"), "r");
            return;
        }
        messageSender.sendMessage(target, message);
    }
}
