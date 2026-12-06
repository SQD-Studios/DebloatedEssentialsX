package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Enchantments;
import com.earth2me.essentials.MetaItemStack;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.StringUtil;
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
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("enchant")
@Aliases({"eenchant", "enchantment", "eenchantment"})
@Permission("essentials.enchant")
public class Commandenchant {
    private final Essentials essentials;

    public Commandenchant(final Essentials essentials) {
        this.essentials = essentials;
    }

    //TODO: Implement charge costs: final Trade charge = new Trade("enchant-" + enchantmentName, ess);
    @Executes
    void run(final @Executor Player player) {
        enchant(player, null, null);
    }

    @Executes
    void run(final @Executor Player player, @EnchantmentSuggestions @StringArg(WORD) final String enchantmentName) {
        enchant(player, enchantmentName, null);
    }

    @Executes
    void run(final @Executor Player player, @EnchantmentSuggestions @StringArg(WORD) final String enchantmentName, @LevelSuggestions @StringArg(WORD) final String levelArgument) {
        enchant(player, enchantmentName, levelArgument);
    }

    private void enchant(final Player player, final String enchantmentName, final String levelArgument) {
        essentials.recordCommand("enchant");
        final User user = essentials.getUser(player);
        try {
            final ItemStack stack = user.getItemInHand();
            if (stack == null || stack.getType() == Material.AIR) {
                throw new TranslatableException("nothingInHand");
            }

            if (enchantmentName == null) {
                final Set<String> usableEnchants = new TreeSet<>();
                for (final Map.Entry<String, Enchantment> entry : Enchantments.entrySet()) {
                    final String name = Enchantments.getRealName(entry.getValue());
                    if (usableEnchants.contains(name) || (user.isAuthorized("essentials.enchantments." + name) && entry.getValue().canEnchantItem(stack))) {
                        usableEnchants.add(entry.getKey());
                    }
                }
                throw new NotEnoughArgumentsException(user.playerTl("enchantments", StringUtil.joinList(usableEnchants.toArray())));
            }

            int level = 1;
            if (levelArgument != null) {
                try {
                    level = Integer.parseInt(levelArgument);
                } catch (final NumberFormatException exception) {
                    throw new NotEnoughArgumentsException();
                }
            }

            final MetaItemStack metaStack = new MetaItemStack(stack);
            final Enchantment enchantment = metaStack.getEnchantment(user, enchantmentName);
            metaStack.addEnchantment(user.getSource(), essentials.getSettings().allowUnsafeEnchantments() && user.isAuthorized("essentials.enchantments.allowunsafe"), enchantment, level);
            stack.setItemMeta(metaStack.getItemStack().getItemMeta());
            user.getBase().updateInventory();
            final String enchantName = Enchantments.getRealName(enchantment).replace('_', ' ');
            if (level == 0) {
                user.sendTl("enchantmentRemoved", enchantName);
            } else {
                user.sendTl("enchantmentApplied", enchantName);
            }
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "enchant");
        }
    }

    @CustomSuggestion
    public @interface EnchantmentSuggestions {
    }

    @EnchantmentSuggestions
    public static CompletableFuture<Suggestions> suggestEnchantments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        Enchantments.keySet().forEach(builder::suggest);
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface LevelSuggestions {
    }

    @LevelSuggestions
    public static CompletableFuture<Suggestions> suggestLevels(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Enchantment enchantment = Enchantments.getByName(context.getArgument("enchantmentName", String.class));
        if (enchantment != null) {
            for (int level = enchantment.getStartLevel(); level <= enchantment.getMaxLevel(); level++) {
                builder.suggest(Integer.toString(level));
            }
        }
        return builder.buildFuture();
    }
}
