package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.CommonPlaceholders;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("socialspy")
@Aliases("esocialspy")
@Permission("essentials.socialspy")
public class Commandsocialspy {
    private static final String OTHERS_PERMISSION = "essentials.socialspy.others";
    private final Essentials essentials;

    public Commandsocialspy(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void toggleSelf(final @net.strokkur.commands.paper.Executor Player player) {
        ToggleCommandSupport.execute(essentials, player, "socialspy", OTHERS_PERMISSION, null, null, this::togglePlayer);
    }

    @Executes
    void toggleArgument(final CommandSender sender, @StringArg(WORD) final String argument) {
        ToggleCommandSupport.execute(essentials, sender, "socialspy", OTHERS_PERMISSION, argument, null, this::togglePlayer);
    }

    @Executes
    void toggleTargetWithState(final CommandSender sender, @StringArg(WORD) final String target, @StringArg(WORD) final String state) {
        ToggleCommandSupport.execute(essentials, sender, "socialspy", OTHERS_PERMISSION, target, state, this::togglePlayer);
    }

    private void togglePlayer(final com.earth2me.essentials.CommandSource sender, final User user, Boolean enabled) {
        if (enabled == null) {
            enabled = !user.isSocialSpyEnabled();
        }

        user.setSocialSpyEnabled(enabled);

        user.sendTl("socialSpy", user.getDisplayName(), CommonPlaceholders.enableDisable(user.getSource(), enabled));
        if (!sender.isPlayer() || !sender.getPlayer().equals(user.getBase())) {
            sender.sendTl("socialSpy", user.getDisplayName(), CommonPlaceholders.enableDisable(user.getSource(), enabled));
        }
    }
}
