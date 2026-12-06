package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Console;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Trade;
import com.earth2me.essentials.User;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("tp")
@Aliases({"tele", "etele", "teleport", "eteleport", "etp", "tp2p", "etp2p"})
@Permission("essentials.tp")
public class Commandtp {
    private final Essentials ess;

    public Commandtp(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @TpSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
        try {
            if (sender.isPlayer()) {
                runPlayer(ess.getServer(), ess.getUser(sender.getPlayer()), args);
            } else {
                runConsole(ess.getServer(), sender, args);
            }
        } catch (final Exception exception) {
            ess.showError(sender, exception, "tp");
        }
    }

    private CompletableFuture<Boolean> exceptionFuture(final CommandSource sender) {
        final CompletableFuture<Boolean> future = new CompletableFuture<>();
        future.exceptionally(exception -> {
            ess.showError(sender, exception, "tp");
            return false;
        });
        return future;
    }

    private void runPlayer(final Server server, final User user, final String[] args) throws Exception {
        final CompletableFuture<Boolean> future = exceptionFuture(user.getSource());
        switch (args.length) {
            case 0:
                throw new NotEnoughArgumentsException();
            case 1:
                final User player = ess.matchUser(server, user, args[0], false, true);

                if (!player.isTeleportEnabled()) {
                    throw new TranslatableException("teleportDisabled", player.getDisplayName());
                }

                if (!player.getBase().isOnline()) {
                    if (user.isAuthorized("essentials.tpoffline")) {
                        throw new TranslatableException("teleportOffline", player.getDisplayName());
                    }
                    throw new PlayerNotFoundException();
                }

                if (user.getWorld() != player.getWorld() && ess.getSettings().isWorldTeleportPermissions() && !user.isAuthorized("essentials.worlds." + player.getWorld().getName())) {
                    throw new TranslatableException("noPerm", "essentials.worlds." + player.getWorld().getName());
                }
                final Trade charge = new Trade("tp", ess);
                charge.isAffordableFor(user);
                user.getAsyncTeleport().teleport(player.getBase(), charge, TeleportCause.COMMAND, future);
                return;
            case 3:
                if (!user.isAuthorized("essentials.tp.position")) {
                    throw new TranslatableException("noPerm", "essentials.tp.position");
                }
                final double x2 = args[0].startsWith("~") ? user.getLocation().getX() + (args[0].length() > 1 ? Double.parseDouble(args[0].substring(1)) : 0) : Double.parseDouble(args[0]);
                final double y2 = args[1].startsWith("~") ? user.getLocation().getY() + (args[1].length() > 1 ? Double.parseDouble(args[1].substring(1)) : 0) : Double.parseDouble(args[1]);
                final double z2 = args[2].startsWith("~") ? user.getLocation().getZ() + (args[2].length() > 1 ? Double.parseDouble(args[2].substring(1)) : 0) : Double.parseDouble(args[2]);
                if (x2 > 30000000 || y2 > 30000000 || z2 > 30000000 || x2 < -30000000 || y2 < -30000000 || z2 < -30000000) {
                    throw new NotEnoughArgumentsException(user.playerTl("teleportInvalidLocation"));
                }
                final Location locpos = new Location(user.getWorld(), x2, y2, z2, user.getLocation().getYaw(), user.getLocation().getPitch());
                user.getAsyncTeleport().now(locpos, true, TeleportCause.COMMAND, future);
                future.thenAccept(success -> {
                    if (success) {
                        user.sendTl("teleporting", locpos.getWorld().getName(), locpos.getBlockX(), locpos.getBlockY(), locpos.getBlockZ());
                    }
                });
                break;
            case 4:
                if (!user.isAuthorized("essentials.tp.others")) {
                    throw new TranslatableException("noPerm", "essentials.tp.others");
                }
                if (!user.isAuthorized("essentials.tp.position")) {
                    throw new TranslatableException("noPerm", "essentials.tp.position");
                }
                final User target2 = ess.matchUser(server, user, args[0], user.canInteractVanished(), false);
                final double x = args[1].startsWith("~") ? target2.getLocation().getX() + (args[1].length() > 1 ? Double.parseDouble(args[1].substring(1)) : 0) : Double.parseDouble(args[1]);
                final double y = args[2].startsWith("~") ? target2.getLocation().getY() + (args[2].length() > 1 ? Double.parseDouble(args[2].substring(1)) : 0) : Double.parseDouble(args[2]);
                final double z = args[3].startsWith("~") ? target2.getLocation().getZ() + (args[3].length() > 1 ? Double.parseDouble(args[3].substring(1)) : 0) : Double.parseDouble(args[3]);
                if (x > 30000000 || y > 30000000 || z > 30000000 || x < -30000000 || y < -30000000 || z < -30000000) {
                    throw new NotEnoughArgumentsException(user.playerTl("teleportInvalidLocation"));
                }
                final Location locposother = new Location(target2.getWorld(), x, y, z, target2.getLocation().getYaw(), target2.getLocation().getPitch());
                if (!target2.isTeleportEnabled()) {
                    throw new TranslatableException("teleportDisabled", target2.getDisplayName());
                }
                user.sendTl("teleporting", locposother.getWorld().getName(), locposother.getBlockX(), locposother.getBlockY(), locposother.getBlockZ());
                target2.getAsyncTeleport().now(locposother, false, TeleportCause.COMMAND, future);
                future.thenAccept(success -> {
                    if (success) {
                        target2.sendTl("teleporting", locposother.getWorld().getName(), locposother.getBlockX(), locposother.getBlockY(), locposother.getBlockZ());
                    }
                });
                break;
            case 2:
            default:
                if (!user.isAuthorized("essentials.tp.others")) {
                    throw new TranslatableException("noPerm", "essentials.tp.others");
                }
                final User target = ess.matchUser(server, user, args[0], user.canInteractVanished(), false);
                final User toPlayer = ess.matchUser(server, user, args[1], user.canInteractVanished(), false);
                if (!target.isTeleportEnabled()) {
                    throw new TranslatableException("teleportDisabled", target.getDisplayName());
                }
                if (!toPlayer.isTeleportEnabled()) {
                    throw new TranslatableException("teleportDisabled", toPlayer.getDisplayName());
                }
                if (target.getWorld() != toPlayer.getWorld() && ess.getSettings().isWorldTeleportPermissions() && !user.isAuthorized("essentials.worlds." + toPlayer.getWorld().getName())) {
                    throw new TranslatableException("noPerm", "essentials.worlds." + toPlayer.getWorld().getName());
                }
                target.sendTl("teleportAtoB", user.getDisplayName(), toPlayer.getDisplayName());
                target.getAsyncTeleport().now(toPlayer.getBase(), false, TeleportCause.COMMAND, future);
                break;
        }
    }

