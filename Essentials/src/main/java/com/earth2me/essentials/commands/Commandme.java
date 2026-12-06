package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.DateUtil;
import com.earth2me.essentials.utils.FormatUtil;
import net.ess3.api.TranslatableException;
import net.essentialsx.api.v2.events.UserActionEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("me")
@Aliases({"action", "eaction", "describe", "edescribe", "eme"})
@Permission("essentials.me")
public class Commandme {
    private final Essentials essentials;

    public Commandme(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender, @StringArg(GREEDY) final String message) {
        essentials.recordCommand("me");
        final CommandSource source = new CommandSource(essentials, sender);
        if (!source.isPlayer()) {
            essentials.broadcastTl("action", "@", FormatUtil.replaceFormat(message));
            return;
        }

        final User user = essentials.getUser(source.getPlayer());
        try {
            if (user.isMuted()) {
                final String dateDiff = user.getMuteTimeout() > 0 ? DateUtil.formatDateDiff(user.getMuteTimeout()) : null;
                if (dateDiff == null) {
                    throw new TranslatableException(user.hasMuteReason() ? "voiceSilencedReason" : "voiceSilenced", user.getMuteReason());
                }
                throw new TranslatableException(user.hasMuteReason() ? "voiceSilencedReasonTime" : "voiceSilencedTime", dateDiff, user.getMuteReason());
            }

            final String formattedMessage = FormatUtil.formatMessage(user, "essentials.chat", message);
            user.setDisplayNick();
            long radius = essentials.getSettings().getChatRadius();
            if (radius < 1) {
                essentials.broadcastTl("action", user.getDisplayName(), formattedMessage);
                essentials.getServer().getPluginManager().callEvent(new UserActionEvent(user, formattedMessage, Collections.unmodifiableCollection(essentials.getOnlinePlayers())));
                return;
            }
            radius *= radius;

            final World world = user.getWorld();
            final Location location = user.getLocation();
            final Set<User> recipients = new HashSet<>();

            for (final Player player : essentials.getOnlinePlayers()) {
                final User onlineUser = essentials.getUser(player);
                if (!onlineUser.equals(user)) {
                    boolean abort = false;
                    final Location playerLocation = onlineUser.getLocation();
                    if (playerLocation.getWorld() != world) {
                        abort = true;
                    } else if (onlineUser.isIgnoredPlayer(user)) {
                        abort = true;
                    } else if (playerLocation.distanceSquared(location) > radius) {
                        abort = true;
                    }
                    if (abort) {
                        if (onlineUser.isAuthorized("essentials.chat.spy")) {
                            recipients.add(onlineUser);
                        }
                    } else {
                        recipients.add(onlineUser);
                    }
                } else {
                    recipients.add(onlineUser);
                }
            }

            if (recipients.size() < 2) {
                user.sendTl("localNoOne");
            }

            for (final User onlineUser : recipients) {
                onlineUser.sendTl("action", user.getDisplayName(), formattedMessage);
            }

            if (UserActionEvent.getHandlerList().getRegisteredListeners().length > 0) {
                final Set<Player> recipientPlayers = new HashSet<>();
                for (final User onlineUser : recipients) {
                    recipientPlayers.add(onlineUser.getBase());
                }

                essentials.getServer().getPluginManager().callEvent(new UserActionEvent(user, formattedMessage, Collections.unmodifiableCollection(recipientPlayers)));
            }
        } catch (final TranslatableException exception) {
            essentials.showError(source, exception, "me");
        }
    }
}
