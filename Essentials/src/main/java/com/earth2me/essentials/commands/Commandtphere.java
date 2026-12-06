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
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("tphere")
@Aliases({"s", "etphere"})
@Permission("essentials.tphere")
public class Commandtphere {
    private final Essentials essentials;

    public Commandtphere(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void teleportPlayerHere(final @net.strokkur.commands.paper.Executor Player player, @PlayerSuggestions @StringArg(WORD) final String targetName) {
        essentials.recordCommand("tphere");
        final CommandSource sender = new CommandSource(essentials, player);
        try {
            final User user = essentials.getUser(player);
            final User target = getTarget(player, targetName);
            if (!target.isTeleportEnabled()) {
                throw new TranslatableException("teleportDisabled", target.getDisplayName());
            }
            if (user.getWorld() != target.getWorld() && essentials.getSettings().isWorldTeleportPermissions() && !user.isAuthorized("essentials.worlds." + user.getWorld().getName())) {
                throw new TranslatableException("noPerm", "essentials.worlds." + user.getWorld().getName());
            }
            user.getAsyncTeleport().teleportPlayer(target, user.getBase(), new Trade("tphere", essentials), TeleportCause.COMMAND, errorFuture(sender));
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "tphere");
        }
    }

    private User getTarget(final Player sender, final String targetName) throws PlayerNotFoundException {
        final List<Player> matches = essentials.getServer().matchPlayer(targetName);
        for (final Player target : matches) {
            if (sender.canSee(target)) {
                return essentials.getUser(target);
            }
        }
        throw new PlayerNotFoundException();
    }

    private CompletableFuture<Boolean> errorFuture(final CommandSource sender) {
        final CompletableFuture<Boolean> future = new CompletableFuture<>();
        future.exceptionally(exception -> {
            essentials.showError(sender, exception, "tphere");
            return false;
        });
        return future;
    }

    @CustomSuggestion
    public @interface PlayerSuggestions {
    }

    @PlayerSuggestions
    public static CompletableFuture<Suggestions> suggestPlayers(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }
}
