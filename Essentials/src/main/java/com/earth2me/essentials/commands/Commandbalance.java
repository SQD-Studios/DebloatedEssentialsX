package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.utils.NumberUtil;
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

@Command("balance")
@Aliases({"bal", "ebal", "ebalance", "money", "emoney"})
@Permission("essentials.balance")
public class Commandbalance {
    private final Essentials essentials;

    public Commandbalance(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void balanceSelf(final CommandSender commandSender) {
        essentials.recordCommand("balance");
        if (commandSender instanceof Player player) {
            final User user = essentials.getUser(player);
            user.sendTl("balance", AdventureUtil.parsed(NumberUtil.displayCurrency(user.getMoney(), essentials)));
        } else {
            essentials.showError(new CommandSource(essentials, commandSender), new NotEnoughArgumentsException(), "balance");
        }
    }

    @Executes
    void balanceTarget(final CommandSender commandSender, @BalanceTargetSuggestions @StringArg(WORD) final String targetName) {
        essentials.recordCommand("balance");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            if (commandSender instanceof Player player) {
                final User sourceUser = essentials.getUser(player);
                if (!sourceUser.isAuthorized("essentials.balance.others")) {
                    sourceUser.sendTl("balance", AdventureUtil.parsed(NumberUtil.displayCurrency(sourceUser.getMoney(), essentials)));
                    return;
                }
                sendOtherBalance(sender, essentials.matchUser(essentials.getServer(), sourceUser, targetName, false, true));
            } else {
                sendOtherBalance(sender, essentials.matchUser(essentials.getServer(), null, targetName, true, true));
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "balance");
        }
    }

    private void sendOtherBalance(final CommandSource sender, final User target) {
        sender.sendTl("balanceOther", target.isHidden() ? target.getName() : target.getDisplayName(),
                AdventureUtil.parsed(NumberUtil.displayCurrency(target.getMoney(), essentials)));
    }

    @CustomSuggestion
    public @interface BalanceTargetSuggestions {
    }

    @BalanceTargetSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestTargets(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        if (sender.hasPermission("essentials.balance.others")) {
            for (final Player player : Bukkit.getOnlinePlayers()) {
                if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                    builder.suggest(player.getName());
                }
            }
        }
        return builder.buildFuture();
    }
}
