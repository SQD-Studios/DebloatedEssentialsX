package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Trade;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.FloatUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("tppos")
@Aliases("etppos")
@Permission("essentials.tppos")
public class Commandtppos {
    private final Essentials ess;

    public Commandtppos(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @TpposSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            final boolean selfTeleport = sender.isPlayer();
            final int offset = selfTeleport ? 0 : 1;
            final User user;
            if (selfTeleport) {
                user = ess.getUser(sender.getPlayer());
                if (args.length < 3) {
                    throw new NotEnoughArgumentsException();
                }
            } else {
                if (args.length < 4) {
                    throw new NotEnoughArgumentsException();
                }
                final List<Player> players = ess.getServer().matchPlayer(args[0]);
                if (players.isEmpty()) {
                    throw new PlayerNotFoundException();
                }
                user = ess.getUser(players.get(0));
            }

            final Location currentLocation = user.getLocation();
            final double x = parseCoordinate(args[offset], currentLocation.getX());
            final double y = parseCoordinate(args[offset + 1], currentLocation.getY());
            final double z = parseCoordinate(args[offset + 2], currentLocation.getZ());
            final Location location = new Location(user.getWorld(), x, y, z, currentLocation.getYaw(), currentLocation.getPitch());
            final int remainingArgs = args.length - offset;
            if (remainingArgs == 4) {
                setWorld(ess, user, location, args[offset + 3], selfTeleport);
            } else if (remainingArgs > 4) {
                location.setYaw((FloatUtil.parseFloat(args[offset + 3]) + 360) % 360);
                location.setPitch(FloatUtil.parseFloat(args[offset + 4]));
                if (remainingArgs > 5) {
                    setWorld(ess, user, location, args[offset + 5], selfTeleport);
                }
            }

            if (Math.abs(x) > 30_000_000 || Math.abs(y) > 30_000_000 || Math.abs(z) > 30_000_000) {
                throw new NotEnoughArgumentsException(sender.tl("teleportInvalidLocation"));
            }

            final Trade charge = selfTeleport ? new Trade("tppos", ess) : null;
            if (charge != null) {
                charge.isAffordableFor(user);
                user.sendTl("teleporting", location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
            } else {
                sender.sendTl("teleporting", location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
                user.sendTl("teleporting", location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
            }

            final CompletableFuture<Boolean> future = new CompletableFuture<>();
            future.exceptionally(exception -> {
                ess.showError(sender, exception, "tppos");
                return false;
            });
            user.getAsyncTeleport().teleport(location, charge, TeleportCause.COMMAND, future);
        } catch (final Exception exception) {
            ess.showError(sender, exception, "tppos");
        }
    }

    private static double parseCoordinate(final String value, final double current) {
        return value.startsWith("~") ? current + (value.length() > 1 ? Double.parseDouble(value.substring(1)) : 0) : Double.parseDouble(value);
    }

    private static void setWorld(final Essentials essentials, final User user, final Location location, final String name, final boolean checkPermission) throws Exception {
        final World world = essentials.getWorld(name);
        if (checkPermission && user.getWorld() != world && essentials.getSettings().isWorldTeleportPermissions()
            && !user.isAuthorized("essentials.worlds." + world.getName())) {
            throw new TranslatableException("noPerm", "essentials.worlds." + world.getName());
        }
        location.setWorld(world);
    }

    @CustomSuggestion
    public @interface TpposSuggestions {
    }

    @TpposSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        final int count = args.length;
        final SuggestionsBuilder currentBuilder = builder.createOffset(builder.getStart() + argumentOffset(args));

        if (!sender.isPlayer() && count == 1) {
            for (final User user : essentials.getOnlineUsers()) {
                if (essentials.canInteractWith(sender, user)) {
                    currentBuilder.suggest(user.getName());
                }
            }
        } else {
            final int coordinateCount = sender.isPlayer() ? 3 : 4;
            if (count >= 1 + (sender.isPlayer() ? 0 : 1) && count <= coordinateCount) {
                currentBuilder.suggest("~0");
            } else if (count == coordinateCount + 1 || count == coordinateCount + 2) {
                currentBuilder.suggest("0");
            } else if (count == coordinateCount + 3) {
                for (final World world : essentials.getServer().getWorlds()) {
                    currentBuilder.suggest(world.getName());
                }
            }
        }
        return currentBuilder.buildFuture();
    }

    private static int argumentOffset(final String[] args) {
        int offset = 0;
        for (int i = 0; i < args.length - 1; i++) {
            offset += args[i].length() + 1;
        }
        return offset;
    }
}
