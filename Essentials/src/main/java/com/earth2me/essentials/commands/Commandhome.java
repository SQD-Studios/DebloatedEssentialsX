package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.OfflinePlayerStub;
import com.earth2me.essentials.Trade;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.utils.StringUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import net.ess3.api.events.UserTeleportHomeEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("home")
@Aliases({"ehome", "homes", "ehomes"})
@Permission("essentials.home")
public class Commandhome {
    private final Essentials ess;

    public Commandhome(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @HomeSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        if (!sender.isPlayer()) {
            ess.showError(sender, new TranslatableException("onlyPlayers", "home"), "home");
            return;
        }
        try {
            runPlayer(ess.getServer(), ess.getUser(sender.getPlayer()), arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+"));
        } catch (final Exception exception) {
            ess.showError(sender, exception, "home");
        }
    }

    // This method contains an undocumented translation parameters #EasterEgg
    private void runPlayer(final Server server, final User user, final String[] args) throws Exception {
        final Trade charge = new Trade("home", ess);
        User player = user;
        String homeName = "";
        final String[] nameParts;
        if (args.length > 0) {
            nameParts = args[0].split(":");
            if (nameParts[0].length() == args[0].length() || !user.isAuthorized("essentials.home.others")) {
                homeName = nameParts[0];
            } else {
                player = ess.matchUser(server, user, nameParts[0], true, true);
                if (nameParts.length > 1) {
                    homeName = nameParts[1];
                }
            }
        }
        try {
            if ("bed".equalsIgnoreCase(homeName)) {
                if (!user.isAuthorized("essentials.home.bed")) {
                    throw new TranslatableException("noAccessCommand");
                }
                if (!player.getBase().isOnline() || player.getBase() instanceof OfflinePlayerStub) {
                    throw new TranslatableException("bedOffline");
                }
                final Player bedPlayer = player.getBase();
                final Location bedLocation = bedPlayer.getPotentialBedLocation();
                final CompletableFuture<Location> bedSpawnLocation;
                if (bedLocation == null || bedLocation.getWorld() == null) {
                    bedSpawnLocation = CompletableFuture.completedFuture(null);
                } else {
                    bedSpawnLocation = bedLocation.getWorld().getChunkAtAsync(bedLocation.getBlockX() >> 4, bedLocation.getBlockZ() >> 4, false, true)
                            .thenApply(chunk -> bedPlayer.getBedSpawnLocation());
                }
                bedSpawnLocation.thenAccept(location -> {
                    final CompletableFuture<Boolean> future = exceptionFuture(user.getSource());
                    if (location != null) {
                        final UserTeleportHomeEvent event = new UserTeleportHomeEvent(user, "bed", location, UserTeleportHomeEvent.HomeType.BED);
                        server.getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            return;
                        }
                        future.thenAccept(success -> {
                            if (success) {
                                user.sendTl("teleportHome", "bed");
                            }
                        });
                        user.getAsyncTeleport().teleport(location, charge, TeleportCause.COMMAND, future);
                    } else {
                        ess.showError(user.getSource(), new TranslatableException("bedMissing"), "home");
                    }
                });
                return;
            }
            goHome(user, player, homeName.toLowerCase(Locale.ENGLISH), charge, exceptionFuture(user.getSource()));
        } catch (final NotEnoughArgumentsException e) {
            final User finalPlayer = player;
            final CompletableFuture<Location> message = new CompletableFuture<>();
            final Player bedPlayer = finalPlayer.getBase();
            final Location bedLocation = bedPlayer.getPotentialBedLocation();
            if (bedLocation == null || bedLocation.getWorld() == null) {
                message.complete(null);
            } else {
                bedLocation.getWorld().getChunkAtAsync(bedLocation.getBlockX() >> 4, bedLocation.getBlockZ() >> 4, false, true)
                        .thenAccept(chunk -> message.complete(bedPlayer.getBedSpawnLocation()));
            }
            message.thenAccept(bed -> {
                final List<String> homes = finalPlayer.getHomes();
                if (homes.isEmpty() && finalPlayer.equals(user)) {
                    if (ess.getSettings().isSpawnIfNoHome()) {
                        final boolean useBed = bed != null && user.isAuthorized("essentials.home.bed");
                        final UserTeleportHomeEvent event = new UserTeleportHomeEvent(user, null, useBed ? bed : finalPlayer.getWorld().getSpawnLocation(), useBed ? UserTeleportHomeEvent.HomeType.BED : UserTeleportHomeEvent.HomeType.SPAWN);
                        server.getPluginManager().callEvent(event);
                        if (!event.isCancelled()) {
                            if (useBed) {
                                user.getAsyncTeleport().respawn(charge, TeleportCause.COMMAND, exceptionFuture(user.getSource()));
                            } else {
                                user.getAsyncTeleport().teleport(finalPlayer.getWorld().getSpawnLocation(), charge, TeleportCause.COMMAND, exceptionFuture(user.getSource()));
                            }
                        }
                    } else {
                        ess.showError(user.getSource(), new TranslatableException("noHomeSetPlayer"), "home");
                    }
                } else if (homes.isEmpty() || !finalPlayer.hasValidHomes()) {
                    ess.showError(user.getSource(), new TranslatableException("noHomeSetPlayer"), "home");
                } else if (homes.size() == 1 && finalPlayer.equals(user)) {
                    try {
                        goHome(user, finalPlayer, homes.get(0), charge, exceptionFuture(user.getSource()));
                    } catch (final Exception exception) {
                        ess.showError(user.getSource(), exception, "home");
                    }
                } else {
                    final int count = homes.size();
                    if (user.isAuthorized("essentials.home.bed")) {
                        if (bed != null) {
                            homes.add(user.playerTl("bed"));
                        } else {
                            homes.add(user.playerTl("bedNull"));
                        }
                    }
                    user.sendTl("homes", AdventureUtil.parsed(StringUtil.joinList(homes)), count, getHomeLimit(finalPlayer));
                }
            });
            if (!player.getBase().isOnline() || player.getBase() instanceof OfflinePlayerStub) {
                message.complete(null);
                return;
            }
        }
    }

