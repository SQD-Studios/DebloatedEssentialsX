package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("rain")
@Aliases("erain")
@Permission("essentials.weather")
public class Commandrain {
    private final Essentials essentials;

    public Commandrain(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        Commandweather.execute(essentials, sender, "rain", "storm", null, null, null);
    }

    @Executes
    void run(final CommandSender sender, @Commandweather.WorldOrWeatherSuggestions @StringArg(WORD) final String firstArgument) {
        Commandweather.execute(essentials, sender, "rain", "storm", firstArgument, null, null);
    }

    @Executes
    void run(final CommandSender sender, @Commandweather.WorldOrWeatherSuggestions @StringArg(WORD) final String firstArgument, @Commandweather.WeatherOrDurationSuggestions @StringArg(WORD) final String secondArgument) {
        Commandweather.execute(essentials, sender, "rain", "storm", firstArgument, secondArgument, null);
    }

    @Executes
    void run(final CommandSender sender, @Commandweather.WorldOrWeatherSuggestions @StringArg(WORD) final String firstArgument, @Commandweather.WeatherOrDurationSuggestions @StringArg(WORD) final String secondArgument, @Commandweather.DurationSuggestions @StringArg(WORD) final String thirdArgument) {
        Commandweather.execute(essentials, sender, "rain", "storm", firstArgument, secondArgument, thirdArgument);
    }
}