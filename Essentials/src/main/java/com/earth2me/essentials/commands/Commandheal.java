package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.FormatUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason;
import org.bukkit.potion.PotionEffect;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("heal")
@Aliases("eheal")
@Permission("essentials.heal")
public class Commandheal {
    private final Essentials essentials;

    public Commandheal(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, null);
    }

    @Executes
    void run(final CommandSender sender, @HealTargetSuggestions @StringArg(WORD) final String targetName) {
        execute(sender, targetName);
    }

    private void execute(final CommandSender commandSender, final String targetName) {
        essentials.recordCommand("heal");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        final User sourceUser = commandSender instanceof Player ? essentials.getUser((Player) commandSender) : null;
        try {
            if (sourceUser != null && !sourceUser.isAuthorized("essentials.heal.cooldown.bypass")) {
                sourceUser.healCooldown();
            }

            if (sourceUser != null && (targetName == null || !sourceUser.isAuthorized("essentials.heal.others"))) {
                healPlayer(sender, sourceUser);
                return;
            }

            if (targetName == null) {
                throw new NotEnoughArgumentsException();
            }

            if (sourceUser != null && (targetName.equals("@s") || targetName.equals("@p"))) {
                healPlayer(sender, sourceUser);
                return;
            }

            final boolean skipHidden = sourceUser != null && !sourceUser.canInteractVanished();
            if (targetName.equals("*") || targetName.equals("**")) {
                for (final User onlineUser : essentials.getOnlineUsers()) {
                    if (!skipHidden || !onlineUser.isHidden(sourceUser.getBase()) || !onlineUser.isHiddenFrom(sourceUser.getBase())) {
                        healPlayer(sender, onlineUser);
                    }
                }
                return;
            }

            final List<Player> matches = essentials.getServer().matchPlayer(targetName);
            if (!matches.isEmpty()) {
                for (final Player match : matches) {
                    final User target = essentials.getUser(match);
                    if (!skipHidden || !target.isHidden(sourceUser.getBase()) || !target.isHiddenFrom(sourceUser.getBase())) {
                        healPlayer(sender, target);
                    }
                }
                return;
            }

            if (targetName.trim().length() < 2) {
                throw new PlayerNotFoundException();
            }
            final String matchText = targetName.toLowerCase(Locale.ENGLISH);
            boolean foundUser = false;
            for (final User onlineUser : essentials.getOnlineUsers()) {
                if (skipHidden && onlineUser.isHidden(sourceUser.getBase()) && onlineUser.isHiddenFrom(sourceUser.getBase())) {
                    continue;
                }
                if (FormatUtil.stripFormat(onlineUser.getDisplayName()).toLowerCase(Locale.ENGLISH).contains(matchText)) {
                    foundUser = true;
                    healPlayer(sender, onlineUser);
                }
            }
            if (!foundUser) {
                throw new PlayerNotFoundException();
            }
        }
        catch (final Exception exception) {
            essentials.showError(sender, exception, "heal");
        }
    }

    private void healPlayer(final CommandSource sender, final User user) throws Exception {
        final Player player = user.getBase();
        if (player.getHealth() == 0) {
            throw new PlayerExemptException("healDead");
        }

        final double amount = player.getMaxHealth() - player.getHealth();
        final EntityRegainHealthEvent event = new EntityRegainHealthEvent(player, amount, RegainReason.CUSTOM);
        essentials.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }

        player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + event.getAmount()));
        player.setFoodLevel(20);
        player.setFireTicks(0);
        player.setRemainingAir(player.getMaximumAir());
        user.sendTl("heal");
        if (essentials.getSettings().isRemovingEffectsOnHeal()) {
            for (final PotionEffect effect : player.getActivePotionEffects()) {
                player.removePotionEffect(effect.getType());
            }
        }
        if (!sender.isPlayer() || !user.getBase().equals(sender.getPlayer())) {
            sender.sendTl("healOther", user.getDisplayName());
        }
    }

    @CustomSuggestion
    public @interface HealTargetSuggestions {
    }

    @HealTargetSuggestions
    public static CompletableFuture<Suggestions> suggestTargets(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        if (!sender.hasPermission("essentials.heal.others")) {
            return builder.buildFuture();
        }

        final User viewer = sender instanceof Player ? essentials.getUser((Player) sender) : null;
        final boolean showHidden = viewer != null && viewer.canInteractVanished();
        for (final Player player : essentials.getServer().getOnlinePlayers()) {
            if (viewer == null || player.equals(viewer.getBase()) || viewer.getBase().canSee(player) || showHidden) {
                builder.suggest(player.getName());
            }
        }
        builder.suggest("*").suggest("**");
        return builder.buildFuture();
    }
}
