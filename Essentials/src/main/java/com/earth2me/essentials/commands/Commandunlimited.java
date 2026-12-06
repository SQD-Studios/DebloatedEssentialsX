package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.craftbukkit.Inventories;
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
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.StringJoiner;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("unlimited")
@Aliases({"eunlimited", "ul", "unl", "eul", "eunl"})
@Permission("essentials.unlimited")
public class Commandunlimited {
    private final Essentials essentials;

    public Commandunlimited(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        essentials.recordCommand("unlimited");
        final CommandSource source = new CommandSource(essentials, player);
        essentials.showError(source, new NotEnoughArgumentsException(), "unlimited");
    }

    @Executes
    void run(final @Executor Player player, @ItemSuggestions @StringArg(WORD) final String item) {
        execute(player, item, null);
    }

    @Executes
    void run(final @Executor Player player, @ItemSuggestions @StringArg(WORD) final String item, @TargetSuggestions @StringArg(WORD) final String target) {
        execute(player, item, target);
    }

    private void execute(final Player player, final String item, final String targetName) {
        essentials.recordCommand("unlimited");
        final CommandSource source = new CommandSource(essentials, player);
        final User user = essentials.getUser(player);

        try {
            User target = user;
            if (targetName != null && user.isAuthorized("essentials.unlimited.others")) {
                target = essentials.matchUser(essentials.getServer(), user, targetName, user.canInteractVanished(), false);
            }

            if (item.equalsIgnoreCase("list")) {
                user.sendComponent(essentials.getAdventureFacet().deserializeMiniMessage(getList(user, target)));
            } else if (item.equalsIgnoreCase("clear")) {
                for (final Material material : new HashSet<>(target.getUnlimited())) {
                    if (material != null) {
                        toggleUnlimited(user, target, material.toString());
                    }
                }
            } else {
                toggleUnlimited(user, target, item);
            }
        } catch (final Exception exception) {
            essentials.showError(source, exception, "unlimited");
        }
    }

    private String getList(final User sendTo, final User target) {
        final StringBuilder output = new StringBuilder();
        output.append(sendTo.playerTl("unlimitedItems")).append(" ");
        final Set<Material> items = target.getUnlimited();
        if (items.isEmpty()) {
            output.append(sendTo.playerTl("none"));
        }
        final StringJoiner joiner = new StringJoiner(", ");
        for (final Material material : items) {
            if (material == null) {
                continue;
            }
            joiner.add(material.toString().toLowerCase(Locale.ENGLISH).replace("_", ""));
        }
        output.append(joiner);

        return output.toString();
    }

    private void toggleUnlimited(final User user, final User target, final String item) throws Exception {
        final ItemStack stack = essentials.getItemDb().get(item, 1);
        stack.setAmount(Math.min(stack.getType().getMaxStackSize(), 2));

        final String itemname = stack.getType().toString().toLowerCase(Locale.ENGLISH).replace("_", "");
        if (essentials.getSettings().permissionBasedItemSpawn() && !user.isAuthorized("essentials.unlimited.item-all") && !user.isAuthorized("essentials.unlimited.item-" + itemname) && !((stack.getType() == Material.WATER_BUCKET || stack.getType() == Material.LAVA_BUCKET) && user.isAuthorized("essentials.unlimited.item-bucket"))) {
            throw new TranslatableException("unlimitedItemPermission", itemname);
        }

        String message = "disableUnlimited";
        boolean enableUnlimited = false;
        if (!target.hasUnlimited(stack)) {
            message = "enableUnlimited";
            enableUnlimited = true;
            if (!Inventories.containsAtLeast(target.getBase(), stack, stack.getAmount())) {
                Inventories.addItem(target.getBase(), stack);
            }
        }

        if (user != target) {
            user.sendTl(message, itemname, target.getDisplayName());
        }
        target.sendTl(message, itemname, target.getDisplayName());
        target.setUnlimited(stack, enableUnlimited);
    }

    @CustomSuggestion
    public @interface ItemSuggestions {
    }

    @ItemSuggestions
    public static CompletableFuture<Suggestions> suggestItems(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        builder.suggest("list").suggest("clear");
        for (final Material material : Material.values()) {
            if (material.isItem()) {
                builder.suggest(material.toString().toLowerCase(Locale.ENGLISH).replace("_", ""));
            }
        }
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface TargetSuggestions {
    }

    @TargetSuggestions
    public static CompletableFuture<Suggestions> suggestTargets(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = (Essentials) Bukkit.getPluginManager().getPlugin("Essentials");
        if (essentials == null) {
            return builder.buildFuture();
        }

        final CommandSource source = new CommandSource(essentials, context.getSource().getSender());
        final Player viewer = source.getPlayer();
        final boolean showHidden = viewer != null && essentials.getUser(viewer).canInteractVanished();
        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (viewer == null || viewer.canSee(player) || showHidden) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }
}
