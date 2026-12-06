package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.craftbukkit.BanLookup;
import com.earth2me.essentials.utils.CommonPlaceholders;
import com.earth2me.essentials.utils.DateUtil;
import com.earth2me.essentials.utils.FormatUtil;
import com.earth2me.essentials.utils.StringUtil;
import net.ess3.api.TranslatableException;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.BanEntry;
import org.bukkit.BanList;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("seen")
@Aliases("eseen")
@Permission("essentials.seen")
public class Commandseen {
    private final Essentials essentials;

    public Commandseen(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender commandSender, @SeenPlayerSuggestions @StringArg(WORD) final String targetName) {
        execute(commandSender, targetName, "seen");
    }

    @Executes
    void runWithoutTarget(final CommandSender commandSender) {
        essentials.recordCommand("seen");
        essentials.showError(new CommandSource(essentials, commandSender), new NotEnoughArgumentsException(), "seen");
    }

    void execute(final CommandSender commandSender, final String targetName, final String commandLabel) {
        essentials.recordCommand(commandLabel);
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            final boolean showBan = sender.isAuthorized("essentials.seen.banreason");
            final boolean showIp = sender.isAuthorized("essentials.seen.ip");
            final boolean showLocation = sender.isAuthorized("essentials.seen.location");
            final boolean showWhitelist = sender.isAuthorized("essentials.seen.whitelist");
            final boolean searchAccounts = commandLabel.contains("alts") && sender.isAuthorized("essentials.seen.alts");

            User player;
            try {
                player = essentials.getUser(UUID.fromString(targetName));
            } catch (final IllegalArgumentException ignored) {
                player = essentials.getOfflineUser(targetName);
            }

            if (player == null) {
                if (!searchAccounts) {
                    if (sender.isAuthorized("essentials.seen.ipsearch") && FormatUtil.validIP(targetName)) {
                        if (essentials.getServer().getBanList(BanList.Type.IP).isBanned(targetName)) {
                            sender.sendTl("isIpBanned", targetName);
                        }
                        seenIP(sender, targetName, targetName);
                        return;
                    } else if (essentials.getServer().getBanList(BanList.Type.IP).isBanned(targetName)) {
                        sender.sendTl("isIpBanned", targetName);
                        return;
                    } else if (BanLookup.isBanned(essentials, targetName)) {
                        sender.sendTl("whoisBanned", showBan ? BanLookup.getBanEntry(essentials, targetName).getReason() : sender.tl("true"));
                        return;
                    }
                }
                essentials.getScheduler().runTaskAsynchronously(essentials, () -> {
                    try {
                        final User userFromBukkit = essentials.getUsers().getUser(targetName);
                        if (userFromBukkit != null) {
                            showSeenMessage(sender, userFromBukkit, searchAccounts, showBan, showIp, showLocation, showWhitelist);
                        } else {
                            final List<Player> matches = essentials.getServer().matchPlayer(targetName);
                            if (matches.isEmpty()) {
                                throw new TranslatableException("playerNeverOnServer", targetName);
                            }
                            showSeenMessage(sender, essentials.getUser(matches.get(0)), searchAccounts, showBan, showIp, showLocation, showWhitelist);
                        }
                    } catch (final Exception exception) {
                        essentials.showError(sender, exception, commandLabel);
                    }
                });
            } else {
                showSeenMessage(sender, player, searchAccounts, showBan, showIp, showLocation, showWhitelist);
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, commandLabel);
        }
    }

    private void showSeenMessage(final CommandSource sender, final User player, final boolean searchAccounts, final boolean showBan, final boolean showIp, final boolean showLocation, final boolean showWhitelist) {
        if (searchAccounts) {
            seenIP(sender, player.getLastLoginAddress(), player.getDisplayName());
        } else if (player.getBase().isOnline() && essentials.canInteractWith(sender, player)) {
            seenOnline(sender, player, showIp);
        } else {
            seenOffline(sender, player, showBan, showIp, showLocation, showWhitelist);
        }
    }

    private void seenOnline(final CommandSource sender, final User user, final boolean showIp) {
        user.setDisplayNick();
        sender.sendTl("seenOnline", user.getDisplayName(), DateUtil.formatDateDiff(user.getLastLogin()));

        final List<String> history = user.getPastUsernames();
        if (history != null && !history.isEmpty()) {
            sender.sendTl("seenAccounts", StringUtil.joinListSkip(", ", user.getName(), history));
        }

        if (sender.isAuthorized("essentials.seen.uuid")) {
            sender.sendTl("whoisUuid", user.getBase().getUniqueId().toString());
        }

        if (sender.isAuthorized("essentials.seen.firstlogin")) {
            sender.sendTl("whoisFirstLogin", DateUtil.formatDate(user.getBase().getFirstPlayed(), essentials));
        }

        if (user.isAfk()) {
            sender.sendTl("whoisAFK", CommonPlaceholders.trueFalse(sender, true));
        }
        if (user.isJailed()) {
            sender.sendTl("whoisJail", user.getJailTimeout() > 0 ? user.getFormattedJailTime() : CommonPlaceholders.trueFalse(sender, true));
        }
        if (user.isMuted()) {
            final long muteTimeout = user.getMuteTimeout();
            if (!user.hasMuteReason()) {
                sender.sendTl("whoisMuted", muteTimeout > 0 ? DateUtil.formatDateDiff(muteTimeout) : CommonPlaceholders.trueFalse(sender, true));
            } else {
                sender.sendTl("whoisMutedReason", muteTimeout > 0 ? DateUtil.formatDateDiff(muteTimeout) : CommonPlaceholders.trueFalse(sender, true), user.getMuteReason());
            }
        }
        final String location = user.getGeoLocation();
        if (location != null && (!sender.isPlayer() || essentials.getUser(sender.getPlayer()).isAuthorized("essentials.geoip.show"))) {
            sender.sendTl("whoisGeoLocation", location);
        }
        if (showIp) {
            sender.sendTl("whoisIPAddress", user.getBase().getAddress().getAddress().toString());
        }
    }

    private void seenOffline(final CommandSource sender, final User user, final boolean showBan, final boolean showIp, final boolean showLocation, final boolean showWhitelist) {
        user.setDisplayNick();
        if (user.getLastLogout() > 0) {
            sender.sendTl("seenOffline", user.getName(), DateUtil.formatDateDiff(user.getLastLogout()));
            final List<String> history = user.getPastUsernames();
            if (history != null && history.size() > 1) {
                sender.sendTl("seenAccounts", StringUtil.joinListSkip(", ", user.getName(), history));
            }

            if (sender.isAuthorized("essentials.seen.uuid")) {
                sender.sendTl("whoisUuid", user.getBase().getUniqueId());
            }
        } else {
            sender.sendTl("userUnknown", user.getName());
        }

        if (showWhitelist) {
            sender.sendTl("whoisWhitelist", CommonPlaceholders.trueFalse(sender, user.getBase().isWhitelisted()));
        }

        if (BanLookup.isBanned(essentials, user)) {
            final BanEntry banEntry = BanLookup.getBanEntry(essentials, user.getName());
            final Object reason = showBan ? banEntry.getReason() : CommonPlaceholders.trueFalse(sender, true);
            sender.sendTl("whoisBanned", reason);
            if (banEntry.getExpiration() != null) {
                final Date expiry = banEntry.getExpiration();
                Object expireString = AdventureUtil.parsed(sender.tl("now"));
                if (expiry.after(new Date())) {
                    expireString = DateUtil.formatDateDiff(expiry.getTime());
                }
                sender.sendTl("whoisTempBanned", expireString);
            }
        }

        if (user.isMuted()) {
            final long muteTimeout = user.getMuteTimeout();
            if (!user.hasMuteReason()) {
                sender.sendTl("whoisMuted", muteTimeout > 0 ? DateUtil.formatDateDiff(muteTimeout) : CommonPlaceholders.trueFalse(sender, true));
            } else {
                sender.sendTl("whoisMutedReason", muteTimeout > 0 ? DateUtil.formatDateDiff(muteTimeout) : CommonPlaceholders.trueFalse(sender, true), user.getMuteReason());
            }
        }

        final String location = user.getGeoLocation();
        if (location != null && (!sender.isPlayer() || essentials.getUser(sender.getPlayer()).isAuthorized("essentials.geoip.show"))) {
            sender.sendTl("whoisGeoLocation", location);
        }
        if (showIp && !user.getLastLoginAddress().isEmpty()) {
            sender.sendTl("whoisIPAddress", user.getLastLoginAddress());
        }
        if (showLocation) {
            final Location loc = user.getLogoutLocation();
            if (loc != null) {
                sender.sendTl("whoisLocation", loc.getWorld().getName(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
            }
        }
    }

    private void seenIP(final CommandSource sender, final String ipAddress, final String display) {
        sender.sendTl("runningPlayerMatch", AdventureUtil.parsed(essentials.getAdventureFacet().legacyToMini(display)));
        essentials.runTaskAsynchronously(() -> {
            final List<String> matches = new ArrayList<>();
            for (final UUID uuid : essentials.getUsers().getAllUserUUIDs()) {
                final User user = essentials.getUsers().loadUncachedUser(uuid);
                if (user == null) {
                    continue;
                }

                final String userIpAddress = user.getLastLoginAddress();
                if (!userIpAddress.isEmpty() && userIpAddress.equalsIgnoreCase(ipAddress)) {
                    matches.add(user.getName());
                }
            }

            if (!matches.isEmpty()) {
                sender.sendTl("matchingIPAddress");
                sender.sendTl("matchingAccounts", StringUtil.joinList(matches));
            } else {
                sender.sendTl("noMatchingPlayers");
            }
        });
    }

    @CustomSuggestion
    public @interface SeenPlayerSuggestions {
    }

    @SeenPlayerSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        for (final Player player : essentials.getOnlinePlayers()) {
            if (essentials.canInteractWith(sender, essentials.getUser(player))) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }
}
