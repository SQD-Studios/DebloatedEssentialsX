package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.FormatUtil;
import net.ess3.provider.DamageEventProvider;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("kill")
@Aliases("ekill")
@Permission("essentials.kill")
public class Commandkill {
    private final Essentials essentials;

    public Commandkill(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void kill(final CommandSender commandSender, @KillPlayerSuggestions @StringArg(WORD) final String target) {
        essentials.recordCommand("kill");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            for (final User user : getTargets(sender, target)) {
                killPlayer(sender, user);
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "kill");
        }
    }

    private List<User> getTargets(final CommandSource sender, final String target) throws PlayerNotFoundException {
        if (sender.isPlayer() && (target.equals("@s") || target.equals("@p"))) {
            return List.of(essentials.getUser(sender.getPlayer()));
        }

        final boolean skipHidden = sender.isPlayer() && !essentials.getUser(sender.getPlayer()).canInteractVanished();
        final List<User> onlineUsers = new ArrayList<>();
        essentials.getOnlineUsers().forEach(onlineUsers::add);
        if (target.equals("*") || target.equals("**")) {
            return onlineUsers.stream()
                    .filter(user -> !skipHidden || !isHiddenFromSender(sender, user))
                    .toList();
        }
        if (target.trim().length() < 2) {
            throw new PlayerNotFoundException();
        }

        final List<Player> matches = essentials.getServer().matchPlayer(target);
        final List<User> users;
        if (matches.isEmpty()) {
            final String matchText = target.toLowerCase(Locale.ENGLISH);
            users = onlineUsers.stream()
                    .filter(user -> !skipHidden || !isHiddenFromSender(sender, user))
                    .filter(user -> FormatUtil.stripFormat(user.getBase().getDisplayName()).toLowerCase(Locale.ENGLISH).contains(matchText))
                    .toList();
        } else {
            users = matches.stream()
                    .map(essentials::getUser)
                    .filter(user -> !skipHidden || !isHiddenFromSender(sender, user))
                    .toList();
        }
        if (users.isEmpty()) {
            throw new PlayerNotFoundException();
        }
        return users;
    }

    private boolean isHiddenFromSender(final CommandSource sender, final User user) {
        return user.isHidden(sender.getPlayer()) && user.isHiddenFrom(sender.getPlayer());
    }

    @SuppressWarnings("removal")
    private void killPlayer(final CommandSource sender, final User user) throws PlayerExemptException {
        final Player matchPlayer = user.getBase();
        if (sender.isPlayer() && user.isAuthorized("essentials.kill.exempt") && !essentials.getUser(sender.getPlayer()).isAuthorized("essentials.kill.force")) {
            throw new PlayerExemptException("killExempt", matchPlayer.getDisplayName());
        }
        final DamageEventProvider provider = essentials.provider(DamageEventProvider.class);

        final EntityDamageEvent ede = provider.callDamageEvent(matchPlayer, sender.isPlayer() && sender.getPlayer().getName().equals(matchPlayer.getName()) ? EntityDamageEvent.DamageCause.SUICIDE : EntityDamageEvent.DamageCause.CUSTOM, Float.MAX_VALUE);
        if (ede.isCancelled() && sender.isPlayer() && !essentials.getUser(sender.getPlayer()).isAuthorized("essentials.kill.force")) {
            return;
        }
        ede.getEntity().setLastDamageCause(ede);
        matchPlayer.setHealth(0);
        sender.sendTl("kill", matchPlayer.getDisplayName());
    }

    @CustomSuggestion
    public @interface KillPlayerSuggestions {
    }

    @KillPlayerSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        builder.suggest("*");
        builder.suggest("**");
        if (context.getSource().getSender() instanceof Player sender) {
            builder.suggest("@s");
            builder.suggest("@p");
            for (final Player player : Bukkit.getOnlinePlayers()) {
                if (sender.canSee(player)) {
                    builder.suggest(player.getName());
                }
            }
        } else {
            for (final Player player : Bukkit.getOnlinePlayers()) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }
}
