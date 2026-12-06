package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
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
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("weather")
@Aliases({"eweather", "sky", "esky"})
@Permission("essentials.weather")
public class Commandweather {
    private final Essentials essentials;

    public Commandweather(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(essentials, sender, "weather", null, null, null, null);
    }

    @Executes
    void run(final CommandSender sender, @WorldOrWeatherSuggestions @StringArg(WORD) final String firstArgument) {
        execute(essentials, sender, "weather", null, firstArgument, null, null);
    }

    @Executes
    void run(final CommandSender sender, @WorldOrWeatherSuggestions @StringArg(WORD) final String firstArgument, @WeatherOrDurationSuggestions @StringArg(WORD) final String secondArgument) {
        execute(essentials, sender, "weather", null, firstArgument, secondArgument, null);
    }

    @Executes
    void run(final CommandSender sender, @WorldOrWeatherSuggestions @StringArg(WORD) final String firstArgument, @WeatherOrDurationSuggestions @StringArg(WORD) final String secondArgument, @DurationSuggestions @StringArg(WORD) final String thirdArgument) {
        execute(essentials, sender, "weather", null, firstArgument, secondArgument, thirdArgument);
    }

    static void execute(final Essentials essentials, final CommandSender sender, final String commandName, final String defaultWeather, final String firstArgument, final String secondArgument, final String thirdArgument) {
        essentials.recordCommand(commandName);
        final CommandSource source = new CommandSource(essentials, sender);
        try {
            if (sender instanceof Player player) {
                final String weather = firstArgument == null ? defaultWeather : firstArgument;
                if (weather == null) {
                    throw new NotEnoughArgumentsException();
                }
                final User user = essentials.getUser(player);
                final boolean storm = weather.equalsIgnoreCase("storm");
                final World world = user.getWorld();
                if (secondArgument != null) {
                    world.setStorm(storm);
                    world.setWeatherDuration(Integer.parseInt(secondArgument) * 20);
                    user.sendTl(storm ? "weatherStormFor" : "weatherSunFor", world.getName(), secondArgument);
                } else {
                    world.setStorm(storm);
                    user.sendTl(storm ? "weatherStorm" : "weatherSun", world.getName());
                }
                return;
            }

            if (firstArgument == null || secondArgument == null) {
                throw new Exception("When running from console, usage is: /" + commandName + " <world> <storm/sun> [duration]");
            }

            final World world = essentials.getServer().getWorld(firstArgument);
            if (world == null) {
                throw new TranslatableException("weatherInvalidWorld", firstArgument);
            }

            final boolean storm = secondArgument.equalsIgnoreCase("storm");
            world.setStorm(storm);
            if (thirdArgument != null) {
                world.setWeatherDuration(Integer.parseInt(thirdArgument) * 20);
                source.sendTl(storm ? "weatherStormFor" : "weatherSunFor", world.getName(), thirdArgument);
            } else {
                source.sendTl(storm ? "weatherStorm" : "weatherSun", world.getName());
            }
        } catch (final Exception exception) {
            essentials.showError(source, exception, commandName);
        }
    }

    @CustomSuggestion
    public @interface WorldOrWeatherSuggestions {
    }

    @WorldOrWeatherSuggestions
    public static CompletableFuture<Suggestions> suggestWorldOrWeather(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        if (sender instanceof Player) {
            builder.suggest("storm").suggest("sun");
        } else {
            final Essentials essentials = (Essentials) Bukkit.getPluginManager().getPlugin("Essentials");
            if (essentials != null) {
                for (final World world : essentials.getServer().getWorlds()) {
                    builder.suggest(world.getName());
                }
            }
        }
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface WeatherOrDurationSuggestions {
    }

    @WeatherOrDurationSuggestions
    public static CompletableFuture<Suggestions> suggestWeatherOrDuration(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        if (context.getSource().getSender() instanceof Player) {
            CommandSuggestionUtil.COMMON_DURATIONS.forEach(builder::suggest);
        } else {
            builder.suggest("storm").suggest("sun");
        }
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface DurationSuggestions {
    }

    @DurationSuggestions
    public static CompletableFuture<Suggestions> suggestDuration(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        CommandSuggestionUtil.COMMON_DURATIONS.forEach(builder::suggest);
        return builder.buildFuture();
    }
}
