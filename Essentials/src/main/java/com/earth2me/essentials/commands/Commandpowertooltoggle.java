package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.entity.Player;

@Command("powertooltoggle")
@Aliases({"epowertooltoggle", "ptt", "eptt", "pttoggle", "epttoggle"})
@Permission("essentials.powertooltoggle")
public class Commandpowertooltoggle {
    private final Essentials essentials;

    public Commandpowertooltoggle(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        essentials.recordCommand("powertooltoggle");
        final User user = essentials.getUser(player);
        if (!user.hasPowerTools()) {
            user.sendTl("noPowerTools");
            return;
        }
        user.sendTl(user.togglePowerToolsEnabled() ? "powerToolsEnabled" : "powerToolsDisabled");
    }
}
