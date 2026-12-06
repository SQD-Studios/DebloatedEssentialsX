package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.MetaItemStack;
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
import net.strokkur.commands.permission.Permission;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("item")
@Aliases({"i", "eitem", "ei"})
@Permission("essentials.item")
public class Commanditem {
    private final Essentials ess;

    public Commanditem(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @ItemSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        try {
            if (!sender.isPlayer()) {
                throw new NotEnoughArgumentsException();
            }
            final User user = ess.getUser(sender.getPlayer());
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            if (args.length == 0) {
                throw new NotEnoughArgumentsException();
            }

            ItemStack stack = ess.getItemDb().get(args[0]);

            final String itemname = stack.getType().toString().toLowerCase(Locale.ENGLISH).replace("_", "");
            if (!user.canSpawnItem(stack.getType())) {
                throw new TranslatableException("cantSpawnItem", itemname);
            }

            try {
                if (args.length > 1 && Integer.parseInt(args[1]) > 0) {
                    stack.setAmount(Integer.parseInt(args[1]));
                } else if (ess.getSettings().getDefaultStackSize() > 0) {
                    stack.setAmount(ess.getSettings().getDefaultStackSize());
                } else if (ess.getSettings().getOversizedStackSize() > 0 && user.isAuthorized("essentials.oversizedstacks")) {
                    stack.setAmount(ess.getSettings().getOversizedStackSize());
                }
            } catch (final NumberFormatException exception) {
                throw new NotEnoughArgumentsException();
            }

            final MetaItemStack metaStack = new MetaItemStack(stack);
            if (!metaStack.canSpawn()) {
                throw new TranslatableException("unableToSpawnItem", itemname);
            }

            if (args.length > 2) {
                final boolean allowUnsafe = ess.getSettings().allowUnsafeEnchantments() && user.isAuthorized("essentials.enchantments.allowunsafe");
                metaStack.parseStringMeta(user.getSource(), allowUnsafe, args, 2, ess);
                stack = metaStack.getItemStack();
            }

            if (stack.getType() == Material.AIR) {
                throw new TranslatableException("cantSpawnItem", "Air");
            }

            final String displayName = stack.getType().toString().toLowerCase(Locale.ENGLISH).replace('_', ' ');
            user.sendTl("itemSpawn", stack.getAmount(), displayName);
            Inventories.addItem(user.getBase(), user.isAuthorized("essentials.oversizedstacks") ? ess.getSettings().getOversizedStackSize() : 0, stack);
            user.getBase().updateInventory();
        } catch (final Exception exception) {
            ess.showError(sender, exception, "item");
        }
    }

    @CustomSuggestion
    public @interface ItemSuggestions {
    }

    @ItemSuggestions
    public static CompletableFuture<Suggestions> suggestItemArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        if (args.length == 1) {
            essentials.getItemDb().listNames().forEach(builder::suggest);
        } else if (args.length == 2) {
            builder.suggest("1").suggest("64");
        } else if (args.length == 3) {
            builder.suggest("0");
        }
        return builder.buildFuture();
    }
}
