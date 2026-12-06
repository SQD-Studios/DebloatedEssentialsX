package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.CommonPlaceholders;
import net.ess3.api.events.GodStatusChangeEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("god")
@Aliases({"egod", "godmode", "egodmode", "tgm", "etgm"})
@Permission("essentials.god")
public class Commandgod {
    private static final String OTHERS_PERMISSION = "essentials.god.others";
    private final Essentials essentials;

    public Commandgod(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void toggleSelf(final @net.strokkur.commands.paper.Executor Player player) {
        ToggleCommandSupport.execute(essentials, player, "god", OTHERS_PERMISSION, null, null, this::togglePlayer);
    }

    @Executes
    void toggleArgument(final CommandSender sender, @StringArg(WORD) final String argument) {
        ToggleCommandSupport.execute(essentials, sender, "god", OTHERS_PERMISSION, argument, null, this::togglePlayer);
    }

    @Executes
    void toggleTargetWithState(final CommandSender sender, @StringArg(WORD) final String target, @StringArg(WORD) final String state) {
        ToggleCommandSupport.execute(essentials, sender, "god", OTHERS_PERMISSION, target, state, this::togglePlayer);
    }

    private void togglePlayer(final com.earth2me.essentials.CommandSource sender, final User user, Boolean enabled) {
        if (enabled == null) {
            enabled = !user.isGodModeEnabled();
        }

        final GodStatusChangeEvent godEvent = new GodStatusChangeEvent(user, sender.isPlayer() ? essentials.getUser(sender.getPlayer()) : null, enabled);
        essentials.getServer().getPluginManager().callEvent(godEvent);
        if (!godEvent.isCancelled()) {
            user.setGodModeEnabled(enabled);

            if (enabled && user.getBase().getHealth() != 0) {
                user.getBase().setHealth(user.getBase().getMaxHealth());
                user.getBase().setFoodLevel(20);
            }

            user.sendTl("godMode", CommonPlaceholders.enableDisable(user.getSource(), enabled));
            if (!sender.isPlayer() || !sender.getPlayer().equals(user.getBase())) {
                sender.sendTl("godMode", CommonPlaceholders.enableDisable(user.getSource(), enabled));
            }
        }
    }
}
