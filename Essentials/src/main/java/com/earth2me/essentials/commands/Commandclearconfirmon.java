package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.entity.Player;

@Command("clearconfirmon")
@Aliases({"eclearconfirmon"})
@Permission("essentials.clearinventoryconfirmtoggle")
public class Commandclearconfirmon {
    private final Essentials essentials;

    public Commandclearconfirmon(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void enable(final @Executor Player player) {
        essentials.recordCommand("clearinventoryconfirmtoggle");
        final User user = essentials.getUser(player);
        Commandclearinventoryconfirmtoggle.setConfirmingClear(user, true);
    }
}
