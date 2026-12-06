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
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("tpo")
@Aliases("etpo")
@Permission("essentials.tpo")
public class Commandtpo {
    private final Essentials essentials;

    public Commandtpo(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        execute(player, null, null);
    }

    @Executes
    void run(final @Executor Player player, @PlayerSuggestions @StringArg(WORD) final String targetName) {
        execute(player, targetName, null);
    }

    @Executes
    void run(final @Executor Player player, @PlayerSuggestions @StringArg(WORD) final String targetName, @OtherPlayerSuggestions @StringArg(WORD) final String destinationName) {
        execute(player, targetName, destinationName);
    }

    private void execute(final Player player, final String targetName, final String destinationName) {
        essentials.recordCommand("tpo");
        final User user = essentials.getUser(player);
        final CommandSource source = new CommandSource(essentials, player);
        try {
            if (targetName == null) {
                throw new NotEnoughArgumentsException();
            }

            if (destinationName == null) {
                final User target = essentials.matchUser(essentials.getServer(), user, targetName, user.canInteractVanished(), false);
                if (user.getWorld() != target.getWorld() && essentials.getSettings().isWorldTeleportPermissions() && !user.isAuthorized("essentials.worlds." + target.getWorld().getName())) {
                    throw new TranslatableException("noPerm", "essentials.worlds." + target.getWorld().getName());
                }

                final CompletableFuture<Boolean> exceptionFuture = new CompletableFuture<>();
                exceptionFuture.exceptionally(exception -> {
                    essentials.showError(source, exception, "tpo");
                    return false;
                });
                user.getAsyncTeleport().now(target.getBase(), false, TeleportCause.COMMAND, exceptionFuture);
                return;
            }

            if (!user.isAuthorized("essentials.tp.others")) {
                throw new TranslatableException("noPerm", "essentials.tp.others");
            }

            final User target = essentials.matchUser(essentials.getServer(), user, targetName, user.canInteractVanished(), false);
            final User destination = essentials.matchUser(essentials.getServer(), user, destinationName, user.canInteractVanished(), false);
            if (target.getWorld() != destination.getWorld() && essentials.getSettings().isWorldTeleportPermissions() && !user.isAuthorized("essentials.worlds." + destination.getWorld().getName())) {
                throw new TranslatableException("noPerm", "essentials.worlds." + destination.getWorld().getName());
            }

            final CompletableFuture<Boolean> future = new CompletableFuture<>();
            future.exceptionally(exception -> {
                essentials.showError(source, exception, "tpo");
                return false;
            });
            target.getAsyncTeleport().now(destination.getBase(), false, TeleportCause.COMMAND, future);
            future.thenAccept(success -> {
                if (success) {
                    target.sendTl("teleportAtoB", user.getDisplayName(), destination.getDisplayName());
                }
            });
        } catch (final Exception exception) {
            essentials.showError(source, exception, "tpo");
        }
    }

    @CustomSuggestion
    public @interface PlayerSuggestions {
    }

    @PlayerSuggestions
    public static CompletableFuture<Suggestions> suggestPlayers(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        suggestVisiblePlayers(context, builder);
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface OtherPlayerSuggestions {
    }

    @OtherPlayerSuggestions
    public static CompletableFuture<Suggestions> suggestOtherPlayers(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        if (context.getSource().getSender().hasPermission("essentials.tp.others")) {
            suggestVisiblePlayers(context, builder);
        }
        return builder.buildFuture();
    }

    private static void suggestVisiblePlayers(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player viewer)) {
            return;
        }

        final boolean showHidden = essentials.getUser(viewer).canInteractVanished();
        for (final Player player : essentials.getServer().getOnlinePlayers()) {
            if (viewer.canSee(player) || showHidden) {
                builder.suggest(player.getName());
            }
        }
    }
}
