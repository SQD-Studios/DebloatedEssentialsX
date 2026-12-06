package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.FormatUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import net.ess3.api.events.NickChangeEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("nick")
@Aliases({"enick", "nickname", "enickname"})
@Permission("essentials.nick")
public class Commandnick {
    private final Essentials ess;

    public Commandnick(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @NickSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            if (sender.isPlayer()) {
                final User user = ess.getUser(sender.getPlayer());
                if (args.length < 1) {
                    throw new NotEnoughArgumentsException();
                }

                if (args.length > 1 && user.isAuthorized("essentials.nick.others")) {
                    for (final User target : CommandTargetUtil.onlineUsers(ess, sender, args[0])) {
                        updatePlayer(ess.getServer(), sender, target, formatNickname(user, args[1]).split(" "));
                    }
                    user.sendTl("nickChanged");
                } else {
                    updatePlayer(ess.getServer(), sender, user, formatNickname(user, args[0]).split(" "));
                }
            } else {
                if (args.length < 2) {
                    throw new NotEnoughArgumentsException();
                }
                for (final User target : CommandTargetUtil.onlineUsers(ess, sender, args[0])) {
                    updatePlayer(ess.getServer(), sender, target, formatNickname(null, args[1]).split(" "));
                }
                sender.sendTl("nickChanged");
            }
        } catch (final Exception exception) {
            ess.showError(sender, exception, "nick");
        }
    }

    private void updatePlayer(final Server server, final CommandSource sender, final User target, final String[] args) throws NotEnoughArgumentsException {
        final String nick = args[0];
        if ("off".equalsIgnoreCase(nick)) {
            setNickname(server, sender, target, null);
            target.sendTl("nickNoMore");
        } else if (target.getName().equalsIgnoreCase(nick)) {
            setNickname(server, sender, target, nick);
            final String strippedDisplay = FormatUtil.stripFormat(target.getDisplayName());
            if (strippedDisplay != null && !strippedDisplay.equalsIgnoreCase(target.getName())) {
                target.sendTl("nickNoMore");
            }
            target.sendTl("nickSet", ess.getSettings().changeDisplayName() ? target.getDisplayName() : nick);
        } else if (nickInUse(target, nick)) {
            throw new NotEnoughArgumentsException(sender.tl("nickInUse"));
        } else {
            setNickname(server, sender, target, nick);
            target.sendTl("nickSet", ess.getSettings().changeDisplayName() ? target.getDisplayName() : nick);
        }
    }

    private String formatNickname(final User user, final String nick) throws Exception {
        final String newNick = user == null ? FormatUtil.replaceFormat(nick) : FormatUtil.formatString(user, "essentials.nick", nick);
        if (!newNick.matches(ess.getSettings().getNickRegex()) && user != null && !user.isAuthorized("essentials.nick.allowunsafe")) {
            throw new TranslatableException("nickNamesAlpha");
        } else if (getNickLength(newNick) > ess.getSettings().getMaxNickLength()) {
            throw new TranslatableException("nickTooLong");
        } else if (FormatUtil.stripFormat(newNick).length() < 1) {
            throw new TranslatableException("nickNamesAlpha");
        } else if (user != null && user.isAuthorized("essentials.nick.changecolors") && !user.isAuthorized("essentials.nick.changecolors.bypass") && !FormatUtil.stripFormat(newNick).equals(user.getName()) && !nick.equalsIgnoreCase("off")) {
            throw new TranslatableException("nickNamesOnlyColorChanges");
        } else if (user != null && !user.isAuthorized("essentials.nick.blacklist.bypass") && isNickBanned(newNick)) {
            throw new TranslatableException("nickNameBlacklist", nick);
        }
        return newNick;
    }

    private boolean isNickBanned(final String newNick) {
        for (final Predicate<String> predicate : ess.getSettings().getNickBlacklist()) {
            if (predicate.test(newNick)) {
                return true;
            }
        }
        return false;
    }

    private int getNickLength(final String nick) {
        if (ess.getSettings().ignoreColorsInMaxLength()) {
            return FormatUtil.stripFormat(nick).length();
        }
        return FormatUtil.unformatString(nick).length();
    }

    private boolean nickInUse(final User target, final String nick) {
        final String lowerNick = FormatUtil.stripFormat(nick.toLowerCase(Locale.ENGLISH));
        for (final User onlinePlayer : ess.getOnlineUsers()) {
            if (target.getBase().getName().equals(onlinePlayer.getName())) {
                continue;
            }

            final String matchNick = FormatUtil.stripFormat(onlinePlayer.getNickname());
            if ((matchNick != null && !matchNick.isEmpty() && lowerNick.equals(matchNick.toLowerCase(Locale.ENGLISH))) || lowerNick.equals(onlinePlayer.getName().toLowerCase(Locale.ENGLISH))) {
                return true;
            }
        }
        final User fetchedUser = ess.getUser(lowerNick);
        return fetchedUser != null && fetchedUser != target;
    }

    private void setNickname(final Server server, final CommandSource sender, final User target, final String nickname) {
        final NickChangeEvent nickEvent = new NickChangeEvent(sender.getUser(), target, nickname);
        server.getPluginManager().callEvent(nickEvent);
        if (!nickEvent.isCancelled()) {
            target.setNickname(nickname);
            target.setDisplayNick();
        }
    }

    @CustomSuggestion
    public @interface NickSuggestions {
    }

    @NickSuggestions
    public static CompletableFuture<Suggestions> suggestNickArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String current = context.getInput().substring(builder.getStart());
        if (!current.contains(" ") && (!sender.isPlayer() || sender.isAuthorized("essentials.nick.others"))) {
            for (final User user : essentials.getOnlineUsers()) {
                if (essentials.canInteractWith(sender, user)) {
                    builder.suggest(essentials.getSettings().changeTabCompleteName()
                        ? FormatUtil.stripFormat(user.getDisplayName()) : user.getName());
                }
            }
        }
        return builder.buildFuture();
    }
}
