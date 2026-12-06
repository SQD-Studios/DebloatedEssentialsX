package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.utils.DescParseTickFormat;
import com.earth2me.essentials.utils.NumberUtil;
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
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("time")
@Aliases("etime")
@Permission("essentials.time")
public class Commandtime {
    private static final List<String> SUB_COMMANDS = Arrays.asList("add", "set");
    private static final List<String> TIME_NAMES = Arrays.asList("sunrise", "day", "morning", "noon", "afternoon", "sunset", "night", "midnight");
    private static final List<String> TIME_NUMBERS = Arrays.asList("1000", "2000", "3000", "4000", "5000");
    private final Essentials essentials;

    public Commandtime(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(essentials, sender, null, null, "time");
    }

    @Executes
    void run(final CommandSender sender, @TimeSuggestions @StringArg(GREEDY) final String arguments) {
        execute(essentials, sender, arguments, null, "time");
    }

    static void execute(final Essentials essentials, final CommandSender commandSender, final String arguments, final String preset, final String commandLabel) {
        essentials.recordCommand("time");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            final Server server = essentials.getServer();
            final long timeTick;
            final Set<World> worlds;
            boolean add = false;
            if (arguments == null && preset != null) {
                timeTick = DescParseTickFormat.parse(preset);
                worlds = getWorlds(server, sender, null);
            } else if (arguments == null || arguments.trim().isEmpty()) {
                worlds = getWorlds(server, sender, null);
                getWorldsTime(essentials, sender, worlds);
                return;
            } else {
                final String[] args = arguments.trim().split("\\s+");
                if (args.length == 1) {
                    worlds = getWorlds(server, sender, null);
                    timeTick = parseTime(args[0]);
                } else if (args[0].equalsIgnoreCase("set") || args[0].equalsIgnoreCase("add")) {
                    add = args[0].equalsIgnoreCase("add");
                    timeTick = parseTime(args[1]);
                    worlds = getWorlds(server, sender, args.length > 2 ? args[2] : null);
                } else {
                    timeTick = parseTime(args[0]);
                    worlds = getWorlds(server, sender, args[1]);
                }
            }

            if (!sender.isAuthorized("essentials.time.set")) {
                throw new TranslatableException("timeSetPermission");
            }

            for (final World world : worlds) {
                if (!canUpdateWorld(essentials, sender, world)) {
                    final Player player = sender.getPlayer();
                    throw new TranslatableException("timeSetWorldPermission", player == null ? world.getName() : player.getWorld().getName());
                }
            }

            final StringJoiner joiner = new StringJoiner(", ");
            for (final World world : worlds) {
                final Map<Player, Long> ptimePlayers = new HashMap<>();
                for (final Player player : world.getPlayers()) {
                    if (player.getPlayerTimeOffset() != 0 && player.isPlayerTimeRelative()) {
                        ptimePlayers.put(player, player.getPlayerTime());
                    }
                }

                long time = world.getTime();
                if (!add) {
                    time -= time % DescParseTickFormat.ticksPerDay;
                }
                world.setTime(time + (add ? 0 : DescParseTickFormat.ticksPerDay) + timeTick);

                final long newWorldTime = world.getTime();
                for (final Map.Entry<Player, Long> entry : ptimePlayers.entrySet()) {
                    entry.getKey().setPlayerTime(entry.getValue() - newWorldTime, true);
                }

                joiner.add(world.getName());
            }

            sender.sendTl(add ? "timeWorldAdd" : "timeWorldSet", DescParseTickFormat.formatTicks(timeTick), joiner.toString());
        } catch (final Exception exception) {
            essentials.showError(sender, exception, commandLabel);
        }
    }

    private static long parseTime(final String value) throws NotEnoughArgumentsException {
        try {
            return DescParseTickFormat.parse(NumberUtil.isInt(value) ? value + "t" : value);
        } catch (final NumberFormatException exception) {
            throw new NotEnoughArgumentsException(exception);
        }
    }

    private static void getWorldsTime(final Essentials essentials, final CommandSource sender, final Collection<World> worlds) {
        if (worlds.size() == 1) {
            final Iterator<World> iter = worlds.iterator();
            sender.sendComponent(essentials.getAdventureFacet().deserializeMiniMessage(DescParseTickFormat.format(iter.next().getTime())));
            return;
        }

        for (final World world : worlds) {
            sender.sendTl("timeWorldCurrent", world.getName(), AdventureUtil.parsed(DescParseTickFormat.format(world.getTime())));
        }
    }

    private static Set<World> getWorlds(final Server server, final CommandSource sender, final String selector) throws Exception {
        final Set<World> worlds = new TreeSet<>(new WorldNameComparator());
        if (selector == null) {
            final Player player = sender.getPlayer();
            if (player != null) {
                worlds.add(player.getWorld());
            } else {
                worlds.addAll(server.getWorlds());
            }
            return worlds;
        }

        final World world = server.getWorld(selector);
        if (world != null) {
            worlds.add(world);
        } else if (selector.equalsIgnoreCase("*") || selector.equalsIgnoreCase("all")) {
            worlds.addAll(server.getWorlds());
        } else {
            throw new TranslatableException("invalidWorld");
        }
        return worlds;
    }

    private static boolean canUpdateAll(final Essentials essentials, final CommandSource sender) {
        return !essentials.getSettings().isWorldTimePermissions() || sender.isAuthorized("essentials.time.world.all");
    }

    private static boolean canUpdateWorld(final Essentials essentials, final CommandSource sender, final World world) {
        return canUpdateAll(essentials, sender) || sender.isAuthorized("essentials.time.world." + normalizeWorldName(world));
    }

    private static String normalizeWorldName(final World world) {
        return world.getName().toLowerCase().replaceAll("\\s+", "_");
    }

    @CustomSuggestion
    public @interface TimeSuggestions {
    }

    @TimeSuggestions
    public static CompletableFuture<Suggestions> suggestTimeArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender commandSender = context.getSource().getSender();
        final CommandSource sender = new CommandSource(essentials, commandSender);
        final String input = context.getInput().substring(builder.getStart());
        final String[] args = input.split("\\s+", -1);

        if (args.length == 1) {
            if (sender.isAuthorized("essentials.time.set")) {
                SUB_COMMANDS.forEach(builder::suggest);
            }
            return builder.buildFuture();
        }

        if (args.length == 2) {
            final SuggestionsBuilder timeBuilder = builder.createOffset(builder.getStart() + args[0].length() + 1);
            if (args[0].equalsIgnoreCase("set")) {
                TIME_NAMES.forEach(timeBuilder::suggest);
            } else if (args[0].equalsIgnoreCase("add")) {
                TIME_NUMBERS.forEach(timeBuilder::suggest);
            }
            return timeBuilder.buildFuture();
        }

        if (args.length >= 3 && (args[0].equalsIgnoreCase("set") || args[0].equalsIgnoreCase("add"))) {
            final int worldArgumentStart = builder.getStart() + args[0].length() + args[1].length() + 2;
            final SuggestionsBuilder worldBuilder = builder.createOffset(worldArgumentStart);
            for (final World world : essentials.getServer().getWorlds()) {
                if (sender.isAuthorized("essentials.time.world." + normalizeWorldName(world))) {
                    worldBuilder.suggest(world.getName());
                }
            }
            if (sender.isAuthorized("essentials.time.world.all")) {
                worldBuilder.suggest("*");
            }
            return worldBuilder.buildFuture();
        }

        return builder.buildFuture();
    }
}

class WorldNameComparator implements java.util.Comparator<World> {
    @Override
    public int compare(final World a, final World b) {
        return a.getName().compareTo(b.getName());
    }
}