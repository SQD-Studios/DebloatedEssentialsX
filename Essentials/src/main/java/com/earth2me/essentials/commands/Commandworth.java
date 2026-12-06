package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.utils.MaterialUtil;
import com.earth2me.essentials.utils.NumberUtil;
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
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("worth")
@Aliases({"eprice", "price", "eworth"})
@Permission("essentials.worth")
public class Commandworth {
    private final Essentials essentials;

    public Commandworth(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, new String[0]);
    }

    @Executes
    void run(final CommandSender sender, @ItemSuggestions @StringArg(GREEDY) final String query) {
        execute(sender, query.isBlank() ? new String[0] : query.trim().split("\\s+"));
    }

    private void execute(final CommandSender commandSender, final String[] args) {
        essentials.recordCommand("worth");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        final User user = commandSender instanceof Player player ? essentials.getUser(player) : null;
        try {
            if (user == null) {
                if (args.length == 0) {
                    throw new NotEnoughArgumentsException();
                }
                itemWorth(sender, null, essentials.getItemDb().get(args[0]), args);
                return;
            }

            final List<ItemStack> items = essentials.getItemDb().getMatching(user, args);
            int count = 0;
            final boolean isBulk = items.size() > 1;
            BigDecimal totalWorth = BigDecimal.ZERO;
            for (ItemStack stack : items) {
                try {
                    if (stack.getAmount() > 0) {
                        totalWorth = totalWorth.add(itemWorth(sender, user, stack, args));
                        stack = stack.clone();
                        count++;
                        for (final ItemStack zeroStack : items) {
                            if (zeroStack.isSimilar(stack)) {
                                zeroStack.setAmount(0);
                            }
                        }
                    }
                } catch (final Exception exception) {
                    if (!isBulk) {
                        throw exception;
                    }
                }
            }

            if (count > 1) {
                final AdventureUtil.ParsedPlaceholder totalWorthText = AdventureUtil.parsed(NumberUtil.displayCurrency(totalWorth, essentials));
                if (args.length > 0 && args[0].equalsIgnoreCase("blocks")) {
                    user.sendTl("totalSellableBlocks", totalWorthText, totalWorthText);
                    return;
                }
                user.sendTl("totalSellableAll", totalWorthText, totalWorthText);
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "worth");
        }
    }

    private BigDecimal itemWorth(final CommandSource sender, final User user, final ItemStack item, final String[] args) throws Exception {
        int amount = 1;
        if (user == null) {
            if (args.length > 1) {
                try {
                    amount = Integer.parseInt(args[1].replaceAll("[^0-9]", ""));
                } catch (final NumberFormatException exception) {
                    throw new NotEnoughArgumentsException(exception);
                }
            }
        } else {
            amount = essentials.getWorth().getAmount(essentials, user, item, args, true);
        }

        final BigDecimal worth = essentials.getWorth().getPrice(essentials, item);
        if (worth == null) {
            throw new TranslatableException("itemCannotBeSold");
        }
        if (amount < 0) {
            amount = 0;
        }

        final BigDecimal result = worth.multiply(BigDecimal.valueOf(amount));
        final String typeName = item.getType().toString().toLowerCase(Locale.ENGLISH).replace("_", "");
        final AdventureUtil.ParsedPlaceholder resultDisplay = AdventureUtil.parsed(NumberUtil.displayCurrency(result, essentials));
        final AdventureUtil.ParsedPlaceholder worthDisplay = AdventureUtil.parsed(NumberUtil.displayCurrency(worth, essentials));
        if (MaterialUtil.getDamage(item) != 0) {
            sender.sendTl("worthMeta", typeName, MaterialUtil.getDamage(item), resultDisplay, amount, worthDisplay);
        } else {
            sender.sendTl("worth", typeName, resultDisplay, amount, worthDisplay);
        }
        return result;
    }

    @CustomSuggestion
    public @interface ItemSuggestions {
    }

    @ItemSuggestions
    public static CompletableFuture<Suggestions> suggestItems(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final String remaining = builder.getRemaining();
        final String[] parts = remaining.split(" ", -1);
        if (parts.length > 1) {
            if (parts.length == 2) {
                builder.suggest("1").suggest("64");
            }
            return builder.buildFuture();
        }

        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player) || !remaining.isEmpty()) {
            for (final String itemName : essentials.getItemDb().listNames()) {
                builder.suggest(itemName);
            }
        }
        if (sender instanceof Player) {
            builder.suggest("hand").suggest("inventory").suggest("blocks");
        }
        return builder.buildFuture();
    }
}
