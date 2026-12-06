package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.CommonPlaceholders;
import net.ess3.api.events.FlyStatusChangeEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("fly")
@Aliases("efly")
@Permission("essentials.fly")
public class Commandfly {
    private static final String OTHERS_PERMISSION = "essentials.fly.others";
    private final Essentials essentials;

    public Commandfly(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void toggleSelf(final @net.strokkur.commands.paper.Executor Player player) {
        ToggleCommandSupport.execute(essentials, player, "fly", OTHERS_PERMISSION, null, null, this::togglePlayer);
    }

    @Executes
    void toggleArgument(final CommandSender sender, @StringArg(WORD) final String argument) {
        ToggleCommandSupport.execute(essentials, sender, "fly", OTHERS_PERMISSION, argument, null, this::togglePlayer);
    }

    @Executes
    void toggleTargetWithState(final CommandSender sender, @StringArg(WORD) final String target, @StringArg(WORD) final String state) {
        ToggleCommandSupport.execute(essentials, sender, "fly", OTHERS_PERMISSION, target, state, this::togglePlayer);
    }

    private void togglePlayer(final com.earth2me.essentials.CommandSource sender, final User user, Boolean enabled) {
        if (enabled == null) {
            enabled = !user.getBase().getAllowFlight();
        }

        final FlyStatusChangeEvent event = new FlyStatusChangeEvent(user, sender.isPlayer() ? essentials.getUser(sender.getPlayer()) : null, enabled);
        essentials.getServer().getPluginManager().callEvent(event);

        if (!event.isCancelled()) {
            user.getBase().setFallDistance(0f);
            user.getBase().setAllowFlight(enabled);

            user.setFlyModeEnabled(enabled);

            if (!user.getBase().getAllowFlight()) {
                user.getBase().setFlying(false);
            }

            user.sendTl("flyMode", CommonPlaceholders.enableDisable(user.getSource(), enabled), user.getDisplayName());
            if (!sender.isPlayer() || !sender.getPlayer().equals(user.getBase())) {
                sender.sendTl("flyMode", CommonPlaceholders.enableDisable(user.getSource(), enabled), user.getDisplayName());
            }
        }
    }
}
