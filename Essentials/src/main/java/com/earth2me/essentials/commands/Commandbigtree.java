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

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("bigtree")
@Aliases({"ebigtree", "largetree", "elargetree"})
@Permission("essentials.bigtree")
public class Commandbigtree {
    private final Essentials essentials;

    public Commandbigtree(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player, @BigTreeSuggestions @StringArg(WORD) final String type) {
        essentials.recordCommand("bigtree");
        final User user = essentials.getUser(player);
        try {
            final TreeType tree;
            if (type.equalsIgnoreCase("redwood")) {
                tree = TreeType.TALL_REDWOOD;
            } else if (type.equalsIgnoreCase("tree")) {
                tree = TreeType.BIG_TREE;
            } else if (type.equalsIgnoreCase("jungle")) {
                tree = TreeType.JUNGLE;
            } else if (type.equalsIgnoreCase("darkoak")) {
                tree = TreeType.DARK_OAK;
            } else {
                throw new NotEnoughArgumentsException();
            }

            final Location location = LocationUtil.getTarget(user.getBase(), essentials.getSettings().getMaxTreeCommandRange()).add(0, 1, 0);
            if (location.getBlock().getType().isSolid() || !user.getWorld().generateTree(location, tree)) {
                throw new TranslatableException("bigTreeFailure");
            }
            user.sendTl("bigTreeSuccess");
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "bigtree");
        }
    }

    @CustomSuggestion
    public @interface BigTreeSuggestions {
    }

    @BigTreeSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestTreeTypes(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        builder.suggest("redwood");
        builder.suggest("tree");
        builder.suggest("jungle");
        builder.suggest("darkoak");
        return builder.buildFuture();
    }
}
