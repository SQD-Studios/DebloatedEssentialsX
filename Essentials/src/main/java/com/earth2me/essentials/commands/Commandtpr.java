package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.RandomTeleport;
import com.earth2me.essentials.Trade;
import com.earth2me.essentials.User;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import net.ess3.api.events.UserRandomTeleportEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("tpr")
@Aliases({"etpr", "tprandom", "etprandom"})
@Permission("essentials.tpr")
public class Commandtpr {
    private final Essentials essentials;

    public Commandtpr(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, null, null);
    }

    @Executes
    void run(final CommandSender sender, @LocationSuggestions @StringArg(WORD) final String locationName) {
        execute(sender, locationName, null);
    }

    @Executes
    void run(final CommandSender sender, @LocationSuggestions @StringArg(WORD) final String locationName, @TargetSuggestions @StringArg(WORD) final String targetName) {
        execute(sender, locationName, targetName);
    }

    private void execute(final CommandSender commandSender, final String locationName, final String targetName) {
        essentials.recordCommand("tpr");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        final User initiator = commandSender instanceof Player player ? essentials.getUser(player) : null;
        final RandomTeleport randomTeleport = essentials.getRandomTeleport();
        try {
            if (initiator == null && (locationName == null || targetName == null)) {
                throw new NotEnoughArgumentsException();
            }

            final String selectedLocation;
            final User target;
            final Trade charge;
            if (initiator != null) {
                if (locationName == null) {
                    selectedLocation = randomTeleport.getDefaultLocation().replace("{world}", initiator.getLocation().getWorld().getName());
                } else {
                    selectedLocation = locationName;
                    if (!randomTeleport.hasLocation(selectedLocation)) {
                        throw new TranslatableException("tprNotExist");
                    }
                    if (randomTeleport.isPerLocationPermission() && !initiator.isAuthorized("essentials.tpr.location." + selectedLocation)) {
                        throw new TranslatableException("tprNoPermission");
                    }
                }

                target = targetName != null && initiator.isAuthorized("essentials.tpr.others")
                    ? essentials.matchUser(essentials.getServer(), initiator, targetName, initiator.canInteractVanished(), false)
                    : initiator;
                charge = new Trade("tpr", essentials);
                charge.isAffordableFor(initiator);
            } else {
                selectedLocation = locationName;
                if (!randomTeleport.hasLocation(selectedLocation)) {
                    throw new TranslatableException("tprNotExist");
                }
                target = essentials.matchUser(essentials.getServer(), null, targetName, true, false);
                charge = null;
            }

            teleport(sender, initiator, target, randomTeleport, selectedLocation, charge);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "tpr");
        }
    }

    private void teleport(final CommandSource sender, final User initiator, final User target, final RandomTeleport randomTeleport, final String locationName, final Trade charge) {
        final UserRandomTeleportEvent event = new UserRandomTeleportEvent(target, locationName, randomTeleport.getCenter(locationName), randomTeleport.getMinRange(locationName), randomTeleport.getMaxRange(locationName));
        essentials.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }

        target.sendTl("tprSuccess");
        if (initiator == null) {
            sender.sendTl("tprOtherUser", target.getDisplayName());
        } else if (target != initiator) {
            initiator.sendTl("tprOtherUser", target.getDisplayName());
        }

        (event.isModified() ? randomTeleport.getRandomLocation(event.getCenter(), event.getMinRange(), event.getMaxRange()) : randomTeleport.getRandomLocation(locationName))
            .thenAccept(location -> {
                final CompletableFuture<Boolean> future = new CompletableFuture<>();
                future.exceptionally(exception -> {
                    essentials.showError(sender, exception, "tpr");
                    return false;
                });
                future.thenAccept(success -> {
                    if (success) {
                        target.sendTl("tprSuccessDone");
                    }
                });
                if (charge == null) {
                    target.getAsyncTeleport().now(location, false, PlayerTeleportEvent.TeleportCause.COMMAND, future);
                } else {
                    target.getAsyncTeleport().teleport(location, charge, PlayerTeleportEvent.TeleportCause.COMMAND, future);
                }
            });
    }

    @CustomSuggestion
    public @interface LocationSuggestions {
    }

    @LocationSuggestions
    public static CompletableFuture<Suggestions> suggestLocations(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final RandomTeleport randomTeleport = essentials.getRandomTeleport();
        final CommandSender sender = context.getSource().getSender();
        for (final String location : randomTeleport.listLocations()) {
            if (!randomTeleport.isPerLocationPermission() || sender.hasPermission("essentials.tpr.location." + location)) {
                builder.suggest(location);
            }
        }
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface TargetSuggestions {
    }

    @TargetSuggestions
    public static CompletableFuture<Suggestions> suggestTargets(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        if (!sender.hasPermission("essentials.tpr.others")) {
            return builder.buildFuture();
        }

        final User viewer = sender instanceof Player player ? essentials.getUser(player) : null;
        final boolean showHidden = viewer != null && viewer.canInteractVanished();
        for (final Player player : essentials.getOnlinePlayers()) {
            if (viewer == null || player.equals(viewer.getBase()) || viewer.getBase().canSee(player) || showHidden) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }
}
