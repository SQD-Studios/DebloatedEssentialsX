package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.MetaItemStack;
import com.earth2me.essentials.User;
import com.earth2me.essentials.craftbukkit.Inventories;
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
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("give")
@Aliases("egive")
@Permission("essentials.give")
public class Commandgive {
    private final Essentials ess;

    public Commandgive(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @GiveSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            if (args.length < 2) {
                throw new NotEnoughArgumentsException();
            }

            ItemStack stack = ess.getItemDb().get(args[1]);
            final String itemname = stack.getType().toString().toLowerCase(Locale.ENGLISH).replace("_", "");
            if (sender.isPlayer() && !ess.getUser(sender.getPlayer()).canSpawnItem(stack.getType())) {
                throw new TranslatableException("cantSpawnItem", itemname);
            }

            try {
                if (args.length > 2 && Integer.parseInt(args[2]) > 0) {
                    stack.setAmount(Integer.parseInt(args[2]));
                } else if (ess.getSettings().getDefaultStackSize() > 0) {
                    stack.setAmount(ess.getSettings().getDefaultStackSize());
                } else if (ess.getSettings().getOversizedStackSize() > 0 && sender.isAuthorized("essentials.oversizedstacks")) {
                    stack.setAmount(ess.getSettings().getOversizedStackSize());
                }
            } catch (final NumberFormatException exception) {
                throw new NotEnoughArgumentsException();
            }

            final MetaItemStack metaStack = new MetaItemStack(stack);
            if (!metaStack.canSpawn()) {
                throw new TranslatableException("unableToSpawnItem", itemname);
            }
            if (args.length > 3) {
                final User senderUser = sender.isPlayer() ? ess.getUser(sender.getPlayer()) : null;
                final boolean allowUnsafe = ess.getSettings().allowUnsafeEnchantments()
                    && (senderUser == null || senderUser.isAuthorized("essentials.enchantments.allowunsafe"));
                final int metaStart = NumberUtil.isInt(args[3]) ? 4 : 3;
                if (args.length > metaStart) {
                    metaStack.parseStringMeta(sender, allowUnsafe, args, metaStart, ess);
                }
                stack = metaStack.getItemStack();
            }

            if (stack.getType() == Material.AIR) {
                throw new TranslatableException("cantSpawnItem", "Air");
            }

            final String itemName = stack.getType().toString().toLowerCase(Locale.ENGLISH).replace('_', ' ');
            final boolean dropItemsIfFull = ess.getSettings().isDropItemsIfFull();
            final ItemStack finalStack = stack;
            for (final User player : CommandTargetUtil.onlineUsers(ess, sender, args[0])) {
                sender.sendTl("giveSpawn", finalStack.getAmount(), itemName, player.getDisplayName());
                final Map<Integer, ItemStack> leftovers = Inventories.addItem(player.getBase(),
                    player.isAuthorized("essentials.oversizedstacks") ? ess.getSettings().getOversizedStackSize() : 0, finalStack);
                for (final ItemStack item : leftovers.values()) {
                    if (dropItemsIfFull) {
                        final World world = player.getWorld();
                        world.dropItemNaturally(player.getLocation(), item);
                    } else {
                        sender.sendTl("giveSpawnFailure", item.getAmount(), itemName, player.getDisplayName());
                    }
                }
                player.getBase().updateInventory();
            }
        } catch (final Exception exception) {
            ess.showError(sender, exception, "give");
        }
    }

    @CustomSuggestion
    public @interface GiveSuggestions {
    }

    @GiveSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        if (args.length == 1) {
            for (final User user : essentials.getOnlineUsers()) {
                if (essentials.canInteractWith(sender, user)) {
                    builder.suggest(user.getName());
                }
            }
            return builder.buildFuture();
        }
        final SuggestionsBuilder argumentBuilder = builder.createOffset(builder.getStart() + argumentOffset(args));
        if (args.length == 2) {
            essentials.getItemDb().listNames().forEach(argumentBuilder::suggest);
        } else if (args.length == 3) {
            argumentBuilder.suggest("1").suggest("64");
        } else if (args.length == 4) {
            argumentBuilder.suggest("0");
        }
        return argumentBuilder.buildFuture();
    }

    private static int argumentOffset(final String[] args) {
        int offset = 0;
        for (int i = 0; i < args.length - 1; i++) {
            offset += args[i].length() + 1;
        }
        return offset;
    }
}
