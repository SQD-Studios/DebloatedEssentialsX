package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.utils.NumberUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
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
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("eco")
@Aliases({"eeco", "economy", "eeconomy"})
@Permission("essentials.eco")
public class Commandeco {
    private final Essentials ess;

    public Commandeco(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @EcoSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            if (args.length < 3) {
                throw new NotEnoughArgumentsException();
            }

            final EcoCommands command = EcoCommands.valueOf(args[0].toUpperCase(Locale.ENGLISH));
            final boolean isPercent = command != EcoCommands.RESET && args[2].endsWith("%");
            final BigDecimal amount;
            if (command == EcoCommands.RESET) {
                amount = ess.getSettings().getStartingBalance();
            } else if (sender.isPlayer() && ess.getSettings().isPerPlayerLocale()) {
                final String playerLocale = ess.provider(PlayerLocaleProvider.class).getLocale(sender.getPlayer());
                amount = NumberUtil.parseStringToBDecimal(args[2], ess.getUser(sender.getPlayer()).getPlayerLocale(playerLocale));
            } else {
                amount = NumberUtil.parseStringToBDecimal(args[2]);
            }

            for (final User player : CommandTargetUtil.offlineUsers(ess, sender, args[1], true)) {
                BigDecimal userAmount = amount;
                if (isPercent) {
                    userAmount = player.getMoney().multiply(userAmount).scaleByPowerOfTen(-2);
                }

                switch (command) {
                    case GIVE:
                        player.giveMoney(userAmount, sender, UserBalanceUpdateEvent.Cause.COMMAND_ECO);
                        break;
                    case TAKE:
                        if (player.getMoney().subtract(userAmount).compareTo(ess.getSettings().getMinMoney()) >= 0) {
                            player.takeMoney(userAmount, sender, UserBalanceUpdateEvent.Cause.COMMAND_ECO);
                        } else {
                            ess.showError(sender, new TranslatableException("minimumBalanceError", AdventureUtil.parsed(NumberUtil.displayCurrency(ess.getSettings().getMinMoney(), ess))), "eco");
                        }
                        break;
                    case RESET:
                    case SET:
                        final BigDecimal minBalance = ess.getSettings().getMinMoney();
                        final BigDecimal maxBalance = ess.getSettings().getMaxMoney();
                        final BigDecimal clampedAmount = userAmount.max(minBalance).min(maxBalance);
                        player.setMoney(clampedAmount, UserBalanceUpdateEvent.Cause.COMMAND_ECO);
                        player.sendTl("setBal", AdventureUtil.parsed(NumberUtil.displayCurrency(player.getMoney(), ess)));
                        sender.sendTl("setBalOthers", player.getDisplayName(), AdventureUtil.parsed(NumberUtil.displayCurrency(player.getMoney(), ess)));
                        break;
                }
            }
        } catch (final Exception exception) {
            ess.showError(sender, exception, "eco");
        }
    }

    @CustomSuggestion
    public @interface EcoSuggestions {
    }

    @EcoSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        if (args.length == 1) {
            for (final EcoCommands command : EcoCommands.values()) {
                builder.suggest(command.name().toLowerCase(Locale.ENGLISH));
            }
        } else if (args.length == 2) {
            final SuggestionsBuilder targetBuilder = builder.createOffset(builder.getStart() + args[0].length() + 1);
            for (final User user : essentials.getOnlineUsers()) {
                if (essentials.canInteractWith(sender, user)) {
                    targetBuilder.suggest(user.getName());
                }
            }
            targetBuilder.suggest("*").suggest("**");
            return targetBuilder.buildFuture();
        } else if (args.length == 3 && !args[0].equalsIgnoreCase(EcoCommands.RESET.name())) {
            final SuggestionsBuilder amountBuilder = builder.createOffset(builder.getStart() + args[0].length() + args[1].length() + 2);
            if (args[0].equalsIgnoreCase(EcoCommands.SET.name())) {
                amountBuilder.suggest("0").suggest(essentials.getSettings().getStartingBalance().toString());
            } else {
                amountBuilder.suggest("1").suggest("10").suggest("100").suggest("1000");
            }
            return amountBuilder.buildFuture();
        }
        return builder.buildFuture();
    }

    private enum EcoCommands {
        GIVE, TAKE, SET, RESET
    }
}
