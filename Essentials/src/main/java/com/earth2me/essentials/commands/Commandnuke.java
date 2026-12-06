package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("nuke")
@Permission("essentials.nuke")
public class Commandnuke {
    private final Essentials essentials;

    public static final String NUKE_META_KEY = "ess_tnt_proj";

    public Commandnuke(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void runAll(final CommandSender sender) {
        essentials.recordCommand("nuke");
        rainNukes(essentials.getOnlineUsers());
    }

    @Executes
    void runTargets(final CommandSender sender, @NukePlayerSuggestions @StringArg(GREEDY) final String playerNames) {
        essentials.recordCommand("nuke");
        final User sourceUser = sender instanceof Player ? essentials.getUser((Player) sender) : null;
        final boolean canSeeVanished = sourceUser == null || sourceUser.canInteractVanished();
        final List<User> targets = new ArrayList<>();
        try {
            for (final String playerName : playerNames.trim().split("\\s+")) {
                targets.add(essentials.matchUser(essentials.getServer(), sourceUser, playerName, canSeeVanished, false));
            }
        } catch (final PlayerNotFoundException exception) {
            essentials.showError(new CommandSource(essentials, sender), exception, "nuke");
            return;
        }
        rainNukes(targets);
    }

    private void rainNukes(final Iterable<User> targets) {
        for (final User user : targets) {
            user.sendTl("nuke");
            final Location loc = user.getLocation();
            final World world = loc.getWorld();
            if (world != null) {
                for (int x = -10; x <= 10; x += 5) {
                    for (int z = -10; z <= 10; z += 5) {
                        final TNTPrimed entity = world.spawn(new Location(world, loc.getBlockX() + x, world.getHighestBlockYAt(loc) + 64, loc.getBlockZ() + z), TNTPrimed.class);
                        entity.setMetadata(NUKE_META_KEY, new FixedMetadataValue(essentials, true));
                    }
                }
            }
        }
    }

    @CustomSuggestion
    public @interface NukePlayerSuggestions {
    }

    @NukePlayerSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        final String remaining = builder.getRemaining();
        final int lastSpace = remaining.lastIndexOf(' ');
        final com.mojang.brigadier.suggestion.SuggestionsBuilder suggestions = builder.createOffset(builder.getStart() + lastSpace + 1);
        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (!(sender instanceof Player) || ((Player) sender).canSee(player)) {
                suggestions.suggest(player.getName());
            }
        }
        return suggestions.buildFuture();
    }
}
