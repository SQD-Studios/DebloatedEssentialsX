package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.CommonPlaceholders;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("thunder")
@Aliases("ethunder")
@Permission("essentials.thunder")
public class Commandthunder {
    private final Essentials essentials;

    public Commandthunder(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player, @ThunderStateSuggestions @StringArg(WORD) final String state) {
        setThunder(player, state, null);
    }

    @Executes
    void runWithDuration(final @Executor Player player, @ThunderStateSuggestions @StringArg(WORD) final String state,
                         @ThunderDurationSuggestions @StringArg(WORD) final String duration) {
        setThunder(player, state, duration);
    }

    private void setThunder(final Player player, final String state, final String duration) {
        essentials.recordCommand("thunder");
        final User user = essentials.getUser(player);
        final World world = user.getWorld();
        final boolean setThunder = state.equalsIgnoreCase("true");
        world.setThundering(setThunder);

        if (duration == null) {
            user.sendTl("thunder", CommonPlaceholders.enableDisable(user.getSource(), setThunder));
            return;
        }

        try {
            final int durationSeconds = Integer.parseInt(duration);
            world.setThunderDuration(durationSeconds * 20);
            user.sendTl("thunderDuration", CommonPlaceholders.enableDisable(user.getSource(), setThunder), durationSeconds);
        } catch (final NumberFormatException exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "thunder");
        }
    }

    @CustomSuggestion
    public @interface ThunderStateSuggestions {
    }

    @ThunderStateSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestStates(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        builder.suggest("true");
        builder.suggest("false");
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface ThunderDurationSuggestions {
    }

    @ThunderDurationSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestDurations(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        CommandSuggestionUtil.COMMON_DATE_DIFFS.forEach(builder::suggest);
        return builder.buildFuture();
    }
}
