package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;
import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("invsee")
@Aliases("einvsee")
@Permission("essentials.invsee")
public class Commandinvsee {
    private final Essentials essentials;

    public Commandinvsee(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        execute(player, null, null);
    }

    @Executes
    void run(final @Executor Player player, @PlayerSuggestions @StringArg(WORD) final String targetName) {
        execute(player, targetName, null);
    }

    @Executes
    void run(final @Executor Player player, @PlayerSuggestions @StringArg(WORD) final String targetName, @StringArg(GREEDY) final String equipmentArgument) {
        execute(player, targetName, equipmentArgument);
    }

    private void execute(final Player player, final String targetName, final String equipmentArgument) {
        essentials.recordCommand("invsee");
        final User user = essentials.getUser(player);
        try {
            if (targetName == null) {
                throw new NotEnoughArgumentsException();
            }

            final User target = essentials.matchUser(essentials.getServer(), user, targetName, user.canInteractVanished(), false);
            if (user == target) {
                user.sendTl("invseeNoSelf");
                return;
            }

            final Inventory inventory;
            if (equipmentArgument != null && user.isAuthorized("essentials.invsee.equip")) {
                inventory = essentials.getServer().createInventory(target.getBase(), 9, user.playerTl("equipped"));
                inventory.setContents(target.getBase().getInventory().getArmorContents());
                inventory.setItem(4, target.getBase().getInventory().getItemInOffHand());
            } else {
                inventory = target.getBase().getInventory();
            }
            player.closeInventory();
            player.openInventory(inventory);
            user.setInvSee(true);
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "invsee");
        }
    }

    @CustomSuggestion
    public @interface PlayerSuggestions {
    }

    @PlayerSuggestions
    public static CompletableFuture<Suggestions> suggestPlayers(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player viewer)) {
            return builder.buildFuture();
        }

        final User user = essentials.getUser(viewer);
        final boolean showHidden = user.canInteractVanished();
        for (final Player player : essentials.getServer().getOnlinePlayers()) {
            if (!player.equals(viewer) && (viewer.canSee(player) || showHidden)) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }
}
