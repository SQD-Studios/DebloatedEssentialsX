package com.earth2me.essentials.commands;

import com.earth2me.essentials.ChargeException;
import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Trade;
import com.earth2me.essentials.User;
import com.earth2me.essentials.craftbukkit.Inventories;
import com.earth2me.essentials.utils.MaterialUtil;
import com.earth2me.essentials.utils.StringUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.IUser;
import net.ess3.api.TranslatableException;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("repair")
@Aliases({"fix", "efix", "erepair"})
@Permission("essentials.repair")
public class Commandrepair {
    private final Essentials essentials;

    public Commandrepair(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        repair(player, null);
    }

    @Executes
    void run(final @Executor Player player, @RepairSuggestions @StringArg(WORD) final String action) {
        repair(player, action);
    }

    private void repair(final Player player, final String action) {
        essentials.recordCommand("repair");
        final User user = essentials.getUser(player);
        try {
            if (action == null || action.equalsIgnoreCase("hand") || !user.isAuthorized("essentials.repair.all")) {
                repairHand(user);
            } else if (action.equalsIgnoreCase("all")) {
                final Trade charge = new Trade("repair-all", essentials);
                charge.isAffordableFor(user);
                repairAll(user);
                charge.charge(user);
            } else {
                throw new NotEnoughArgumentsException();
            }
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "repair");
        }
    }

    public void repairHand(final User user) throws Exception {
        final ItemStack item = user.getItemInHand();
        if (item == null || item.getType().isBlock() || MaterialUtil.getDamage(item) == 0) {
            throw new TranslatableException("repairInvalidType");
        }

        if (!item.getEnchantments().isEmpty() && !essentials.getSettings().getRepairEnchanted() && !user.isAuthorized("essentials.repair.enchanted")) {
            throw new TranslatableException("repairEnchanted");
        }

        final String itemName = item.getType().toString().toLowerCase(Locale.ENGLISH);
        final Trade charge = getCharge(item.getType());

        charge.isAffordableFor(user);

        repairItem(item);

        charge.charge(user);
        user.getBase().updateInventory();
        user.sendTl("repair", itemName.replace('_', ' '));
    }

    public void repairAll(final User user) throws Exception {
        final List<String> repaired = new ArrayList<>();
        repairItems(Inventories.getInventory(user.getBase(), false), user, repaired);

        if (user.isAuthorized("essentials.repair.armor")) {
            repairItems(user.getBase().getInventory().getArmorContents(), user, repaired);
        }

        user.getBase().updateInventory();
        if (repaired.isEmpty()) {
            throw new TranslatableException("repairNone");
        } else {
            user.sendTl("repair", StringUtil.joinList(repaired));
        }
    }

    private void repairItem(final ItemStack item) throws Exception {
        final Material material = item.getType();
        if (material.isBlock() || material.getMaxDurability() < 1) {
            throw new TranslatableException("repairInvalidType");
        }

        if (MaterialUtil.getDamage(item) == 0) {
            throw new TranslatableException("repairAlreadyFixed");
        }

        MaterialUtil.setDamage(item, 0);
    }

    private void repairItems(final ItemStack[] items, final IUser user, final List<String> repaired) {
        for (final ItemStack item : items) {
            if (item == null || item.getType().isBlock() || MaterialUtil.getDamage(item) == 0) {
                continue;
            }

            final String itemName = item.getType().toString().toLowerCase(Locale.ENGLISH);
            final Trade charge = getCharge(item.getType());

            try {
                charge.isAffordableFor(user);
            } catch (final ChargeException ex) {
                user.sendMessage(ex.getMessage());
                continue;
            }
            if (!item.getEnchantments().isEmpty() && !essentials.getSettings().getRepairEnchanted() && !user.isAuthorized("essentials.repair.enchanted")) {
                continue;
            }

            try {
                repairItem(item);
            } catch (final Exception e) {
                continue;
            }
            try {
                charge.charge(user);
            } catch (final ChargeException ex) {
                user.sendMessage(ex.getMessage());
            }
            repaired.add(itemName.replace('_', ' '));
        }
    }

    private Trade getCharge(final Material material) {
        final String itemName = material.toString().toLowerCase(Locale.ENGLISH);
        return new Trade("repair-" + itemName.replace('_', '-'), new Trade("repair-item", essentials), essentials);
    }

    @CustomSuggestion
    public @interface RepairSuggestions {
    }

    @RepairSuggestions
    public static CompletableFuture<Suggestions> suggestRepairOptions(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        builder.suggest("hand");
        if (sender.hasPermission("essentials.repair.all")) {
            builder.suggest("all");
        }
        return builder.buildFuture();
    }
}
