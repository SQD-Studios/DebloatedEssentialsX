package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.entity.Player;

@Command("payconfirmtoggle")
@Aliases({"epayconfirmtoggle", "payconfirm", "epayconfirm"})
@Permission("essentials.payconfirmtoggle")
public class Commandpayconfirmtoggle {
    private final Essentials essentials;

    public Commandpayconfirmtoggle(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void toggle(final @Executor Player player) {
        essentials.recordCommand("payconfirmtoggle");
        final User user = essentials.getUser(player);
        setConfirmingPay(user, !user.isPromptingPayConfirm());
    }

    static void setConfirmingPay(final User user, final boolean confirmingPay) {
        user.setPromptingPayConfirm(confirmingPay);
        user.sendTl(confirmingPay ? "payConfirmToggleOn" : "payConfirmToggleOff");
        user.getConfirmingPayments().clear(); // Clear any outstanding confirmations.
    }
}

