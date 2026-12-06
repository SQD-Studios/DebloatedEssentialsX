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

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("ice")
@Aliases({"eice", "efreeze"})
@Permission("essentials.ice")
public class Commandice {
    private static final String OTHERS_PERMISSION = "essentials.ice.others";
    private final Essentials essentials;

    public Commandice(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void freezeSelf(final @Executor Player player) {
        essentials.recordCommand("ice");
        freezePlayer(essentials.getUser(player));
    }

    @Executes
    void freezeTarget(final CommandSender commandSender, @IcePlayerSuggestions @StringArg(WORD) final String target) {
        essentials.recordCommand("ice");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            if (!sender.isAuthorized(OTHERS_PERMISSION)) {
                if (sender.isPlayer()) {
                    freezePlayer(essentials.getUser(sender.getPlayer()));
                } else {
                    throw new PlayerNotFoundException();
                }
                return;
            }
            freezeTargets(sender, target);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "ice");
        }
    }

    private void freezeTargets(final CommandSource sender, final String target) throws PlayerNotFoundException {
        if (target.equals("@s") || target.equals("@p")) {
            if (!sender.isPlayer()) {
                throw new PlayerNotFoundException();
            }
            freezeTarget(sender, essentials.getUser(sender.getPlayer()));
            return;
        }

        if (target.equals("*") || target.equals("**")) {
            boolean foundUser = false;
            for (final User user : essentials.getOnlineUsers()) {
                if (isHiddenFromSender(sender, user)) {
                    continue;
                }
                foundUser = true;
                freezeTarget(sender, user);
            }
            if (!foundUser) {
                throw new PlayerNotFoundException();
            }
            return;
        }

        final List<Player> matches = essentials.getServer().matchPlayer(target);
        if (matches.isEmpty()) {
            throw new PlayerNotFoundException();
        }
        final User user = essentials.getUser(matches.get(0));
        if (isHiddenFromSender(sender, user)) {
            throw new PlayerNotFoundException();
        }
        freezeTarget(sender, user);
    }

    private boolean isHiddenFromSender(final CommandSource sender, final User user) {
        return sender.isPlayer() && !essentials.getUser(sender.getPlayer()).canInteractVanished()
                && user.isHidden(sender.getPlayer()) && user.isHiddenFrom(sender.getPlayer());
    }

    private void freezeTarget(final CommandSource sender, final User user) {
        freezePlayer(user);
        sender.sendTl("iceOther", user.getDisplayName());
    }

    private void freezePlayer(final User user) {
        user.getBase().setFreezeTicks(user.getBase().getMaxFreezeTicks());
        user.sendTl("ice");
    }

    @CustomSuggestion
    public @interface IcePlayerSuggestions {
    }

    @IcePlayerSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        if (sender.hasPermission(OTHERS_PERMISSION)) {
            builder.suggest("*");
            builder.suggest("**");
            if (sender instanceof Player) {
                builder.suggest("@s");
                builder.suggest("@p");
            }
            for (final Player player : Bukkit.getOnlinePlayers()) {
                if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                    builder.suggest(player.getName());
                }
            }
        }
        return builder.buildFuture();
    }
}
