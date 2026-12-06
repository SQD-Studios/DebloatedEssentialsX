package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.craftbukkit.Inventories;
import com.earth2me.essentials.utils.NumberUtil;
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
import net.strokkur.commands.permission.Permission;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("clearinventory")
@Aliases({"ci", "eci", "clean", "eclean", "clear", "eclear", "clearinvent", "eclearinvent", "eclearinventory"})
@Permission("essentials.clearinventory")
public class Commandclearinventory {
    private static final int EXTENDED_CAP = 8;
    private final Essentials ess;

    public Commandclearinventory(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @ClearSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            final User user = sender.isPlayer() ? ess.getUser(sender.getPlayer()) : null;
            final boolean allowOthers = user == null || user.isAuthorized("essentials.clearinventory.others");
            final boolean allowAll = user == null || user.isAuthorized("essentials.clearinventory.all")
                || user.isAuthorized("essentials.clearinventory.multiple");
            parseCommand(ess.getServer(), sender, "clearinventory", args, allowOthers, allowAll);
        } catch (final Exception exception) {
            ess.showError(sender, exception, "clearinventory");
        }
    }

    private void parseCommand(final Server server, final CommandSource sender, final String commandLabel, final String[] args, final boolean allowOthers, final boolean allowAll)
        throws Exception {
        Collection<Player> players = new ArrayList<>();
        final User senderUser = ess.getUser(sender.getPlayer());
        String previousClearCommand = "";

        int offset = 0;

        if (sender.isPlayer()) {
            players.add(sender.getPlayer());
            // Clear previous command execution before potential errors to reset confirmation.
            previousClearCommand = senderUser.getConfirmingClearCommand();
            senderUser.setConfirmingClearCommand(null);
        }

        if (allowAll && args.length > 0 && args[0].contentEquals("*")) {
            sender.sendTl("inventoryClearingFromAll");
            offset = 1;
            players = ess.getOnlinePlayers();
        } else if (allowOthers && args.length > 0 && args[0].trim().length() > 2) {
            offset = 1;
            players = server.matchPlayer(args[0].trim());
        }

        if (players.size() < 1) {
            throw new PlayerNotFoundException();
        }

        // Confirm
        final String formattedCommand = formatCommand(commandLabel, args);
        if (senderUser != null && senderUser.isPromptingClearConfirm()) {
            if (!formattedCommand.equals(previousClearCommand)) {
                senderUser.setConfirmingClearCommand(formattedCommand);
                senderUser.sendTl("confirmClear", formattedCommand);
                return;
            }
        }

        for (final Player player : players) {
            clearHandler(sender, player, args, offset, players.size() < EXTENDED_CAP);
        }
    }

    protected void clearHandler(final CommandSource sender, final Player player, final String[] args, final int offset, final boolean showExtended) throws TranslatableException {
        ClearHandlerType type = ClearHandlerType.ALL_EXCEPT_ARMOR;
        final Set<Item> items = new HashSet<>();
        int amount = -1;

        if (args.length > (offset + 1) && NumberUtil.isInt(args[offset + 1])) {
            amount = Integer.parseInt(args[offset + 1]);
        }
        if (args.length > offset) {
            if (args[offset].equalsIgnoreCase("**")) {
                type = ClearHandlerType.ALL_INCLUDING_ARMOR;
            } else if (!args[offset].equalsIgnoreCase("*")) {
                final String[] split = args[offset].split(",");
                for (final String item : split) {
                    final String[] itemParts = item.split(":");
                    short data;
                    try {
                        data = Short.parseShort(itemParts[1]);
                    } catch (final Exception e) {
                        data = 0;
                    }
                    try {
                        items.add(new Item(ess.getItemDb().get(itemParts[0]).getType(), data));
                    } catch (final Exception ignored) {
                    }
                }
                type = ClearHandlerType.SPECIFIC_ITEM;
            }
        }

        if (type != ClearHandlerType.SPECIFIC_ITEM) {
            final boolean armor = type == ClearHandlerType.ALL_INCLUDING_ARMOR;
            if (showExtended) {
                sender.sendTl(armor ? "inventoryClearingAllArmor" : "inventoryClearingAllItems", player.getDisplayName());
            }
            Inventories.removeItems(player, item -> true, armor);
        } else {
            for (final Item item : items) {
                final ItemStack stack = new ItemStack(item.getMaterial());

                // can't remove a negative amount of items. (it adds them)
                if (amount < -1) {
                    throw new TranslatableException("cannotRemoveNegativeItems");
                }

                // amount -1 means all items will be cleared
                if (amount == -1) {
                    final int removedAmount = Inventories.removeItemSimilar(player, stack, true);
                    if (removedAmount > 0 || showExtended) {
                        sender.sendTl("inventoryClearingStack", removedAmount, stack.getType().toString().toLowerCase(Locale.ENGLISH), player.getDisplayName());
                    }
                } else {
                    if (Inventories.removeItemAmount(player, stack, amount)) {
                        sender.sendTl("inventoryClearingStack", amount, stack.getType().toString().toLowerCase(Locale.ENGLISH), player.getDisplayName());
                    } else {
                        if (showExtended) {
                            sender.sendTl("inventoryClearFail", player.getDisplayName(), amount, stack.getType().toString().toLowerCase(Locale.ENGLISH));
                        }
                    }
                }
            }
        }
    }

    @CustomSuggestion
    public @interface ClearSuggestions {
    }

    @ClearSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        final boolean canTargetOthers = !sender.isPlayer() || sender.isAuthorized("essentials.clearinventory.others");
        final boolean canClearAll = !sender.isPlayer() || sender.isAuthorized("essentials.clearinventory.all")
            || sender.isAuthorized("essentials.clearinventory.multiple");

        if (args.length == 1 && canTargetOthers) {
            for (final User user : essentials.getOnlineUsers()) {
                if (essentials.canInteractWith(sender, user)) {
                    builder.suggest(essentials.getSettings().changeTabCompleteName()
                        ? com.earth2me.essentials.utils.FormatUtil.stripFormat(user.getDisplayName()) : user.getName());
                }
            }
            if (canClearAll) {
                builder.suggest("*");
            }
            return builder.buildFuture();
        }

        final SuggestionsBuilder itemBuilder = args.length > 1
            ? builder.createOffset(builder.getStart() + args[0].length() + 1) : builder;
        essentials.getItemDb().listNames().forEach(itemBuilder::suggest);
        itemBuilder.suggest("*").suggest("**");
        return itemBuilder.buildFuture();
    }

    private String formatCommand(final String commandLabel, final String[] args) {
        if (args == null || args.length == 0) {
            return "/" + commandLabel;
        }
        return "/" + commandLabel + " " + StringUtil.joinList(" ", (Object[]) args);
    }

    private enum ClearHandlerType {
        ALL_EXCEPT_ARMOR, ALL_INCLUDING_ARMOR, SPECIFIC_ITEM
    }

    private static class Item {
        private final Material material;
        private final short data;

        Item(final Material material, final short data) {
            this.material = material;
            this.data = data;
        }

        public Material getMaterial() {
            return material;
        }

        public short getData() {
            return data;
        }
    }
}
