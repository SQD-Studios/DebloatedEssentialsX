package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.craftbukkit.Inventories;
import com.earth2me.essentials.utils.FormatUtil;
import com.earth2me.essentials.utils.MaterialUtil;
import com.earth2me.essentials.utils.TriState;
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
import org.bukkit.plugin.Plugin;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("itemname")
@Aliases({"iname", "einame", "eitemname", "itemrename", "irename", "eitemrename", "eirename"})
@Permission("essentials.itemname")
public class Commanditemname {
    public static final String PERM_PREFIX = "essentials.itemname.prevent-type.";

    private final Essentials essentials;

    public Commanditemname(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void rename(final @Executor Player player, @ItemNameSuggestions @StringArg(GREEDY) final String input) {
        essentials.recordCommand("itemname");
        final User user = essentials.getUser(player);
        final ItemStack item = Inventories.getItemInHand(player);
        if (item == null || MaterialUtil.isAir(item.getType())) {
            user.sendTl("itemnameInvalidItem");
            return;
        }

        final TriState wildcard = user.isAuthorizedExact(PERM_PREFIX + "*");
        final TriState material = user.isAuthorizedExact(PERM_PREFIX + item.getType().name().toLowerCase());
        if ((wildcard == TriState.TRUE && material != TriState.FALSE) || ((wildcard != TriState.TRUE) && material == TriState.TRUE)) {
            user.sendTl("itemnameInvalidItem");
            return;
        }

        String name = FormatUtil.formatString(user, "essentials.itemname", input).trim();
        if (name.isEmpty()) {
            name = null;
        }

        final var itemMeta = item.getItemMeta();
        itemMeta.setDisplayName(name);
        item.setItemMeta(itemMeta);
        user.sendTl(name == null ? "itemnameClear" : "itemnameSuccess", name);
    }

    @CustomSuggestion
    public @interface ItemNameSuggestions {
    }

    @ItemNameSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestCurrentName(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        if (context.getSource().getSender() instanceof Player player) {
            final ItemStack item = Inventories.getItemInHand(player);
            for (final Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
                if (plugin instanceof Essentials essentials && item != null && !MaterialUtil.isAir(item.getType())
                        && item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
                    builder.suggest(FormatUtil.unformatString(essentials.getUser(player), "essentials.itemname", item.getItemMeta().getDisplayName()));
                    break;
                }
            }
        }
        return builder.buildFuture();
    }
}
