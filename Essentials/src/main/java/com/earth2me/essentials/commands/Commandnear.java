package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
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
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("near")
@Aliases({"enear", "nearby", "enearby"})
@Permission("essentials.near")
public class Commandnear {
    private final Essentials essentials;

    public Commandnear(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void near(final CommandSender executor) {
        execute(executor, null, null);
    }

    @Executes
    void near(final CommandSender executor, @TargetSuggestions @StringArg(WORD) final String targetOrRadius) {
        execute(executor, targetOrRadius, null);
    }

    @Executes
    void near(final CommandSender executor, @TargetSuggestions @StringArg(WORD) final String targetOrRadius, @RadiusSuggestions @StringArg(WORD) final String radius) {
        execute(executor, targetOrRadius, radius);
    }

    private void execute(final CommandSender executor, final String firstArgument, final String secondArgument) {
        essentials.recordCommand("near");
        final CommandSource source = new CommandSource(essentials, executor);

        try {
            if (executor instanceof Player player) {
                executeForPlayer(source, essentials.getUser(player), firstArgument, secondArgument);
            } else {
                executeForConsole(source, firstArgument, secondArgument);
            }
        } catch (final Exception exception) {
            essentials.showError(source, exception, "near");
        }
    }

    private void executeForPlayer(final CommandSource source, final User sourceUser, final String firstArgument, final String secondArgument) {
        long maxRadius = essentials.getSettings().getNearRadius();
        if (maxRadius == 0) {
            maxRadius = 200;
        }

        long radius = maxRadius;
        User targetUser = null;
        if (firstArgument != null) {
            try {
                radius = Long.parseLong(firstArgument);
            } catch (final NumberFormatException exception) {
                try {
                    targetUser = essentials.matchUser(essentials.getServer(), sourceUser, firstArgument, sourceUser.canInteractVanished(), false);
                } catch (final Exception ignored) {
                }
            }
            if (secondArgument != null && targetUser != null) {
                try {
                    radius = Long.parseLong(secondArgument);
                } catch (final NumberFormatException ignored) {
                }
            }
        }

        radius = Math.abs(radius);
        if (radius > maxRadius && !sourceUser.isAuthorized("essentials.near.maxexempt")) {
            sourceUser.sendTl("radiusTooBig", maxRadius);
            radius = maxRadius;
        }

        if (targetUser == null || !sourceUser.isAuthorized("essentials.near.others")) {
            targetUser = sourceUser;
        }
        sourceUser.sendTl("nearbyPlayers", AdventureUtil.parsed(getLocal(source, sourceUser, targetUser, radius)));
    }

    private void executeForConsole(final CommandSource source, final String targetName, final String radiusArgument) throws Exception {
        if (targetName == null) {
            throw new NotEnoughArgumentsException();
        }

        final User targetUser = essentials.matchUser(essentials.getServer(), null, targetName, true, false);
        long radius = 200;
        if (radiusArgument != null) {
            try {
                radius = Long.parseLong(radiusArgument);
            } catch (final NumberFormatException ignored) {
            }
        }
        source.sendTl("nearbyPlayers", AdventureUtil.parsed(getLocal(source, null, targetUser, radius)));
    }

    private String getLocal(final CommandSource source, final User sourceUser, final User targetUser, final long radius) {
        final Location location = targetUser.getLocation();
        final World world = location.getWorld();
        final Player viewer = source.getPlayer();
        final boolean showHidden = sourceUser != null && sourceUser.canInteractVanished();
        final double radiusSquared = (double) radius * radius;
        final List<User> nearbyPlayers = new ArrayList<>();

        for (final User player : essentials.getOnlineUsers()) {
            if (player.equals(targetUser) || player.isAuthorized("essentials.near.exclude")) {
                continue;
            }
            if (viewer != null && player.isHidden(viewer) && !showHidden && player.isHiddenFrom(viewer)) {
                continue;
            }

            final Location playerLocation = player.getLocation();
            if (playerLocation.getWorld() != world || playerLocation.distanceSquared(location) >= radiusSquared) {
                continue;
            }
            nearbyPlayers.add(player);
        }

        nearbyPlayers.sort(Comparator.comparingDouble(player -> player.getLocation().distanceSquared(location)));
        final StringBuilder output = new StringBuilder();
        for (final User nearbyPlayer : nearbyPlayers) {
            if (!output.isEmpty()) {
                output.append(", ");
            }
            output.append(targetUser.playerTl("nearbyPlayersList", nearbyPlayer.getDisplayName(), (long) nearbyPlayer.getLocation().distance(location)));
        }

        return output.isEmpty() ? source.tl("none") : output.toString();
    }

    @CustomSuggestion
    public @interface TargetSuggestions {
    }

    @TargetSuggestions
    public static CompletableFuture<Suggestions> suggestTargets(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = (Essentials) Bukkit.getPluginManager().getPlugin("Essentials");
        final CommandSender sender = context.getSource().getSender();
        if (essentials == null) {
            return builder.buildFuture();
        }

        if (sender instanceof Player player && !essentials.getUser(player).isAuthorized("essentials.near.others")) {
            builder.suggest(Integer.toString(essentials.getSettings().getNearRadius()));
            return builder.buildFuture();
        }

        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player) || essentials.getUser(sourcePlayer).canInteractVanished()) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface RadiusSuggestions {
    }

    @RadiusSuggestions
    public static CompletableFuture<Suggestions> suggestRadius(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = (Essentials) Bukkit.getPluginManager().getPlugin("Essentials");
        if (essentials == null) {
            return builder.buildFuture();
        }
        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player player) || essentials.getUser(player).isAuthorized("essentials.near.others")) {
            builder.suggest(Integer.toString(essentials.getSettings().getNearRadius()));
        }
        return builder.buildFuture();
    }
}
