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
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("ext")
@Aliases({"eext", "extinguish", "eextinguish"})
@Permission("essentials.ext")
public class Commandext {
    private final Essentials essentials;

    public Commandext(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        essentials.recordCommand("ext");
        final User user = essentials.getUser(player);
        extinguish(player);
        user.sendTl("extinguish");
    }

    @Executes
    void runOnTargets(final CommandSender sender, @ExtTargetSuggestions @StringArg(WORD) final String target) {
        essentials.recordCommand("ext");
        if (sender instanceof Player player) {
            final User sourceUser = essentials.getUser(player);
            if (!sourceUser.isAuthorized("essentials.ext.others")) {
                extinguish(player);
                sourceUser.sendTl("extinguish");
                return;
            }
        }

        final CommandSource source = new CommandSource(essentials, sender);
        try {
            for (final User user : getOnlineTargets(source, target)) {
                extinguish(user.getBase());
                source.sendTl("extinguishOthers", user.getDisplayName());
            }
        } catch (final Exception exception) {
            essentials.showError(source, exception, "ext");
        }
    }

    private List<User> getOnlineTargets(final CommandSource sender, final String searchTerm) throws Exception {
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

        if (searchTerm.trim().length() < 2) {
            throw new PlayerNotFoundException();
        }

        final List<Player> matchedPlayers = essentials.getServer().matchPlayer(searchTerm);
        if (!matchedPlayers.isEmpty()) {
            for (final Player player : matchedPlayers) {
                final User user = essentials.getUser(player);
                if (!skipHidden || !user.isHidden(sender.getPlayer()) || !user.isHiddenFrom(sender.getPlayer())) {
                    targets.add(user);
                }
            }
        } else {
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

    private void extinguish(final Player player) {
        player.setFireTicks(0);
    }

    @CustomSuggestion
    public @interface ExtTargetSuggestions {
    }

    @ExtTargetSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestTargets(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                builder.suggest(player.getName());
            }
        }
        builder.suggest("*");
        builder.suggest("**");
        return builder.buildFuture();
    }
}
