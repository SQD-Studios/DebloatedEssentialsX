package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.FormatUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import java.util.Locale;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("realname")
@Aliases({"erealname"})
@Permission("essentials.realname")
public class Commandrealname {
    private final Essentials essentials;

    public Commandrealname(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender, @StringArg(WORD) final String lookup) {
        essentials.recordCommand("realname");
        final CommandSource source = new CommandSource(essentials, sender);
        final String normalizedLookup = lookup.toLowerCase(Locale.ENGLISH);
        final boolean skipHidden = source.isPlayer() && !essentials.getUser(source.getPlayer()).canInteractVanished();
        boolean foundUser = false;
        for (final User user : essentials.getOnlineUsers()) {
            if (skipHidden && user.isHidden(source.getPlayer()) && user.isHiddenFrom(source.getPlayer())) {
                continue;
            }
            user.setDisplayNick();
            if (FormatUtil.stripFormat(user.getDisplayName()).toLowerCase(Locale.ENGLISH).contains(normalizedLookup)) {
                foundUser = true;
                source.sendTl("realName", user.getDisplayName(), user.getName());
            }
        }
        if (!foundUser) {
            essentials.showError(source, new PlayerNotFoundException(), "realname");
        }
    }
}
