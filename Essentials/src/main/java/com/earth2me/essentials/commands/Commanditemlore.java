package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.craftbukkit.Inventories;
import com.earth2me.essentials.utils.FormatUtil;
import com.earth2me.essentials.utils.MaterialUtil;
import com.earth2me.essentials.utils.NumberUtil;
import net.ess3.api.TranslatableException;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("itemlore")
@Aliases({"lore", "elore", "ilore", "eilore", "eitemlore"})
@Permission("essentials.itemlore")
public class Commanditemlore {
    private final Essentials essentials;

    public Commanditemlore(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void edit(final @Executor Player player, @ItemLoreSuggestions @StringArg(GREEDY) final String input) {
        essentials.recordCommand("itemlore");
        final User user = essentials.getUser(player);
        try {
            final String stripped = input.trim();
            final int separator = stripped.indexOf(' ');
            final String action = (separator < 0 ? stripped : stripped.substring(0, separator)).toLowerCase(Locale.ENGLISH);
            final String arguments = separator < 0 ? "" : stripped.substring(separator + 1).trim();
            final ItemStack item = Inventories.getItemInHand(player);
            if (item == null || MaterialUtil.isAir(item.getType())) {
                throw new TranslatableException("itemloreInvalidItem");
            }
            final ItemMeta itemMeta = item.getItemMeta();
            final int loreSize = itemMeta.hasLore() ? itemMeta.getLore().size() : 0;

            if (action.equals("add") && !arguments.isEmpty()) {
                if (loreSize >= essentials.getSettings().getMaxItemLore() && !user.isAuthorized("essentials.itemlore.bypass")) {
                    throw new TranslatableException("itemloreMaxLore");
                }
                final String line = FormatUtil.formatString(user, "essentials.itemlore", arguments).trim();
                final List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
                lore.add(line);
                itemMeta.setLore(lore);
                item.setItemMeta(itemMeta);
                user.sendTl("itemloreSuccess", line);
            } else if (action.equals("clear")) {
                itemMeta.setLore(new ArrayList<>());
                item.setItemMeta(itemMeta);
                user.sendTl("itemloreClear");
            } else if (action.equals("set")) {
                final int lineSeparator = arguments.indexOf(' ');
                if (lineSeparator < 0) {
                    throw new NotEnoughArgumentsException();
                }
                final String lineText = arguments.substring(0, lineSeparator);
                final String newLineText = arguments.substring(lineSeparator + 1).trim();
                if (!NumberUtil.isInt(lineText) || newLineText.isEmpty()) {
                    throw new NotEnoughArgumentsException();
                }
                if (!itemMeta.hasLore()) {
                    throw new TranslatableException("itemloreNoLore");
                }
                final int line = Integer.parseInt(lineText);
                final String newLine = FormatUtil.formatString(user, "essentials.itemlore", newLineText).trim();
                final List<String> lore = itemMeta.getLore();
                try {
                    lore.set(line - 1, newLine);
                } catch (final Exception exception) {
                    throw new TranslatableException(exception, "itemloreNoLine", line);
                }
                itemMeta.setLore(lore);
                item.setItemMeta(itemMeta);
                user.sendTl("itemloreSuccessLore", line, newLine);
            } else {
                throw new NotEnoughArgumentsException();
            }
        } catch (final Exception exception) {
            essentials.showError(user.getSource(), exception, "itemlore");
        }
    }

    @CustomSuggestion
    public @interface ItemLoreSuggestions {
    }

    @ItemLoreSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestItemLore(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final String remaining = builder.getRemaining().toLowerCase(Locale.ENGLISH);
        if (remaining.isEmpty() || !remaining.contains(" ")) {
            builder.suggest("add");
            builder.suggest("set");
            builder.suggest("clear");
        } else if (remaining.startsWith("set ")) {
            final String linePrefix = remaining.substring(4).split(" ", 2)[0];
            for (final Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
                if (plugin instanceof Essentials essentials && context.getSource().getSender() instanceof Player player) {
                    final ItemStack item = Inventories.getItemInHand(player);
                    if (item != null && !MaterialUtil.isAir(item.getType()) && item.hasItemMeta() && item.getItemMeta().hasLore()) {
                        for (int line = 1; line <= item.getItemMeta().getLore().size(); line++) {
                            final String suggestion = "set " + line;
                            if (suggestion.startsWith("set " + linePrefix)) {
                                builder.suggest(suggestion);
                            }
                        }
                    }
                    break;
                }
            }
        }
        return builder.buildFuture();
    }
}
