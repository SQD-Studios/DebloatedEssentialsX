package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Trade;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.utils.NumberUtil;
import com.earth2me.essentials.utils.StringUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.MaxMoneyException;
import net.ess3.api.TranslatableException;
import net.ess3.api.events.UserBalanceUpdateEvent;
import net.ess3.provider.PlayerLocaleProvider;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("pay")
@Aliases("epay")
@Permission("essentials.pay")
public class Commandpay {
    private final Essentials ess;

    public Commandpay(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @PaySuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        if (!sender.isPlayer()) {
            ess.showError(sender, new NotEnoughArgumentsException(), "pay");
            return;
        }
        final User user = ess.getUser(sender.getPlayer());
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
        if (args.length < 2) {
            throw new NotEnoughArgumentsException();
        }

        final String ogStr = args[1];

        if (ogStr.contains("-")) {
            throw new TranslatableException("payMustBePositive");
        }

        final String sanitizedString = ogStr.replaceAll("[^0-9.]", "");

        if (sanitizedString.isEmpty()) {
            throw new NotEnoughArgumentsException();
        }

        final BigDecimal amount;
        if (ess.getSettings().isPerPlayerLocale()) {
            final String playerLocale = ess.provider(PlayerLocaleProvider.class).getLocale(user.getBase());
            amount = NumberUtil.parseStringToBDecimal(ogStr, user.getPlayerLocale(playerLocale));
        } else {
            amount = NumberUtil.parseStringToBDecimal(ogStr);
        }

        if (amount.compareTo(ess.getSettings().getMinimumPayAmount()) < 0) { // Check if amount is less than minimum-pay-amount
            throw new TranslatableException("minimumPayAmount", AdventureUtil.parsed(NumberUtil.displayCurrencyExactly(ess.getSettings().getMinimumPayAmount(), ess)));
        }
        final AtomicBoolean informToConfirm = new AtomicBoolean(false);
        final boolean canPayOffline = user.isAuthorized("essentials.pay.offline");
        if (!canPayOffline && args[0].equals("**")) {
            user.sendTl("payOffline");
            return;
        }
        final List<User> recipients = CommandTargetUtil.offlineUsers(ess, user.getSource(), args[0],
            user.isAuthorized("essentials.pay.multiple"));
        for (final User player : recipients) {
            try {
                if (player.getBase() != null && (!player.getBase().isOnline() || player.isHidden(user.getBase())) && !canPayOffline) {
                    user.sendTl("payOffline");
                    continue;
                }

                if (!player.isAcceptingPay() || (ess.getSettings().isPayExcludesIgnoreList() && player.isIgnoredPlayer(user))) {
                    user.sendTl("notAcceptingPay", player.getDisplayName());
                    continue;
                }
                if (user.isPromptingPayConfirm() && !amount.equals(user.getConfirmingPayments().get(player))) { // checks if exists and if command needs to be repeated.
                    // Used to reset confirmations and inform to confirm when a new pay command has been inserted.
                    if (!informToConfirm.get()) {
                        // User hasnt been asked to confirm payment to this player, reset all confirmed payments and ask to confirm again.
                        // Clear previous confirmations to ensure that a new confirmation message is brought up.
                        user.getConfirmingPayments().clear();
                        informToConfirm.set(true);
                    }
                    user.getConfirmingPayments().put(player, amount);
                    continue;
                }
                user.payUser(player, amount, UserBalanceUpdateEvent.Cause.COMMAND_PAY);
                user.getConfirmingPayments().remove(player);
                Trade.log("Command", "Pay", "Player", user.getName(), new Trade(amount, ess), player.getName(), new Trade(amount, ess), user.getLocation(), user.getMoney(), ess);
            } catch (final MaxMoneyException ex) {
                user.sendTl("maxMoney");
                try {
                    user.setMoney(user.getMoney().add(amount));
                } catch (final MaxMoneyException ignored) {
                }
            } catch (final TranslatableException exception) {
                throw exception;
            } catch (final Exception exception) {
                throw new TranslatableException("errorWithMessage", exception.getMessage());
            }
        }
        if (informToConfirm.get()) {
            final String cmd = "/pay " + StringUtil.joinList(" ", args);
            user.sendTl("confirmPayment", AdventureUtil.parsed(NumberUtil.displayCurrency(amount, ess)), cmd);
        }
        } catch (final Exception exception) {
            ess.showError(sender, exception, "pay");
        }
    }

    @CustomSuggestion
    public @interface PaySuggestions {
    }

    @PaySuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        if (args.length == 1) {
            for (final User user : essentials.getOnlineUsers()) {
                if (essentials.canInteractWith(sender, user)) {
                    builder.suggest(user.getName());
                }
            }
            if (sender.isAuthorized("essentials.pay.multiple")) {
                builder.suggest("*");
                if (sender.isAuthorized("essentials.pay.offline")) {
                    builder.suggest("**");
                }
            }
        } else if (args.length == 2) {
            builder.createOffset(builder.getStart() + args[0].length() + 1)
                .suggest(essentials.getSettings().getMinimumPayAmount().toString());
        }
        return builder.buildFuture();
    }
}
