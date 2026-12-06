package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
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
import org.bukkit.WeatherType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("pweather")
@Aliases({"playerweather", "eplayerweather", "epweather"})
@Permission("essentials.pweather")
public class Commandpweather {
    private static final List<String> GET_ALIASES = Arrays.asList("get", "list", "show", "display");
    private static final Map<String, WeatherType> WEATHER_ALIASES = new HashMap<>();
    private final Essentials essentials;

    static {
        WEATHER_ALIASES.put("sun", WeatherType.CLEAR);
        WEATHER_ALIASES.put("clear", WeatherType.CLEAR);
        WEATHER_ALIASES.put("storm", WeatherType.DOWNFALL);
        WEATHER_ALIASES.put("thunder", WeatherType.DOWNFALL);
    }

    public Commandpweather(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @WeatherSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender sender, final String arguments) {
        final CommandSource source = new CommandSource(essentials, sender);
        essentials.recordCommand("pweather");
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            if (args.length == 0 || GET_ALIASES.contains(args[0].toLowerCase(Locale.ENGLISH))) {
                if (args.length > 1) {
                    if (args[1].equals("*") || args[1].equals("**")) {
                        source.sendTl("pWeatherPlayers");
                    }
                    for (final User user : CommandTargetUtil.onlineUsers(essentials, source, args[1])) {
                        getUserWeather(source, user);
                    }
                    return;
                }

                if (args.length == 1 || source.isPlayer()) {
                    if (source.isPlayer()) {
                        getUserWeather(source, essentials.getUser((Player) sender));
                        return;
                    }
                    throw new NotEnoughArgumentsException();
                }

                if (essentials.getOnlinePlayers().size() > 1) {
                    source.sendTl("pWeatherPlayers");
                }
                for (final User user : essentials.getOnlineUsers()) {
                    getUserWeather(source, user);
                }
                return;
            }

            if (args.length > 1 && !source.isAuthorized("essentials.pweather.others") && !args[1].equalsIgnoreCase(source.getSelfSelector())) {
                source.sendTl("pWeatherOthersPermission");
                return;
            }

            final String weather = args[0].toLowerCase(Locale.ENGLISH);
            if (!WEATHER_ALIASES.containsKey(weather) && !weather.equals("reset")) {
                throw new NotEnoughArgumentsException(source.tl("pWeatherInvalidAlias"));
            }

            final String target = args.length > 1 ? args[1] : source.getSelfSelector();
            final StringJoiner joiner = new StringJoiner(", ");
            for (final User user : CommandTargetUtil.onlineUsers(essentials, source, target)) {
                setUserWeather(user, weather);
                joiner.add(user.getName());
            }

            if (weather.equals("reset")) {
                source.sendTl("pWeatherReset", joiner.toString());
                return;
            }
            source.sendTl("pWeatherSet", weather, joiner.toString());
        } catch (final Exception exception) {
            essentials.showError(source, exception, "pweather");
        }
    }

    private static void getUserWeather(final CommandSource sender, final User user) {
        if (user.getBase().getPlayerWeather() == null) {
            sender.sendTl("pWeatherNormal", user.getName());
        } else {
            sender.sendTl("pWeatherCurrent", user.getName(), user.getBase().getPlayerWeather().toString().toLowerCase(Locale.ENGLISH));
        }
    }

    private static void setUserWeather(final User user, final String weatherType) {
        if (weatherType.equals("reset")) {
            user.getBase().resetPlayerWeather();
        } else {
            user.getBase().setPlayerWeather(WEATHER_ALIASES.get(weatherType));
        }
    }

    @CustomSuggestion
    public @interface WeatherSuggestions {
    }

    @WeatherSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        final CommandSource source = new CommandSource(essentials, sender);
        final String input = context.getInput().substring(builder.getStart());
        final String[] args = input.split("\\s+", -1);
        if (args.length == 1) {
            builder.suggest("get").suggest("reset").suggest("storm").suggest("sun");
        } else if (args.length == 2 && (GET_ALIASES.contains(args[0].toLowerCase(Locale.ENGLISH)) || source.isAuthorized("essentials.pweather.others"))) {
            CommandTargetUtil.suggestOnlineUsers(essentials, source, builder);
        }
        return builder.buildFuture();
    }
}
