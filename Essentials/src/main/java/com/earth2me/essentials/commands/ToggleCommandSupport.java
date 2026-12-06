package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

final class ToggleCommandSupport {
    private ToggleCommandSupport() {
    }

    static void execute(final Essentials essentials, final CommandSender commandSender, final String commandName,
                        final String othersPermission, final String argument, final String state, final ToggleAction action) {
        essentials.recordCommand(commandName);
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            if (argument == null) {
                if (commandSender instanceof Player player) {
                    action.toggle(sender, essentials.getUser(player), null);
                } else {
                    throw new PlayerNotFoundException();
                }
                return;
            }

            final User sourceUser = commandSender instanceof Player player ? essentials.getUser(player) : null;
            if (state == null) {
                final Boolean enabled = matchToggleArgument(argument);
                if (sourceUser != null && (enabled != null || !sourceUser.isAuthorized(othersPermission))) {
                    action.toggle(sender, sourceUser, enabled);
                    return;
                }
            } else if (sourceUser != null && !sourceUser.isAuthorized(othersPermission)) {
                action.toggle(sender, sourceUser, null);
                return;
            }

            toggleTargets(essentials, sender, argument, state, action);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, commandName);
        }
    }

    private static void toggleTargets(final Essentials essentials, final CommandSource sender, final String searchTerm,
                                      final String state, final ToggleAction action) throws PlayerNotFoundException {
        if (searchTerm.trim().length() < 2) {
            throw new PlayerNotFoundException();
        }

        final boolean skipHidden = sender.isPlayer() && !essentials.getUser(sender.getPlayer()).canInteractVanished();
        boolean foundUser = false;
        final List<Player> matches = essentials.getServer().matchPlayer(searchTerm);
        for (final Player match : matches) {
            final User user = essentials.getUser(match);
            if (skipHidden && user.isHidden(sender.getPlayer()) && user.isHiddenFrom(sender.getPlayer())) {
                continue;
            }
            foundUser = true;
            action.toggle(sender, user, state == null ? null : matchToggleArgument(state));
        }
        if (!foundUser) {
            throw new PlayerNotFoundException();
        }
    }

    private static Boolean matchToggleArgument(final String argument) {
        if (argument.equalsIgnoreCase("on") || argument.startsWith("ena") || argument.equalsIgnoreCase("1")) {
            return true;
        }
        if (argument.equalsIgnoreCase("off") || argument.startsWith("dis") || argument.equalsIgnoreCase("0")) {
            return false;
        }
        return null;
    }

    @FunctionalInterface
    interface ToggleAction {
        void toggle(CommandSource sender, User user, Boolean enabled);
    }
}
