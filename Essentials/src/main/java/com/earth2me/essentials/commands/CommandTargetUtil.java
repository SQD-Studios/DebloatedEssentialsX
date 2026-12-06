package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class CommandTargetUtil {
    private CommandTargetUtil() {
    }

    static List<User> onlineUsers(final Essentials essentials, final CommandSource source, final String selector) throws Exception {
        if (selector == null || selector.isEmpty()) {
            throw new PlayerNotFoundException();
        }

        final Player sourcePlayer = source.isPlayer() ? source.getPlayer() : null;
        final User sourceUser = sourcePlayer == null ? null : essentials.getUser(sourcePlayer);
        if (sourceUser != null && (selector.equals("@s") || selector.equals("@p"))) {
            return List.of(sourceUser);
        }

        final List<User> users = new ArrayList<>();
        if (selector.equals("*") || selector.equals("**")) {
            for (final User user : essentials.getOnlineUsers()) {
                if (sourceUser != null && !sourceUser.canInteractVanished()
                    && user.isHidden(sourcePlayer) && user.isHiddenFrom(sourcePlayer)) {
                    continue;
                }
                users.add(user);
            }
            if (users.isEmpty()) {
                throw new PlayerNotFoundException();
            }
            return users;
        }

        final User target = essentials.matchUser(essentials.getServer(), sourceUser, selector,
            sourceUser != null && sourceUser.canInteractVanished(), false);
        users.add(target);
        return users;
    }

    static List<User> offlineUsers(final Essentials essentials, final CommandSource source, final String selector,
                                   final boolean matchWildcards) throws Exception {
        if (selector == null || selector.isEmpty()) {
            throw new PlayerNotFoundException();
        }

        final Player sourcePlayer = source.isPlayer() ? source.getPlayer() : null;
        final User sourceUser = sourcePlayer == null ? null : essentials.getUser(sourcePlayer);
        if (sourceUser != null && (selector.equals("@s") || selector.equals("@p"))) {
            return List.of(sourceUser);
        }
        final UUID uuid = com.earth2me.essentials.utils.StringUtil.toUUID(selector);
        if (uuid != null) {
            final User target = essentials.getUser(uuid);
            if (target == null) {
                throw new PlayerNotFoundException();
            }
            return List.of(target);
        }

        if (matchWildcards && selector.equals("**")) {
            final List<User> users = new ArrayList<>();
            for (final UUID userId : essentials.getUsers().getAllUserUUIDs()) {
                final User user = essentials.getUsers().loadUncachedUser(userId);
                if (user != null) {
                    users.add(user);
                }
            }
            if (users.isEmpty()) {
                throw new PlayerNotFoundException();
            }
            return users;
        }

        if (matchWildcards && selector.equals("*")) {
            final List<User> users = new ArrayList<>();
            for (final User user : essentials.getOnlineUsers()) {
                if (sourceUser != null && !sourceUser.canInteractVanished()
                    && user.isHidden(sourcePlayer) && user.isHiddenFrom(sourcePlayer)) {
                    continue;
                }
                users.add(user);
            }
            if (users.isEmpty()) {
                throw new PlayerNotFoundException();
            }
            return users;
        }

        return List.of(essentials.matchUser(essentials.getServer(), sourceUser, selector, true, true));
    }

    static void suggestOnlineUsers(final Essentials essentials, final CommandSource source, final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        for (final User user : essentials.getOnlineUsers()) {
            if (essentials.canInteractWith(source, user)) {
                builder.suggest(essentials.getSettings().changeTabCompleteName()
                    ? com.earth2me.essentials.utils.FormatUtil.stripFormat(user.getDisplayName()) : user.getName());
            }
        }
        builder.suggest("*").suggest("**");
    }
}