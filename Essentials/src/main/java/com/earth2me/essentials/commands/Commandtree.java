package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.LocationUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import net.ess3.api.TranslatableException;
import org.bukkit.Location;
import org.bukkit.TreeType;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("tree")
@Aliases("etree")
@Permission("essentials.tree")
public class Commandtree {
    private final Essentials essentials;

    public Commandtree(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player, @TreeSuggestions @StringArg(WORD) final String type) {
        essentials.recordCommand("tree");
        final User user = essentials.getUser(player);
        try {
            TreeType tree = null;
            for (final TreeType treeType : TreeType.values()) {
                if (treeType.name().replace("_", "").equalsIgnoreCase(type)) {
                    tree = treeType;
                    break;
                }
            }
            if (type.equalsIgnoreCase("jungle")) {
                tree = TreeType.SMALL_JUNGLE;
            }
            if (tree == null) {
                throw new NotEnoughArgumentsException();
            }

            final Location location = LocationUtil.getTarget(user.getBase(), essentials.getSettings().getMaxTreeCommandRange()).add(0, 1, 0);
            if (location.getBlock().getType().isSolid()) {
                throw new TranslatableException("treeFailure");
            }

            if (user.getWorld().generateTree(location, tree)) {
                user.sendTl("treeSpawned");
            } else {
                user.sendTl("treeFailure");
            }
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "tree");
        }
    }

    @CustomSuggestion
    public @interface TreeSuggestions {
    }

    @TreeSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestTreeTypes(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        for (final TreeType treeType : TreeType.values()) {
            builder.suggest(treeType.name().toLowerCase(Locale.ENGLISH).replace("_", ""));
        }
        return builder.buildFuture();
    }
}
