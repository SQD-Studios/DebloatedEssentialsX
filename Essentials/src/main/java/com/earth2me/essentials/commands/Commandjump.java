package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Trade;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.LocationUtil;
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
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("jump")
@Aliases({"j", "ej", "ejump", "jumpto", "ejumpto"})
@Permission("essentials.jump")
public class Commandjump {
    private final Essentials essentials;

    public Commandjump(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void jump(final @Executor Player player) {
        jump(player, null);
    }

    @Executes
    void jump(final @Executor Player player, @LockSuggestions @StringArg(WORD) final String argument) {
        essentials.recordCommand("jump");
        final CommandSource sender = new CommandSource(essentials, player);
        final User user = essentials.getUser(player);

        if (argument != null && argument.contains("lock") && user.isAuthorized("essentials.jump.lock")) {
            if (user.isFlyClickJump()) {
                user.setRightClickJump(false);
                user.sendTl("jumpEasterDisable");
            } else {
                user.setRightClickJump(true);
                user.sendTl("jumpEasterEnable");
            }
            return;
        }

        try {
            final Location location;
            final Location currentLocation = user.getLocation();
            try {
                location = LocationUtil.getTarget(user.getBase());
                location.setYaw(currentLocation.getYaw());
                location.setPitch(currentLocation.getPitch());
                location.setY(location.getY() + 1);
            } catch (final NullPointerException exception) {
                throw new TranslatableException(exception, "jumpError");
            }

            final Trade charge = new Trade("jump", essentials);
            charge.isAffordableFor(user);
            final CompletableFuture<Boolean> future = new CompletableFuture<>();
            future.exceptionally(exception -> {
                essentials.showError(sender, exception, "jump");
                return false;
            });
            user.getAsyncTeleport().teleport(location, charge, TeleportCause.COMMAND, future);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "jump");
        }
    }

    @CustomSuggestion
    public @interface LockSuggestions {
    }

    @LockSuggestions
    public static CompletableFuture<Suggestions> suggestLockOptions(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        if (context.getSource().getSender().hasPermission("essentials.jump.lock")) {
            builder.suggest("lock").suggest("unlock");
        }
        return builder.buildFuture();
    }
}
