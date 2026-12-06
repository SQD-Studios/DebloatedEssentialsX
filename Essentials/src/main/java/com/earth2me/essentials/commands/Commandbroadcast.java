package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.utils.FormatUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("broadcast")
@Aliases({"bc", "ebc", "bcast", "ebcast", "ebroadcast", "shout", "eshout"})
@Permission("essentials.broadcast")
public class Commandbroadcast {
    private final Essentials essentials;

    public Commandbroadcast(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender, @StringArg(GREEDY) final String argument) {
        essentials.recordCommand("broadcast");
        final CommandSource commandSource = new CommandSource(essentials, sender);
        final String message = FormatUtil.replaceFormat(argument).replace("\\n", "\n");
        essentials.broadcastTl("broadcast",
                AdventureUtil.parsed(essentials.getAdventureFacet().legacyToMiniWithUrls(essentials.getAdventureFacet().escapeTags(message))),
                commandSource.getDisplayName());
    }
}
