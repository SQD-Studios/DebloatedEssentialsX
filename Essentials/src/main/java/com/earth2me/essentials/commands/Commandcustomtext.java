package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.textreader.IText;
import com.earth2me.essentials.textreader.KeywordReplacer;
import com.earth2me.essentials.textreader.TextInput;
import com.earth2me.essentials.textreader.TextPager;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("customtext")
@Permission("essentials.customtext")
public class Commandcustomtext {
    private final Essentials essentials;

    public Commandcustomtext(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        showPage(sender, "customtext", null);
    }

    @Executes
    void run(final CommandSender sender, @StringArg(WORD) final String chapter) {
        showPage(sender, chapter, null);
    }

    @Executes
    void run(final CommandSender sender, @StringArg(WORD) final String chapter, @StringArg(WORD) final String page) {
        showPage(sender, chapter, page);
    }

    private void showPage(final CommandSender commandSender, final String chapter, final String page) {
        essentials.recordCommand("customtext");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            if (commandSender instanceof Player player) {
                essentials.getUser(player).setDisplayNick();
            }

            final IText input = new TextInput(sender, "custom", true, essentials);
            final IText output = new KeywordReplacer(input, sender, essentials);
            new TextPager(output).showPage(chapter, page, null, sender);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "customtext");
        }
    }
}
