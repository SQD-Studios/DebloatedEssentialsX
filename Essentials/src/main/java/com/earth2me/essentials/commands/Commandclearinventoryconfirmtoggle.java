package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.entity.Player;

@Command("clearinventoryconfirmtoggle")
@Aliases({"eclearinventoryconfirmtoggle", "clearconfirm", "eclearconfirm"})
@Permission("essentials.clearinventoryconfirmtoggle")
public class Commandclearinventoryconfirmtoggle {
    private final Essentials essentials;

    public Commandclearinventoryconfirmtoggle(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void toggle(final @Executor Player player) {
        essentials.recordCommand("clearinventoryconfirmtoggle");
        final User user = essentials.getUser(player);
        setConfirmingClear(user, !user.isPromptingClearConfirm());
    }

    static void setConfirmingClear(final User user, final boolean confirmingClear) {
        user.setPromptingClearConfirm(confirmingClear);
        if (confirmingClear) {
            user.sendTl("clearInventoryConfirmToggleOn");
        } else {
            user.sendTl("clearInventoryConfirmToggleOff");
        }
        user.setConfirmingClearCommand(null);
    }
}
