package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Trade;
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
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("world")
@Aliases("eworld")
@Permission("essentials.world")
public class Commandworld {
    private final Essentials essentials;

    public Commandworld(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        teleport(player, null);
    }

    @Executes
    void run(final @Executor Player player, @WorldSuggestions @StringArg(WORD) final String worldName) {
        teleport(player, worldName);
    }

    private void teleport(final Player player, final String worldName) {
        essentials.recordCommand("world");
        final User user = essentials.getUser(player);
        try {
            final World world;
            if (worldName == null) {
                World nether = null;
                final List<World> worlds = essentials.getServer().getWorlds();
                for (final World candidate : worlds) {
                    if (candidate.getEnvironment() == World.Environment.NETHER) {
                        nether = candidate;
                        break;
                    }
                }
                if (nether == null) {
                    return;
                }
                world = user.getWorld() == nether ? worlds.get(0) : nether;
            } else {
                world = essentials.getWorld(worldName);
                if (world == null) {
                    user.sendTl("invalidWorld");
                    user.sendTl("possibleWorlds", essentials.getServer().getWorlds().size() - 1);
                    user.sendTl("typeWorldName");
                    return;
                }
            }

            if (essentials.getSettings().isWorldTeleportPermissions() && !user.isAuthorized("essentials.worlds." + world.getName())) {
                throw new TranslatableException("noPerm", "essentials.worlds." + world.getName());
            }

            final double factor;
            if (user.getWorld().getEnvironment() == World.Environment.NETHER && world.getEnvironment() == World.Environment.NORMAL) {
                factor = 8.0;
            } else if (user.getWorld().getEnvironment() == World.Environment.NORMAL && world.getEnvironment() == World.Environment.NETHER) {
                factor = 1.0 / 8.0;
            } else {
                factor = 1.0;
            }

            final Location location = user.getLocation();
            final Location target = new Location(world, location.getBlockX() * factor + .5, location.getBlockY(), location.getBlockZ() * factor + .5);
            final Trade charge = new Trade("world", essentials);
            charge.isAffordableFor(user);

            final CompletableFuture<Boolean> exceptionFuture = new CompletableFuture<>();
            exceptionFuture.exceptionally(exception -> {
                essentials.showError(user.getSource(), exception, "world");
                return false;
            });
            user.getAsyncTeleport().teleport(target, charge, TeleportCause.COMMAND, exceptionFuture);
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "world");
        }
    }

    @CustomSuggestion
    public @interface WorldSuggestions {
    }

    @WorldSuggestions
    public static CompletableFuture<Suggestions> suggestWorlds(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player player)) {
            return builder.buildFuture();
        }
        final User user = essentials.getUser(player);
        for (final World world : essentials.getServer().getWorlds()) {
            if (!essentials.getSettings().isWorldTeleportPermissions() || user.isAuthorized("essentials.worlds." + world.getName())) {
                builder.suggest(world.getName());
            }
        }
        return builder.buildFuture();
    }
}
