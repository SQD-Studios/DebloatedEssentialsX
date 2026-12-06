package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.entity.Player;

@Command("payconfirmon")
@Aliases("epayconfirmon")
@Permission("essentials.payconfirmtoggle")
public class Commandpayconfirmon {
    private final Essentials essentials;

    public Commandpayconfirmon(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void enable(final @Executor Player player) {
        essentials.recordCommand("payconfirmtoggle");
        Commandpayconfirmtoggle.setConfirmingPay(essentials.getUser(player), true);
    }
}