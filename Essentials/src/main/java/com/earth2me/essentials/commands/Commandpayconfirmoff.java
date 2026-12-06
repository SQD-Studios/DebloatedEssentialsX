package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.entity.Player;

@Command("payconfirmoff")
@Aliases("epayconfirmoff")
@Permission("essentials.payconfirmtoggle")
public class Commandpayconfirmoff {
    private final Essentials essentials;

    public Commandpayconfirmoff(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void disable(final @Executor Player player) {
        essentials.recordCommand("payconfirmtoggle");
        Commandpayconfirmtoggle.setConfirmingPay(essentials.getUser(player), false);
    }
}