    private void runConsole(final Server server, final CommandSource sender, final String[] args) throws Exception {
        if (args.length < 2) {
            throw new NotEnoughArgumentsException();
        }

        final User target = ess.matchUser(server, null, args[0], true, false);
        if (args.length == 2) {
            final User toPlayer = ess.matchUser(server, null, args[1], true, false);
            target.sendTl("teleportAtoB", Console.displayName(), toPlayer.getDisplayName());
            target.getAsyncTeleport().now(toPlayer.getBase(), false, TeleportCause.COMMAND, exceptionFuture(sender));
        } else if (args.length > 3) {
            final double x = args[1].startsWith("~") ? target.getLocation().getX() + (args[1].length() > 1 ? Double.parseDouble(args[1].substring(1)) : 0) : Double.parseDouble(args[1]);
            final double y = args[2].startsWith("~") ? target.getLocation().getY() + (args[2].length() > 1 ? Double.parseDouble(args[2].substring(1)) : 0) : Double.parseDouble(args[2]);
            final double z = args[3].startsWith("~") ? target.getLocation().getZ() + (args[3].length() > 1 ? Double.parseDouble(args[3].substring(1)) : 0) : Double.parseDouble(args[3]);
            if (x > 30000000 || y > 30000000 || z > 30000000 || x < -30000000 || y < -30000000 || z < -30000000) {
                throw new NotEnoughArgumentsException(sender.tl("teleportInvalidLocation"));
            }
            final Location loc = new Location(target.getWorld(), x, y, z, target.getLocation().getYaw(), target.getLocation().getPitch());
            sender.sendTl("teleporting", loc.getWorld().getName(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
            final CompletableFuture<Boolean> future = exceptionFuture(sender);
            target.getAsyncTeleport().now(loc, false, TeleportCause.COMMAND, future);
            future.thenAccept(success -> {
                if (success) {
                    target.sendTl("teleporting", loc.getWorld().getName(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
                }
            });
        } else {
            throw new NotEnoughArgumentsException();
        }
    }

    @CustomSuggestion
    public @interface TpSuggestions {
    }

    @TpSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        if (args.length == 1 || (args.length == 2 && (!sender.isPlayer() || sender.isAuthorized("essentials.tp.others")))) {
            final SuggestionsBuilder playerBuilder = args.length == 1 ? builder : builder.createOffset(builder.getStart() + args[0].length() + 1);
            for (final User user : essentials.getOnlineUsers()) {
                if (essentials.canInteractWith(sender, user)) {
                    playerBuilder.suggest(user.getName());
                }
            }
            return playerBuilder.buildFuture();
        }
        return builder.buildFuture();
    }
}
