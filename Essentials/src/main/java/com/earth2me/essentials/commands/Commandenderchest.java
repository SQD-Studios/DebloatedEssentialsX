package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("enderchest")
@Aliases({"echest", "eechest", "eenderchest", "endersee", "eendersee", "ec", "eec"})
@Permission("essentials.enderchest")
public class Commandenderchest {
    private static final String OTHERS_PERMISSION = "essentials.enderchest.others";
    private final Essentials essentials;

    public Commandenderchest(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void openSelf(final @Executor Player player) {
        essentials.recordCommand("enderchest");
        open(essentials.getUser(player), essentials.getUser(player));
    }

    @Executes
    void openTarget(final CommandSender sender, @PlayerSuggestions @StringArg(WORD) final String targetName) {
        essentials.recordCommand("enderchest");
        final CommandSource source = new CommandSource(essentials, sender);
        if (!(sender instanceof Player player)) {
            essentials.showError(source, new PlayerNotFoundException(), "enderchest");
            return;
        }
        final User user = essentials.getUser(player);
        if (!user.isAuthorized(OTHERS_PERMISSION)) {
            open(user, user);
            return;
        }
        try {
            final User target = essentials.matchUser(essentials.getServer(), user, targetName, user.canInteractVanished(), false);
            open(user, target);
        } catch (final Exception exception) {
            essentials.showError(source, exception, "enderchest");
        }
    }

    private void open(final User user, final User target) {
        user.getBase().closeInventory();
        user.getBase().openInventory(target.getBase().getEnderChest());
        user.setEnderSee(!target.equals(user));
    }

    @CustomSuggestion
    public @interface PlayerSuggestions {
    }

    @PlayerSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        if (sender.hasPermission(OTHERS_PERMISSION)) {
            for (final Player player : Bukkit.getOnlinePlayers()) {
                if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                    builder.suggest(player.getName());
                }
            }
        }
        return builder.buildFuture();
    }
}
