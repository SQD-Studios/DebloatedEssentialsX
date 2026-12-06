package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.NumberUtil;
import net.ess3.api.TranslatableException;
import net.essentialsx.api.v2.events.HomeModifyEvent;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("renamehome")
@Permission("essentials.renamehome")
public class Commandrenamehome {
    private final Essentials essentials;

    public Commandrenamehome(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void rename(final @Executor Player player, @HomeSuggestions @StringArg(GREEDY) final String arguments) {
        essentials.recordCommand("renamehome");
        final User user = essentials.getUser(player);
        final CommandSource sender = new CommandSource(essentials, player);
        try {
            final String[] args = arguments.isBlank() ? new String[0] : arguments.trim().split("\\s+");
            final User usersHome;
            final String oldName;
            final String newName;

            if (args.length == 2) {
                final String[] nameParts = args[0].split(":", 2);
                newName = args[1].toLowerCase(Locale.ENGLISH);
                if (nameParts.length == 2) {
                    oldName = nameParts[1].toLowerCase(Locale.ENGLISH);
                    usersHome = user.isAuthorized("essentials.renamehome.others")
                            ? essentials.matchUser(essentials.getServer(), null, nameParts[0], true, true)
                            : user;
                } else {
                    oldName = nameParts[0].toLowerCase(Locale.ENGLISH);
                    usersHome = user;
                }
            } else if (args.length == 3) {
                if (!user.isAuthorized("essentials.renamehome.others")) {
                    throw new NotEnoughArgumentsException();
                }
                usersHome = essentials.matchUser(essentials.getServer(), null, args[0], true, true);
                oldName = args[1].toLowerCase(Locale.ENGLISH);
                newName = args[2].toLowerCase(Locale.ENGLISH);
            } else {
                throw new NotEnoughArgumentsException();
            }

            if ("bed".equals(newName) || NumberUtil.isInt(newName) || "bed".equals(oldName) || NumberUtil.isInt(oldName)) {
                throw new TranslatableException("invalidHomeName");
            }

            final HomeModifyEvent event = new HomeModifyEvent(user, usersHome, oldName, newName, usersHome.getHome(oldName));
            essentials.getServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                if (essentials.getSettings().isDebug()) {
                    essentials.getLogger().info("HomeModifyEvent canceled for /renamehome execution by " + user.getDisplayName());
                }
                return;
            }

            usersHome.renameHome(oldName, newName);
            user.sendTl("homeRenamed", oldName, newName);
            usersHome.setLastHomeConfirmation(null);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "renamehome");
        }
    }

    @CustomSuggestion
    public @interface HomeSuggestions {
    }

    @HomeSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestHomes(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        if (builder.getRemaining().contains(" ")) {
            return builder.buildFuture();
        }

        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        final User user = sender instanceof Player player ? essentials.getUser(player) : null;
        final List<String> homes = user == null ? new ArrayList<>() : new ArrayList<>(user.getHomes());

        if (sender.hasPermission("essentials.renamehome.others")) {
            final String term = builder.getRemaining();
            final int separator = term.indexOf(':');
            if (separator < 0) {
                final CommandSource source = new CommandSource(essentials, sender);
                for (final User target : essentials.getOnlineUsers()) {
                    if (essentials.canInteractWith(source, target)) {
                        homes.add(target.getName() + ":");
                    }
                }
            } else {
                final String name = term.substring(0, separator);
                try {
                    final User target = essentials.matchUser(essentials.getServer(), null, name, true, true);
                    target.getHomes().stream().map(home -> name + ":" + home).forEach(homes::add);
                } catch (final Exception ignored) {
                    // The player name may still be incomplete.
                }
            }
        }

        homes.forEach(builder::suggest);
        return builder.buildFuture();
    }
}
