package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.ess3.api.TranslatableException;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("kitreset")
@Aliases({"ekitreset", "kitr", "ekitr", "resetkit", "eresetkit"})
@Permission("essentials.kitreset")
public class Commandkitreset {
    private final Essentials essentials;

    public Commandkitreset(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void resetSelf(final CommandSender commandSender, @KitSuggestions @StringArg(WORD) final String kitName) {
        essentials.recordCommand("kitreset");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            validateKit(kitName);
            if (!(commandSender instanceof Player player)) {
                throw new NotEnoughArgumentsException();
            }
            final User user = essentials.getUser(player);
            resetKit(user, kitName);
            user.sendTl("kitReset", kitName);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "kitreset");
        }
    }

    @Executes
    void resetTarget(final CommandSender commandSender, @KitSuggestions @StringArg(WORD) final String kitName,
                     @KitResetTargetSuggestions @StringArg(WORD) final String targetName) {
        essentials.recordCommand("kitreset");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            validateKit(kitName);
            if (commandSender instanceof Player player) {
                final User sourceUser = essentials.getUser(player);
                if (!sourceUser.isAuthorized("essentials.kitreset.others")) {
                    resetKit(sourceUser, kitName);
                    sourceUser.sendTl("kitReset", kitName);
                    return;
                }
                final User target = essentials.matchUser(essentials.getServer(), sourceUser, targetName, sourceUser.canInteractVanished(), false);
                resetKit(target, kitName);
                sourceUser.sendTl("kitResetOther", kitName, target.getDisplayName());
            } else {
                final User target = essentials.matchUser(essentials.getServer(), null, targetName, true, false);
                resetKit(target, kitName);
                sender.sendTl("kitResetOther", kitName, target.getDisplayName());
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "kitreset");
        }
    }

    private void validateKit(final String kitName) throws TranslatableException {
        if (essentials.getKits().getKit(kitName) == null) {
            throw new TranslatableException("kitNotFound");
        }
    }

    private void resetKit(final User target, final String kitName) {
        target.setKitTimestamp(kitName, 0);
    }

    @CustomSuggestion
    public @interface KitSuggestions {
    }

    @KitSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestKits(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        for (final Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
            if (plugin instanceof Essentials essentials) {
                essentials.getKits().getKitKeys().forEach(builder::suggest);
                break;
            }
        }
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface KitResetTargetSuggestions {
    }

    @KitResetTargetSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestTargets(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        for (final Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
            if (plugin instanceof Essentials essentials) {
                final CommandSource source = new CommandSource(essentials, context.getSource().getSender());
                if (source.isAuthorized("essentials.kitreset.others")) {
                    for (final User user : essentials.getOnlineUsers()) {
                        if (essentials.canInteractWith(source, user)) {
                            builder.suggest(user.getName());
                        }
                    }
                }
                break;
            }
        }
        return builder.buildFuture();
    }
}
