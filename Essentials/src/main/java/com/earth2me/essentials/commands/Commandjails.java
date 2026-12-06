package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.utils.StringUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

@Command("jails")
@Aliases({"ejails"})
@Permission("essentials.jails")
public class Commandjails {
    private final Essentials essentials;

    public Commandjails(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    public void run(final CommandSender sender) {
        essentials.recordCommand("jails");
        final CommandSource source = new CommandSource(essentials, sender);
        if (essentials.getJails().getCount() == 0) {
            source.sendTl("noJailsDefined");
        } else {
            try {
                source.sendTl("jailList", StringUtil.joinList(" ", essentials.getJails().getList()));
            } catch (final Exception exception) {
                essentials.showError(source, exception, "jails");
            }
        }
    }
}
