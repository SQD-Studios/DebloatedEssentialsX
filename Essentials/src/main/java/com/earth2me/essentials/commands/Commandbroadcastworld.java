package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.utils.FormatUtil;
import net.ess3.api.TranslatableException;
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
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("broadcastworld")
@Aliases({"bcw", "ebcw", "bcastw", "ebcastw", "ebroadcastworld", "shoutworld", "eshoutworld"})
@Permission("essentials.broadcastworld")
public class Commandbroadcastworld {
    private final Essentials essentials;

    public Commandbroadcastworld(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void broadcast(final CommandSender commandSender, @WorldSuggestions @StringArg(GREEDY) final String arguments) {
        essentials.recordCommand("broadcastworld");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            final String[] args = arguments.trim().split("\\s+");
            if (args.length < 2) {
                throw new NotEnoughArgumentsException();
            }

            final World world;
            final String name;
            final String message;
            if (commandSender instanceof Player player) {
                final User user = essentials.getUser(player);
                final World configuredWorld = essentials.getSettings().isAllowWorldInBroadcastworld() ? essentials.getWorld(args[0]) : null;
                if (configuredWorld == null) {
                    world = user.getWorld();
                    message = String.join(" ", args);
                } else {
                    world = configuredWorld;
                    message = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
                }
                name = user.getDisplayName();
            } else {
                world = essentials.getWorld(args[0]);
                if (world == null) {
                    throw new TranslatableException("invalidWorld");
                }
                message = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
                name = commandSender.getName();
            }

            if (message.isEmpty()) {
                throw new NotEnoughArgumentsException();
            }
            sendBroadcast(world, name, message);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "broadcastworld");
        }
    }

    private void sendBroadcast(final World world, final String name, final String message) {
        final String formatted = FormatUtil.replaceFormat(message).replace("\\n", "\n");
        essentials.broadcastTl(null, user -> !user.getBase().getWorld().equals(world), true, "broadcast",
                AdventureUtil.parsed(essentials.getAdventureFacet().legacyToMiniWithUrls(essentials.getAdventureFacet().escapeTags(formatted))),
                AdventureUtil.parsed(essentials.getAdventureFacet().legacyToMini(name)));
    }

    @CustomSuggestion
    public @interface WorldSuggestions {
    }

    @WorldSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestWorlds(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        if (!builder.getRemaining().contains(" ") && (!(sender instanceof Player)
                || JavaPlugin.getPlugin(Essentials.class).getSettings().isAllowWorldInBroadcastworld())) {
            for (final World world : sender.getServer().getWorlds()) {
                builder.suggest(world.getName());
            }
        }
        return builder.buildFuture();
    }
}
