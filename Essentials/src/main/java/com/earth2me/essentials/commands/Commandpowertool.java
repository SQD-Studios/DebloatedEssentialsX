package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.craftbukkit.Inventories;
import com.earth2me.essentials.utils.StringUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import net.ess3.provider.KnownCommandsProvider;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("powertool")
@Permission("essentials.powertool")
public class Commandpowertool {
    private final Essentials essentials;

    public Commandpowertool(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, null);
    }

    @Executes
    void run(final CommandSender sender, @PowerToolSuggestions @StringArg(GREEDY) final String command) {
        execute(sender, command);
    }

    private void execute(final CommandSender commandSender, final String input) {
        essentials.recordCommand("powertool");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            if (commandSender instanceof Player player) {
                final User user = essentials.getUser(player);
                updatePowertool(sender, user, Inventories.getItemInHand(player), input);
                return;
            }

            if (input == null) {
                throw new Exception("When running from console, usage is: /powertool <player> <itemid> <command>");
            }
            final String[] args = input.trim().split("\\s+", 3);
            if (args.length < 3) {
                throw new Exception("When running from console, usage is: /powertool <player> <itemid> <command>");
            }

            final User user = essentials.matchUser(essentials.getServer(), null, args[0], true, true);
            final ItemStack itemStack = essentials.getItemDb().get(args[1]);
            updatePowertool(sender, user, itemStack, args[2]);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "powertool");
        }
    }

    private void updatePowertool(final CommandSource sender, final User user, final ItemStack itemStack, String command) throws Exception {
        if (command != null && command.equalsIgnoreCase("d:")) {
            user.clearAllPowertools();
            sender.sendTl("powerToolClearAll");
            return;
        }

        if (itemStack == null || itemStack.getType() == Material.AIR) {
            throw new TranslatableException("powerToolAir");
        }

        final String itemName = itemStack.getType().toString().toLowerCase(Locale.ENGLISH).replace("_", " ");
        final List<String> powertools = user.getPowertool(itemStack) != null ? user.getPowertool(itemStack) : new ArrayList<>();

        if (command != null && !command.isEmpty()) {
            if (command.equalsIgnoreCase("l:")) {
                if (powertools.isEmpty()) {
                    throw new TranslatableException("powerToolListEmpty", itemName);
                }
                sender.sendTl("powerToolList", StringUtil.joinList(powertools), itemName);
                return;
            }
            if (command.startsWith("r:")) {
                command = command.substring(2);
                if (!powertools.contains(command)) {
                    throw new TranslatableException("powerToolNoSuchCommandAssigned", command, itemName);
                }

                powertools.remove(command);
                sender.sendTl("powerToolRemove", command, itemName);
            } else {
                if (command.startsWith("a:")) {
                    if (sender.isPlayer() && !essentials.getUser(sender.getPlayer()).isAuthorized("essentials.powertool.append")) {
                        throw new TranslatableException("noPerm", "essentials.powertool.append");
                    }
                    command = command.substring(2);
                    if (powertools.contains(command)) {
                        throw new TranslatableException("powerToolAlreadySet", command, itemName);
                    }
                } else if (!powertools.isEmpty()) {
                    powertools.clear();
                }

                powertools.add(command);
                sender.sendTl("powerToolAttach", StringUtil.joinList(powertools), itemName);
            }
        } else {
            powertools.clear();
            sender.sendTl("powerToolRemoveAll", itemName);
        }

        if (!user.arePowerToolsEnabled()) {
            user.setPowerToolsEnabled(true);
            user.sendTl("powerToolsEnabled");
        }
        user.setPowertool(itemStack, powertools);
    }

    @CustomSuggestion
    public @interface PowerToolSuggestions {
    }

    @PowerToolSuggestions
    public static CompletableFuture<Suggestions> suggestPowerToolOptions(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        if (sender instanceof Player player) {
            final User user = essentials.getUser(player);
            suggestOptions(essentials, user, Inventories.getItemInHand(player), builder, user.isAuthorized("essentials.powertool.append"));
            return builder.buildFuture();
        }

        final String input = context.getInput().substring(builder.getStart());
        final int firstSpace = input.indexOf(' ');
        if (firstSpace < 0) {
            for (final Player player : essentials.getServer().getOnlinePlayers()) {
                builder.suggest(player.getName());
            }
            return builder.buildFuture();
        }

        final int itemStart = firstSpace + 1;
        final int secondSpace = input.indexOf(' ', itemStart);
        if (secondSpace < 0) {
            final SuggestionsBuilder itemBuilder = builder.createOffset(builder.getStart() + itemStart);
            for (final String itemName : essentials.getItemDb().listNames()) {
                itemBuilder.suggest(itemName);
            }
            return itemBuilder.buildFuture();
        }

        final SuggestionsBuilder commandBuilder = builder.createOffset(builder.getStart() + secondSpace + 1);
        try {
            final String[] args = input.trim().split("\\s+", 3);
            final User user = essentials.matchUser(essentials.getServer(), null, args[0], true, true);
            final ItemStack itemStack = essentials.getItemDb().get(args[1]);
            suggestOptions(essentials, user, itemStack, commandBuilder, true);
        } catch (final Exception ignored) {
        }
        return commandBuilder.buildFuture();
    }

    private static void suggestOptions(final Essentials essentials, final User user, final ItemStack itemStack, final SuggestionsBuilder builder, final boolean canAppend) {
        builder.suggest("d:").suggest("c:").suggest("l:");
        if (canAppend) {
            suggestCommands(essentials, builder);
        }

        if (itemStack == null || itemStack.getType() == Material.AIR) {
            return;
        }
        final List<String> powertools = user.getPowertool(itemStack);
        if (powertools != null) {
            for (final String tool : powertools) {
                builder.suggest("r:" + tool);
            }
        }
    }

    private static void suggestCommands(final Essentials essentials, final SuggestionsBuilder builder) {
        for (final org.bukkit.command.Command command : essentials.provider(KnownCommandsProvider.class).getKnownCommands().values()) {
            if (command instanceof PluginIdentifiableCommand) {
                builder.suggest("a:" + command.getName());
            }
        }
    }
}
