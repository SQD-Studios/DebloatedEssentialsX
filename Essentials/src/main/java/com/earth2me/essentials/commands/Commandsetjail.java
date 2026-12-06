package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.StringUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.entity.Player;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("setjail")
@Aliases({"esetjail", "createjail", "ecreatejail"})
@Permission("essentials.setjail")
public class Commandsetjail {
    private final Essentials essentials;

    public Commandsetjail(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player, @StringArg(WORD) final String jailName) {
        essentials.recordCommand("setjail");
        final User user = essentials.getUser(player);
        try {
            essentials.getJails().setJail(jailName, user.getLocation());
            user.sendTl("jailSet", StringUtil.sanitizeString(jailName));
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "setjail");
        }
    }
}
