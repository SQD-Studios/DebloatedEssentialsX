package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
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

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("settpr")
@Aliases({"esettpr", "settprandom", "esettprandom"})
@Permission("essentials.settpr")
public class Commandsettpr {
    private final Essentials essentials;

    public Commandsettpr(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void set(final @Executor Player player, @TprSuggestions @StringArg(GREEDY) final String arguments) {
        essentials.recordCommand("settpr");
        final User user = essentials.getUser(player);
        try {
            final String[] args = arguments.trim().split("\\s+");
            if (args.length < 2) {
                throw new NotEnoughArgumentsException();
            }
            final String world = args[0];
            final String operation = args[1];
            final var randomTeleport = essentials.getRandomTeleport();
            if ("center".equalsIgnoreCase(operation)) {
                randomTeleport.setCenter(world, user.getLocation());
                user.sendTl("settpr");
            } else if (args.length > 2) {
                if ("minrange".equalsIgnoreCase(operation)) {
                    randomTeleport.setMinRange(world, Double.parseDouble(args[2]));
                } else if ("maxrange".equalsIgnoreCase(operation)) {
                    randomTeleport.setMaxRange(world, Double.parseDouble(args[2]));
                }
                user.sendTl("settprValue", operation.toLowerCase(), args[2].toLowerCase());
            } else {
                throw new NotEnoughArgumentsException();
            }
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "settpr");
        }
    }

    @CustomSuggestion
    public @interface TprSuggestions {
    }

    @TprSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestTpr(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final String[] args = builder.getRemaining().split(" ", -1);
        if (args.length == 1) {
            for (final World world : context.getSource().getSender().getServer().getWorlds()) {
                builder.suggest(world.getName());
            }
        } else if (args.length == 2) {
            builder.suggest(args[0] + " center");
            builder.suggest(args[0] + " minrange");
            builder.suggest(args[0] + " maxrange");
        }
        return builder.buildFuture();
    }
}
