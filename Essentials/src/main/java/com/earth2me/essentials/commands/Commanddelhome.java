package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import net.ess3.api.TranslatableException;
import net.essentialsx.api.v2.events.HomeModifyEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("delhome")
@Aliases({"edelhome", "remhome", "eremhome", "rmhome", "ermhome"})
@Permission("essentials.delhome")
public class Commanddelhome {
    private final Essentials essentials;

    public Commanddelhome(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void delete(final CommandSender commandSender, @HomeSuggestions @StringArg(WORD) final String argument) {
        essentials.recordCommand("delhome");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            final User sourceUser = commandSender instanceof Player player ? essentials.getUser(player) : null;
            final String[] nameParts = argument.split(":", 2);
            final User target;
            final String home;
            if (nameParts.length > 1 && (sourceUser == null || sourceUser.isAuthorized("essentials.delhome.others"))) {
                target = essentials.matchUser(essentials.getServer(), null, nameParts[0], true, true);
                home = nameParts[1].toLowerCase(Locale.ENGLISH);
            } else if (sourceUser == null) {
                throw new NotEnoughArgumentsException();
            } else {
                target = sourceUser;
                home = nameParts[0].toLowerCase(Locale.ENGLISH);
            }

            if (home.equals("bed")) {
                throw new TranslatableException("invalidHomeName");
            }
            if (home.equals("*")) {
                for (final String existingHome : new ArrayList<>(target.getHomes())) {
                    deleteHome(sender, target, existingHome);
                }
            } else {
                deleteHome(sender, target, home);
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "delhome");
        }
    }

    private void deleteHome(final CommandSource sender, final User user, final String home) {
        final HomeModifyEvent event = new HomeModifyEvent(sender.getUser(), user, home, user.getHome(home), false);
        essentials.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            if (essentials.getSettings().isDebug()) {
                essentials.getLogger().info("HomeModifyEvent canceled for /delhome execution by " + sender.getDisplayName());
            }
            return;
        }

        try {
            user.delHome(home);
            sender.sendTl("deleteHome", home);
        } catch (Exception e) {
            sender.sendTl("invalidHome", home);
        }
    }

    @CustomSuggestion
    public @interface HomeSuggestions {
    }

    @HomeSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestHomes(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        final User user = sender instanceof Player player ? essentials.getUser(player) : null;
        final List<String> homes = user == null ? new ArrayList<>() : new ArrayList<>(user.getHomes());

        if (sender.hasPermission("essentials.delhome.others")) {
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
                    homes.add(name + ":*");
                } catch (final Exception ignored) {
                    // The player name may still be incomplete.
                }
            }
        }

        homes.forEach(builder::suggest);
        return builder.buildFuture();
    }
}
