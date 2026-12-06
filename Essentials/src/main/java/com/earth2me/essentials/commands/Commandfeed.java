package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.FormatUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.FoodLevelChangeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("feed")
@Aliases({"eat", "eeat", "efeed"})
@Permission("essentials.feed")
public class Commandfeed {
    private static final String OTHERS_PERMISSION = "essentials.feed.others";
    private final Essentials essentials;

    public Commandfeed(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void feedSelf(final CommandSender commandSender) {
        essentials.recordCommand("feed");
        if (commandSender instanceof Player player) {
            feedSelf(essentials.getUser(player));
        } else {
            essentials.showError(new CommandSource(essentials, commandSender), new NotEnoughArgumentsException(), "feed");
        }
    }

    @Executes
    void feedTargets(final CommandSender commandSender, @FeedTargetSuggestions @StringArg(WORD) final String searchTerm) {
        essentials.recordCommand("feed");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        if (commandSender instanceof Player player && !essentials.getUser(player).isAuthorized(OTHERS_PERMISSION)) {
            feedSelf(essentials.getUser(player));
            return;
        }

        try {
            for (final User user : getOnlineTargets(sender, searchTerm)) {
                try {
                    feedPlayer(user.getBase());
                    sender.sendTl("feedOther", user.getDisplayName());
                } catch (final QuietAbortException ignored) {
                }
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "feed");
        }
    }

    private void feedSelf(final User user) {
        try {
            if (!user.isAuthorized("essentials.feed.cooldown.bypass")) {
                user.healCooldown();
            }
            feedPlayer(user.getBase());
            user.sendTl("feed");
        } catch (final QuietAbortException ignored) {
        } catch (final Exception exception) {
            essentials.showError(user.getSource(), exception, "feed");
        }
    }

    private List<User> getOnlineTargets(final CommandSource sender, final String searchTerm) throws PlayerNotFoundException {
        if (searchTerm.trim().length() < 2) {
            throw new PlayerNotFoundException();
        }
        if (sender.isPlayer() && (searchTerm.equals("@s") || searchTerm.equals("@p"))) {
            return List.of(essentials.getUser(sender.getPlayer()));
        }

        final boolean skipHidden = sender.isPlayer() && !essentials.getUser(sender.getPlayer()).canInteractVanished();
        final List<User> targets = new ArrayList<>();
        if (searchTerm.equals("*") || searchTerm.equals("**")) {
            for (final User user : essentials.getOnlineUsers()) {
                if (!skipHidden || !user.isHidden(sender.getPlayer()) || !user.isHiddenFrom(sender.getPlayer())) {
                    targets.add(user);
                }
            }
            return targets;
        }

        final List<Player> matches = essentials.getServer().matchPlayer(searchTerm);
        for (final Player player : matches) {
            final User user = essentials.getUser(player);
            if (!skipHidden || !user.isHidden(sender.getPlayer()) || !user.isHiddenFrom(sender.getPlayer())) {
                targets.add(user);
            }
        }
        if (targets.isEmpty()) {
            final String matchText = searchTerm.toLowerCase(Locale.ENGLISH);
            for (final User user : essentials.getOnlineUsers()) {
                if (skipHidden && user.isHidden(sender.getPlayer()) && user.isHiddenFrom(sender.getPlayer())) {
                    continue;
                }
                if (FormatUtil.stripFormat(user.getDisplayName()).toLowerCase(Locale.ENGLISH).contains(matchText)) {
                    targets.add(user);
                }
            }
        }
        if (targets.isEmpty()) {
            throw new PlayerNotFoundException();
        }
        return targets;
    }

    private void feedPlayer(final Player player) throws QuietAbortException {
        final int amount = 30;

        final FoodLevelChangeEvent flce = new FoodLevelChangeEvent(player, amount, null);
        essentials.getServer().getPluginManager().callEvent(flce);
        if (flce.isCancelled()) {
            throw new QuietAbortException();
        }

        player.setFoodLevel(Math.min(flce.getFoodLevel(), 20));
        player.setSaturation(10);
        player.setExhaustion(0F);
    }

    @CustomSuggestion
    public @interface FeedTargetSuggestions {
    }

    @FeedTargetSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestTargets(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        if (sender.hasPermission(OTHERS_PERMISSION)) {
            for (final Player player : Bukkit.getOnlinePlayers()) {
                if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                    builder.suggest(player.getName());
                }
            }
            builder.suggest("*");
            builder.suggest("**");
        }
        return builder.buildFuture();
    }
}
