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
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("lightning")
@Aliases({"elightning", "shock", "eshock", "smite", "esmite", "strike", "estrike", "thor", "ethor"})
@Permission("essentials.lightning")
public class Commandlightning {
    private final Essentials essentials;

    public Commandlightning(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void strikeAtTargetBlock(final @Executor Player player) {
        essentials.recordCommand("lightning");
        player.getWorld().strikeLightning(essentials.getUser(player).getTargetBlock(600).getLocation());
    }

    @Executes
    void strikePlayer(final CommandSender commandSender, @LightningPlayerSuggestions @StringArg(WORD) final String targetName) {
        strikePlayer(commandSender, targetName, 5);
    }

    @Executes
    void strikePlayerWithPower(final CommandSender commandSender, @LightningPlayerSuggestions @StringArg(WORD) final String targetName, @StringArg(WORD) final String powerText) {
        int power = 5;
        try {
            power = Integer.parseInt(powerText);
        } catch (final NumberFormatException ignored) {
        }
        strikePlayer(commandSender, targetName, power);
    }

    private void strikePlayer(final CommandSender commandSender, final String targetName, final int power) {
        essentials.recordCommand("lightning");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        if (sender.isPlayer() && !sender.isAuthorized("essentials.lightning.others")) {
            sender.getPlayer().getWorld().strikeLightning(essentials.getUser(sender.getPlayer()).getTargetBlock(600).getLocation());
            return;
        }

        final List<Player> matches = essentials.getServer().matchPlayer(targetName);
        final List<Player> targets = new ArrayList<>();
        for (final Player target : matches) {
            if (!sender.isPlayer() || essentials.getUser(sender.getPlayer()).canInteractVanished() || sender.getPlayer().canSee(target)) {
                targets.add(target);
            }
        }
        if (targets.isEmpty()) {
            essentials.showError(sender, new PlayerNotFoundException(), "lightning");
            return;
        }

        for (final Player target : targets) {
            final User user = essentials.getUser(target);
            sender.sendTl("lightningUse", user.getDisplayName());
            final LightningStrike strike = target.getWorld().strikeLightningEffect(target.getLocation());
            if (!user.isGodModeEnabled()) {
                target.damage(power, strike);
            }
            if (essentials.getSettings().warnOnSmite()) {
                user.sendTl("lightningSmited");
            }
        }
    }

    @CustomSuggestion
    public @interface LightningPlayerSuggestions {
    }

    @LightningPlayerSuggestions
    public static CompletableFuture<Suggestions> suggestPlayers(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }
}
