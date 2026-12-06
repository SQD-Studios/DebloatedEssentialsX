package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.DateUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import net.ess3.api.TranslatableException;
import net.ess3.api.events.AfkStatusChangeEvent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("afk")
@Aliases({"eafk", "away", "eaway"})
@Permission("essentials.afk")
public class Commandafk {
    private final Essentials essentials;

    public Commandafk(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void toggleSelf(final CommandSender commandSender) {
        essentials.recordCommand("afk");
        if (commandSender instanceof Player player) {
            final User user = essentials.getUser(player);
            executeToggle(commandSender, user, user, null);
        } else {
            essentials.showError(new CommandSource(essentials, commandSender), new NotEnoughArgumentsException(), "afk");
        }
    }

    @Executes
    void toggleWithMessageOrTarget(final CommandSender commandSender, @AfkTargetSuggestions @StringArg(GREEDY) final String input) {
        essentials.recordCommand("afk");
        if (commandSender instanceof Player player) {
            final User sender = essentials.getUser(player);
            if (!sender.isAuthorized("essentials.afk.others")) {
                executeToggle(commandSender, sender, sender, input);
                return;
            }

            final String[] parts = input.trim().split("\\s+", 2);
            try {
                final User target = essentials.matchUser(essentials.getServer(), sender, parts[0], sender.canInteractVanished(), false);
                executeToggle(commandSender, sender, target, parts.length > 1 ? parts[1] : null);
            } catch (final PlayerNotFoundException exception) {
                executeToggle(commandSender, sender, sender, input);
            }
        } else {
            final CommandSource sender = new CommandSource(essentials, commandSender);
            try {
                final String[] parts = input.trim().split("\\s+", 2);
                final User target = essentials.matchUser(essentials.getServer(), null, parts[0], true, false);
                executeToggle(commandSender, null, target, parts.length > 1 ? parts[1] : null);
            } catch (final Exception exception) {
                essentials.showError(sender, exception, "afk");
            }
        }
    }

    private void executeToggle(final CommandSender commandSender, final User sender, final User user, final String message) {
        try {
            toggleAfk(sender, user, message);
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, commandSender), exception, "afk");
        }
    }

    private void toggleAfk(final User sender, final User user, final String message) throws Exception {
        if (message != null && sender != null) {
            if (sender.isMuted()) {
                final String dateDiff = sender.getMuteTimeout() > 0 ? DateUtil.formatDateDiff(sender.getMuteTimeout()) : null;
                if (dateDiff == null) {
                    if (sender.hasMuteReason()) {
                        throw new TranslatableException("voiceSilencedReason", sender.getMuteReason());
                    } else {
                        throw new TranslatableException("voiceSilenced");
                    }
                }
                if (sender.hasMuteReason()) {
                    throw new TranslatableException("voiceSilencedReasonTime", dateDiff, sender.getMuteReason());
                } else {
                    throw new TranslatableException("voiceSilencedTime", dateDiff);
                }
            }
            if (!sender.isAuthorized("essentials.afk.message")) {
                throw new TranslatableException("noPermToAFKMessage");
            }
        }
        user.setDisplayNick();

        final boolean currentStatus = user.isAfk();
        final boolean afterStatus = user.toggleAfk(AfkStatusChangeEvent.Cause.COMMAND);
        if (currentStatus == afterStatus) {
            return;
        }

        String tlKey = "";
        String selfTlKey = "";
        if (!afterStatus) {
            if (!user.isHidden()) {
                tlKey = "userIsNotAway";
                selfTlKey = "userIsNotAwaySelf";
            }
            user.updateActivity(false, AfkStatusChangeEvent.Cause.COMMAND);
        } else {
            if (!user.isHidden()) {
                if (message != null) {
                    tlKey = "userIsAwayWithMessage";
                    selfTlKey = "userIsAwaySelfWithMessage";
                } else {
                    tlKey = "userIsAway";
                    selfTlKey = "userIsAwaySelf";
                }
            }
            user.setAfkMessage(message);
        }
        if (!tlKey.isEmpty() && essentials.getSettings().broadcastAfkMessage()) {
            // exclude user from receiving general AFK announcement in favor of personal message
            essentials.broadcastTl(user, u -> u == user, tlKey, user.getDisplayName(), message);
        }
        if (!selfTlKey.isEmpty()) {
            user.sendTl(selfTlKey, user.getDisplayName(), message);
        }
        user.setDisplayNick(); // Set this again after toggling
    }

    @CustomSuggestion
    public @interface AfkTargetSuggestions {
    }

    @AfkTargetSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestTargets(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        if (sender.hasPermission("essentials.afk.others") && !builder.getRemaining().contains(" ")) {
            for (final Player player : Bukkit.getOnlinePlayers()) {
                if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                    builder.suggest(player.getName());
                }
            }
        }
        return builder.buildFuture();
    }
}

