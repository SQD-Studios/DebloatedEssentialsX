package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.craftbukkit.Inventories;
import com.earth2me.essentials.utils.TriState;
import com.earth2me.essentials.utils.VersionUtil;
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
import org.bukkit.inventory.PlayerInventory;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("hat")
@Aliases({"ehat", "head", "ehead"})
@Permission("essentials.hat")
public class Commandhat {
    public static final String PERM_PREFIX = "essentials.hat.prevent-type.";

    private final Essentials essentials;

    public Commandhat(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        runHat(player, null);
    }

    @Executes
    void runWithArgument(final @Executor Player player, @HatModeSuggestions @StringArg(WORD) final String argument) {
        runHat(player, argument);
    }

    private void runHat(final Player player, final String argument) {
        essentials.recordCommand("hat");
        final User user = essentials.getUser(player);
        if (argument == null || (!argument.contains("rem") && !argument.contains("off") && !argument.equalsIgnoreCase("0"))) {
            final ItemStack hand = Inventories.getItemInMainHand(user.getBase());
            if (hand == null || hand.getType() == Material.AIR) {
                user.sendTl("hatFail");
                return;
            }

            final TriState wildcard = user.isAuthorizedExact(PERM_PREFIX + "*");
            final TriState material = user.isAuthorizedExact(PERM_PREFIX + hand.getType().name().toLowerCase());
            if ((wildcard == TriState.TRUE && material != TriState.FALSE) || ((wildcard != TriState.TRUE) && material == TriState.TRUE)) {
                user.sendTl("hatFail");
                return;
            }

            if (hand.getType().getMaxDurability() != 0) {
                user.sendTl("hatArmor");
                return;
            }

            final PlayerInventory inv = user.getBase().getInventory();
            final ItemStack head = inv.getHelmet();
            if (head != null && head.getEnchantments().containsKey(Enchantment.BINDING_CURSE) && !user.isAuthorized("essentials.hat.ignore-binding")) {
                user.sendTl("hatCurse");
                return;
            }
            inv.setHelmet(hand);
            Inventories.setItemInMainHand(user.getBase(), head);
            user.sendTl("hatPlaced");
            return;
        }

        final PlayerInventory inv = user.getBase().getInventory();
        final ItemStack head = inv.getHelmet();
        if (head == null || head.getType() == Material.AIR) {
            user.sendTl("hatEmpty");
        } else if (head.getEnchantments().containsKey(Enchantment.BINDING_CURSE) && !user.isAuthorized("essentials.hat.ignore-binding")) {
            user.sendTl("hatCurse");
        } else {
            final ItemStack air = new ItemStack(Material.AIR);
            inv.setHelmet(air);
            Inventories.addItem(user.getBase(), head);
            user.sendTl("hatRemoved");
        }
    }

    @CustomSuggestion
    public @interface HatModeSuggestions {
    }

    @HatModeSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestModes(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        builder.suggest("remove");
        builder.suggest("wear");
        return builder.buildFuture();
    }
}
