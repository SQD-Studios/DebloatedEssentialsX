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
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("paytoggle")
@Aliases("epaytoggle")
@Permission("essentials.paytoggle")
public class Commandpaytoggle {
    private static final String OTHERS_PERMISSION = "essentials.paytoggle.others";
    private final Essentials essentials;

    public Commandpaytoggle(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void toggleSelf(final CommandSender commandSender) {
        essentials.recordCommand("paytoggle");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        if (commandSender instanceof Player player) {
            togglePlayer(sender, essentials.getUser(player), null);
        } else {
            essentials.showError(sender, new PlayerNotFoundException(), "paytoggle");
        }
    }

    @Executes
    void toggleWithArgument(final CommandSender commandSender, @PayToggleFirstSuggestions @StringArg(WORD) final String argument) {
        essentials.recordCommand("paytoggle");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            if (commandSender instanceof Player player) {
                final User user = essentials.getUser(player);
                final Boolean enabled = matchToggleArgument(argument);
                if (enabled == null && user.isAuthorized(OTHERS_PERMISSION)) {
                    toggleTargets(sender, argument, null);
                } else {
                    togglePlayer(sender, user, enabled);
                }
            } else {
                toggleTargets(sender, argument, null);
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "paytoggle");
        }
    }

    @Executes
    void toggleTargetWithState(final CommandSender commandSender, @PayTogglePlayerSuggestions @StringArg(WORD) final String target,
                               @PayToggleStateSuggestions @StringArg(WORD) final String state) {
        essentials.recordCommand("paytoggle");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            if (commandSender instanceof Player player && !essentials.getUser(player).isAuthorized(OTHERS_PERMISSION)) {
                togglePlayer(sender, essentials.getUser(player), null);
            } else {
                toggleTargets(sender, target, state);
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "paytoggle");
        }
    }

    private void toggleTargets(final CommandSource sender, final String searchTerm, final String state) throws PlayerNotFoundException {
        if (searchTerm.trim().length() < 2) {
            throw new PlayerNotFoundException();
        }
        final boolean skipHidden = sender.isPlayer() && !essentials.getUser(sender.getPlayer()).canInteractVanished();
        boolean foundUser = false;
        final List<Player> matches = essentials.getServer().matchPlayer(searchTerm);
        for (final Player match : matches) {
            final User user = essentials.getUser(match);
            if (skipHidden && user.isHidden(sender.getPlayer()) && user.isHiddenFrom(sender.getPlayer())) {
                continue;
            }
            foundUser = true;
            togglePlayer(sender, user, state == null ? null : matchToggleArgument(state));
        }
        if (!foundUser) {
            throw new PlayerNotFoundException();
        }
    }

    private Boolean matchToggleArgument(final String argument) {
        if (argument.equalsIgnoreCase("on") || argument.startsWith("ena") || argument.equalsIgnoreCase("1")) {
            return true;
        }
        if (argument.equalsIgnoreCase("off") || argument.startsWith("dis") || argument.equalsIgnoreCase("0")) {
            return false;
        }
        return null;
    }

    private static void togglePlayer(final CommandSource sender, final User user, Boolean enabled) {
        if (enabled == null) {
            enabled = !user.isAcceptingPay();
        }
        user.setAcceptingPay(enabled);
        user.sendTl(enabled ? "payToggleOn" : "payToggleOff");
        if (!sender.isPlayer() || !user.getBase().equals(sender.getPlayer())) {
            sender.sendTl(enabled ? "payEnabledFor" : "payDisabledFor", user.getDisplayName());
        }
    }

    static void setPaymentAcceptance(final Essentials essentials, final Player player, final boolean enabled) {
        essentials.recordCommand("paytoggle");
        togglePlayer(new CommandSource(essentials, player), essentials.getUser(player), enabled);
    }

    private static void suggestPlayers(final CommandSender sender, final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                builder.suggest(player.getName());
            }
        }
    }

    @CustomSuggestion
    public @interface PayToggleFirstSuggestions {
    }

    @PayToggleFirstSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestFirstArgument(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        if (sender.hasPermission(OTHERS_PERMISSION)) {
            suggestPlayers(sender, builder);
        } else if (sender instanceof Player) {
            builder.suggest("enable");
            builder.suggest("disable");
        }
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface PayTogglePlayerSuggestions {
    }

    @PayTogglePlayerSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        if (context.getSource().getSender().hasPermission(OTHERS_PERMISSION)) {
            suggestPlayers(context.getSource().getSender(), builder);
        }
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface PayToggleStateSuggestions {
    }

    @PayToggleStateSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestStates(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        builder.suggest("enable");
        builder.suggest("disable");
        return builder.buildFuture();
    }
}

