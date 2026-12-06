package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.utils.DescParseTickFormat;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("ptime")
@Aliases({"playertime", "eplayertime", "eptime"})
@Permission("essentials.ptime")
public class Commandptime {
    private static final List<String> GET_ALIASES = Arrays.asList("get", "list", "show", "display");
    private final Essentials essentials;

    public Commandptime(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @TimeSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender sender, final String arguments) {
        final CommandSource source = new CommandSource(essentials, sender);
        essentials.recordCommand("ptime");
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            if (args.length == 0 || GET_ALIASES.contains(args[0].toLowerCase(Locale.ENGLISH))) {
                if (args.length > 1) {
                    if (args[1].equals("*") || args[1].equals("**")) {
                        source.sendTl("pTimePlayers");
                    }
                    for (final User user : CommandTargetUtil.onlineUsers(essentials, source, args[1])) {
                        getUserTime(source, user);
                    }
                    return;
                }

                if (args.length == 1 || source.isPlayer()) {
                    if (source.isPlayer()) {
                        getUserTime(source, essentials.getUser((Player) sender));
                        return;
                    }
                    throw new NotEnoughArgumentsException();
                }

                if (essentials.getOnlinePlayers().size() > 1) {
                    source.sendTl("pTimePlayers");
                }
                for (final User user : essentials.getOnlineUsers()) {
                    getUserTime(source, user);
                }
                return;
            }

            if (args.length > 1 && !source.isAuthorized("essentials.ptime.others") && !args[1].equalsIgnoreCase(source.getSelfSelector())) {
                source.sendTl("pTimeOthersPermission");
                return;
            }

            String time = args[0];
            final boolean fixed = time.startsWith("@");
            if (fixed) {
                time = time.substring(1);
            }

            final Long ticks;
            if (DescParseTickFormat.meansReset(time)) {
                ticks = null;
            } else {
                try {
                    ticks = DescParseTickFormat.parse(time);
                } catch (final NumberFormatException exception) {
                    throw new NotEnoughArgumentsException(exception);
                }
            }

            final String target = args.length > 1 ? args[1] : source.getSelfSelector();
            final StringJoiner joiner = new StringJoiner(", ");
            for (final User user : CommandTargetUtil.onlineUsers(essentials, source, target)) {
                setUserTime(user, ticks, !fixed);
                joiner.add(user.getName());
            }

            if (ticks == null) {
                source.sendTl("pTimeReset", joiner.toString());
            } else {
                final String formattedTime = DescParseTickFormat.format(ticks);
                source.sendTl(fixed ? "pTimeSetFixed" : "pTimeSet", AdventureUtil.parsed(formattedTime), joiner.toString());
            }
        } catch (final Exception exception) {
            essentials.showError(source, exception, "ptime");
        }
    }

    private static void getUserTime(final CommandSource sender, final User user) {
        if (user.getBase().getPlayerTimeOffset() == 0) {
            sender.sendTl("pTimeNormal", user.getName());
        } else {
            final String time = DescParseTickFormat.format(user.getBase().getPlayerTime());
            sender.sendTl(user.getBase().isPlayerTimeRelative() ? "pTimeCurrent" : "pTimeCurrentFixed", user.getName(), AdventureUtil.parsed(time));
        }
    }

    private static void setUserTime(final User user, final Long ticks, final boolean relative) {
        if (ticks == null) {
            user.getBase().resetPlayerTime();
            return;
        }

        final World world = user.getWorld();
        long time = user.getBase().getPlayerTime();
        time -= time % DescParseTickFormat.ticksPerDay;
        time += DescParseTickFormat.ticksPerDay + ticks;
        if (relative) {
            time -= world.getTime();
        }
        user.getBase().setPlayerTime(time, relative);
    }

    @CustomSuggestion
    public @interface TimeSuggestions {
    }

    @TimeSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        final CommandSource source = new CommandSource(essentials, sender);
        final String input = context.getInput().substring(builder.getStart());
        final String[] args = input.split("\\s+", -1);
        if (args.length == 1) {
            builder.suggest("get").suggest("reset").suggest("sunrise").suggest("day").suggest("morning").suggest("noon");
            builder.suggest("afternoon").suggest("sunset").suggest("night").suggest("midnight");
        } else if (args.length == 2 && (GET_ALIASES.contains(args[0].toLowerCase(Locale.ENGLISH)) || !source.isPlayer() || source.isAuthorized("essentials.ptime.others"))) {
            CommandTargetUtil.suggestOnlineUsers(essentials, source, builder);
        }
        return builder.buildFuture();
    }
}
