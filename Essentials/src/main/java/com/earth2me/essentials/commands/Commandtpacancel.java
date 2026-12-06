package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import net.ess3.api.TranslatableException;
import org.bukkit.entity.Player;

import java.util.List;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("tpacancel")
@Aliases("etpacancel")
@Permission("essentials.tpacancel")
public class Commandtpacancel {
    private final Essentials essentials;

    public Commandtpacancel(final Essentials essentials) {
        this.essentials = essentials;
    }

    /**
     * Cancel {@link User}'s tp request if its {@code requester} is equal to the given {@code requester}.
     *
     * @param user      user holding tp request
     * @param requester tp requester
     * @return whether tp was cancelled
     */
    public static boolean cancelTeleportRequest(final User user, final User requester) {
        return user.removeTpaRequest(requester.getName()) != null;
    }

    @Executes
    void cancelAll(final @Executor Player player) {
        essentials.recordCommand("tpacancel");
        final User user = essentials.getUser(player);
        final CommandSource sender = new CommandSource(essentials, player);
        try {
            int cancellations = 0;
            for (final User onlineUser : essentials.getOnlineUsers()) {
                if (onlineUser == user) continue;
                if (cancelTeleportRequest(onlineUser, user)) {
                    cancellations++;
                }
            }
            if (cancellations > 0) {
                user.sendTl("teleportRequestAllCancelled", cancellations);
            } else {
                throw new TranslatableException("noPendingRequest");
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "tpacancel");
        }
    }

    @Executes
    void cancelSpecific(final @Executor Player player, @StringArg(WORD) final String targetName) {
        essentials.recordCommand("tpacancel");
        final CommandSource sender = new CommandSource(essentials, player);
        try {
            final List<Player> matches = essentials.getServer().matchPlayer(targetName);
            if (matches.isEmpty()) {
                throw new PlayerNotFoundException();
            }
            final User targetPlayer = essentials.getUser(matches.get(0));
            final User requester = essentials.getUser(player);
            if (cancelTeleportRequest(targetPlayer, requester)) {
                requester.sendTl("teleportRequestSpecificCancelled", targetPlayer.getName());
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "tpacancel");
        }
    }
}
