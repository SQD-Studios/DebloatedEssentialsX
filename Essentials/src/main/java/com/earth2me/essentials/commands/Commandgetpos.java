package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("getpos")
@Aliases({"coords", "egetpos", "position", "eposition", "whereami", "ewhereami", "getlocation", "egetlocation", "getloc", "egetloc"})
@Permission("essentials.getpos")
public class Commandgetpos {
    private final Essentials essentials;

    public Commandgetpos(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        essentials.recordCommand("getpos");
        if (!(sender instanceof Player)) {
            essentials.showError(new CommandSource(essentials, sender), new NotEnoughArgumentsException(), "getpos");
            return;
        }
        final User user = essentials.getUser((Player) sender);
        outputPosition(user.getSource(), user.getLocation(), null);
    }

    @Executes
    void runForPlayer(final CommandSender sender, @GetposPlayerSuggestions @StringArg(WORD) final String playerName) {
        essentials.recordCommand("getpos");
        final User sourceUser = sender instanceof Player ? essentials.getUser((Player) sender) : null;
        if (sourceUser != null && !sourceUser.isAuthorized("essentials.getpos.others")) {
            outputPosition(sourceUser.getSource(), sourceUser.getLocation(), null);
            return;
        }

        try {
            final User target = essentials.matchUser(essentials.getServer(), sourceUser, playerName,
                    sourceUser == null || sourceUser.canInteractVanished(), false);
            outputPosition(new CommandSource(essentials, sender), target.getLocation(),
                    sourceUser == null ? null : sourceUser.getLocation());
        } catch (final PlayerNotFoundException exception) {
            essentials.showError(new CommandSource(essentials, sender), exception, "getpos");
        }
    }

    private void outputPosition(final CommandSource sender, final Location coords, final Location distance) {
        sender.sendTl("currentWorld", coords.getWorld().getName());
        sender.sendTl("posX", coords.getBlockX());
        sender.sendTl("posY", coords.getBlockY());
        sender.sendTl("posZ", coords.getBlockZ());
        sender.sendTl("posYaw", (coords.getYaw() + 360) % 360);
        sender.sendTl("posPitch", coords.getPitch());
        if (distance != null && coords.getWorld().equals(distance.getWorld())) {
            sender.sendTl("distance", coords.distance(distance));
        }
    }

    @CustomSuggestion
    public @interface GetposPlayerSuggestions {
    }

    @GetposPlayerSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player) || ((Player) sender).hasPermission("essentials.getpos.others")) {
            for (final Player player : Bukkit.getOnlinePlayers()) {
                if (!(sender instanceof Player) || ((Player) sender).canSee(player)) {
                    builder.suggest(player.getName());
                }
            }
        }
        return builder.buildFuture();
    }
}
