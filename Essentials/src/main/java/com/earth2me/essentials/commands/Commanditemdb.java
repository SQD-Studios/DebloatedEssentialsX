package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.utils.MaterialUtil;
import com.earth2me.essentials.utils.StringUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("itemdb")
@Aliases({"dura", "edura", "durability", "edurability", "eitemdb", "itemno", "eitemno"})
@Permission("essentials.itemdb")
public class Commanditemdb {
    private final Essentials essentials;

    public Commanditemdb(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void displayHeldItem(final CommandSender commandSender) {
        essentials.recordCommand("itemdb");
        if (!(commandSender instanceof Player player)) {
            essentials.showError(new CommandSource(essentials, commandSender), new NotEnoughArgumentsException(), "itemdb");
            return;
        }
        final CommandSource sender = new CommandSource(essentials, player);
        final ItemStack itemStack = essentials.getUser(player).getItemInHand();
        if (itemStack == null) {
            essentials.showError(sender, new NotEnoughArgumentsException(), "itemdb");
            return;
        }
        try {
            display(sender, itemStack, true);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "itemdb");
        }
    }

    @Executes
    void displayItem(final CommandSender commandSender, @ItemSuggestions @StringArg(WORD) final String itemName) {
        essentials.recordCommand("itemdb");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            display(sender, essentials.getItemDb().get(itemName), false);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "itemdb");
        }
    }

    private void display(final CommandSource sender, final ItemStack itemStack, final boolean itemHeld) throws Exception {
        final String itemId = "none";
        sender.sendTl("itemType", itemStack.getType().toString(), itemId);

        if (!sender.tl("itemType").contains("{1}") && !itemId.equals("none")) {
            sender.sendTl("itemId", itemId);
        }

        if (itemHeld && itemStack.getType() != Material.AIR) {
            final int maxUses = itemStack.getType().getMaxDurability();
            final int durability = (maxUses + 1) - MaterialUtil.getDamage(itemStack);
            if (maxUses != 0) {
                sender.sendTl("durability", Integer.toString(durability));
            }
        }

        List<String> nameList = essentials.getItemDb().nameList(itemStack);
        nameList = nameList != null ? new ArrayList<>(nameList) : new ArrayList<>();
        nameList.addAll(essentials.getCustomItemResolver().getAliasesFor(essentials.getItemDb().name(itemStack)));
        if (nameList.isEmpty()) {
            return;
        }

        Collections.sort(nameList);
        if (nameList.size() > 15) {
            nameList = nameList.subList(0, 14);
        }
        sender.sendTl("itemNames", StringUtil.joinList(", ", nameList));
    }

    @CustomSuggestion
    public @interface ItemSuggestions {
    }

    @ItemSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestItems(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        for (final Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
            if (plugin instanceof Essentials essentials) {
                for (final String itemName : essentials.getItemDb().listNames()) {
                    builder.suggest(itemName);
                }
                break;
            }
        }
        return builder.buildFuture();
    }
}
