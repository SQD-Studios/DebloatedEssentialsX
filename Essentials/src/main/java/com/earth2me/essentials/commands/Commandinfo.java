package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.textreader.KeywordReplacer;
import com.earth2me.essentials.textreader.TextInput;
import com.earth2me.essentials.textreader.TextPager;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import java.io.IOException;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;
import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("info")
@Aliases({"about", "eabout", "ifo", "eifo", "einfo", "inform", "einform", "news", "enews"})
@Permission("essentials.info")
public class Commandinfo {
    private final Essentials essentials;

    public Commandinfo(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void show(final CommandSender sender) {
        showPage(sender, null, null);
    }

    @Executes
    void showChapter(final CommandSender sender, @StringArg(WORD) final String chapter) {
        showPage(sender, chapter, null);
    }

    @Executes
    void showChapterPage(final CommandSender sender, @StringArg(WORD) final String chapter, @StringArg(GREEDY) final String page) {
        showPage(sender, chapter, page);
    }

    private void showPage(final CommandSender sender, final String chapter, final String page) {
        essentials.recordCommand("info");
        final CommandSource source = new CommandSource(essentials, sender);
        if (source.isPlayer()) {
            essentials.getUser(source.getPlayer()).setDisplayNick();
        }

        try {
            final TextPager pager = new TextPager(new KeywordReplacer(new TextInput(source, "info", true, essentials), source, essentials));
            pager.showPage(chapter, page, "info", source);
        } catch (final IOException exception) {
            essentials.showError(source, exception, "info");
        }
    }
}
