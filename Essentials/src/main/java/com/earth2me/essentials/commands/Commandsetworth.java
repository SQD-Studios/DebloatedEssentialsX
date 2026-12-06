package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.FloatUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("setworth")
@Aliases("esetworth")
@Permission("essentials.setworth")
public class Commandsetworth {
    private final Essentials essentials;

    public Commandsetworth(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void missingArguments(final CommandSender commandSender) {
        essentials.recordCommand("setworth");
        essentials.showError(new CommandSource(essentials, commandSender), new NotEnoughArgumentsException(), "setworth");
    }

    @Executes
    void setHeldWorth(final @Executor Player player, @StringArg(WORD) final String price) {
        essentials.recordCommand("setworth");
        final User user = essentials.getUser(player);
        setWorth(new CommandSource(essentials, player), user.getItemInHand(), price);
    }

    @Executes
    void setConsoleWorth(final CommandSender commandSender, @StringArg(WORD) final String itemName, @StringArg(WORD) final String price) {
        essentials.recordCommand("setworth");
        setItemWorth(new CommandSource(essentials, commandSender), itemName, price);
    }

    private void setItemWorth(final CommandSource sender, final String itemName, final String price) {
        try {
            setWorth(sender, essentials.getItemDb().get(itemName), price);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "setworth");
        }
    }

    private void setWorth(final CommandSource sender, final ItemStack stack, final String price) {
        try {
            essentials.getWorth().setPrice(stack, FloatUtil.parseDouble(price));
            sender.sendTl("worthSet");
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "setworth");
        }
    }
}