    private CompletableFuture<Boolean> exceptionFuture(final CommandSource sender) {
        final CompletableFuture<Boolean> future = new CompletableFuture<>();
        future.exceptionally(exception -> {
            ess.showError(sender, exception, "home");
            return false;
        });
        return future;
    }

    private String getHomeLimit(final User player) {
        if (!player.getBase().isOnline()) {
            return "?";
        }
        if (player.isAuthorized("essentials.sethome.multiple.unlimited")) {
            return "*";
        }
        return Integer.toString(ess.getSettings().getHomeLimit(player));
    }

    private void goHome(final User user, final User player, final String home, final Trade charge, final CompletableFuture<Boolean> future) throws Exception {
        if (home.length() < 1) {
            throw new NotEnoughArgumentsException();
        }
        final Location loc = player.getHome(home);
        if (loc == null) {
            throw new NotEnoughArgumentsException();
        }
        if (user.getWorld() != loc.getWorld() && ess.getSettings().isWorldHomePermissions() && !user.isAuthorized("essentials.worlds." + loc.getWorld().getName())) {
            throw new TranslatableException("noPerm", "essentials.worlds." + loc.getWorld().getName());
        }
        final UserTeleportHomeEvent event = new UserTeleportHomeEvent(user, home, loc, UserTeleportHomeEvent.HomeType.HOME);
        user.getServer().getPluginManager().callEvent(event);
        if (!event.isCancelled()) {
            user.getAsyncTeleport().teleport(loc, charge, TeleportCause.COMMAND, future);
            future.thenAccept(success -> {
                if (success) {
                    user.sendTl("teleportHome", home);
                }
            });
        }
    }

    @CustomSuggestion
    public @interface HomeSuggestions {
    }

    @HomeSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        if (!sender.isPlayer()) {
            return builder.buildFuture();
        }
        final User user = essentials.getUser(sender.getPlayer());
        final String input = context.getInput().substring(builder.getStart());
        final List<String> homes = user.getHomes();
        if (user.isAuthorized("essentials.home.bed")) {
            homes.add("bed");
        }
        if (user.isAuthorized("essentials.home.others")) {
            final int separator = input.indexOf(':');
            if (separator < 0) {
                for (final User onlineUser : essentials.getOnlineUsers()) {
                    if (essentials.canInteractWith(sender, onlineUser)) {
                        builder.suggest(onlineUser.getName() + ":");
                    }
                }
            } else {
                final String targetName = input.substring(0, separator);
                try {
                    final User target = essentials.matchUser(essentials.getServer(), user, targetName, true, true);
                    for (final String home : target.getHomes()) {
                        builder.suggest(targetName + ":" + home);
                    }
                    if (user.isAuthorized("essentials.home.bed")) {
                        builder.suggest(targetName + ":bed");
                    }
                } catch (final Exception ignored) {
                }
            }
        }
        homes.forEach(builder::suggest);
        return builder.buildFuture();
    }
}
