package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.CommonPlaceholders;
import net.ess3.api.events.VanishStatusChangeEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("vanish")
@Aliases({"v", "ev", "evanish"})
@Permission("essentials.vanish")
public class Commandvanish {
    private static final String OTHERS_PERMISSION = "essentials.vanish.others";
    private final Essentials essentials;

    public Commandvanish(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void toggleSelf(final CommandSender sender) {
        ToggleCommandSupport.execute(essentials, sender, "vanish", OTHERS_PERMISSION, null, null, this::togglePlayer);
    }

    @Executes
    void toggleTarget(final CommandSender sender, @FirstArgumentSuggestions @StringArg(WORD) final String argument) {
        ToggleCommandSupport.execute(essentials, sender, "vanish", OTHERS_PERMISSION, argument, null, this::togglePlayer);
    }

    @Executes
    void setTarget(final CommandSender sender, @PlayerSuggestions @StringArg(WORD) final String target,
                   @StateSuggestions @StringArg(WORD) final String state) {
        ToggleCommandSupport.execute(essentials, sender, "vanish", OTHERS_PERMISSION, target, state, this::togglePlayer);
    }

    private void togglePlayer(final CommandSource sender, final User user, Boolean enabled) {
        if (enabled == null) {
            enabled = !user.isVanished();
        }

        final VanishStatusChangeEvent vanishEvent = new VanishStatusChangeEvent(sender.isPlayer() ? essentials.getUser(sender.getPlayer()) : null, user, enabled);
        essentials.getServer().getPluginManager().callEvent(vanishEvent);
        if (vanishEvent.isCancelled()) {
            return;
        }

        user.setVanished(enabled);
        user.sendTl("vanish", user.getDisplayName(), CommonPlaceholders.enableDisable(user.getSource(), enabled));

        if (enabled) {
            user.sendTl("vanished");
        }
        if (!sender.isPlayer() || !sender.getPlayer().equals(user.getBase())) {
            sender.sendTl("vanish", user.getDisplayName(), CommonPlaceholders.enableDisable(user.getSource(), enabled));
        }
    }

    @CustomSuggestion
    public @interface FirstArgumentSuggestions {
    }

    @FirstArgumentSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestFirstArgument(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        if (sender instanceof Player player && !player.hasPermission(OTHERS_PERMISSION)) {
            builder.suggest("on").suggest("off");
            return builder.buildFuture();
        }
        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (!(sender instanceof Player source) || source.canSee(player)) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface PlayerSuggestions {
    }

    @PlayerSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (!(sender instanceof Player source) || source.canSee(player)) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface StateSuggestions {
    }

    @StateSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestStates(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        builder.suggest("on").suggest("off");
        return builder.buildFuture();
    }
}
