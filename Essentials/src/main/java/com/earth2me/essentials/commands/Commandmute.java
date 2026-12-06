package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.OfflinePlayerStub;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.DateUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import net.ess3.api.events.MuteStatusChangeEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import java.util.Arrays;
import java.util.GregorianCalendar;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import static com.earth2me.essentials.I18n.tlLiteral;
import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("mute")
@Aliases({"emute", "silence", "esilence"})
@Permission("essentials.mute")
public class Commandmute {
    private final Essentials ess;

    public Commandmute(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(ess, sender, "", false, "mute");
    }

    @Executes
    void run(final CommandSender sender, @MuteSuggestions @StringArg(GREEDY) final String arguments) {
        execute(ess, sender, arguments, false, "mute");
    }

    static void execute(final Essentials essentials, final CommandSender commandSender, final String arguments, final boolean isUnmute, final String commandLabel) {
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            boolean nomatch = false;
            if (args.length < 1) {
                throw new NotEnoughArgumentsException();
            }
            User user;
            try {
                final User sourceUser = sender.isPlayer() ? essentials.getUser(sender.getPlayer()) : null;
                user = essentials.matchUser(essentials.getServer(), sourceUser, args[0], true, true);
            } catch (final PlayerNotFoundException exception) {
                nomatch = true;
                user = essentials.getUser(new OfflinePlayerStub(args[0], essentials.getServer()));
            }

            if (isUnmute && !user.getMuted()) {
                sender.sendTl("playerNotMuted", user.getDisplayName());
                return;
            }

        if (!user.getBase().isOnline() && sender.isPlayer()) {
            if (!sender.isAuthorized("essentials.mute.offline")) {
                throw new TranslatableException("muteExemptOffline");
            }
        } else if (!isUnmute && user.isAuthorized("essentials.mute.exempt")) {
            throw new TranslatableException("muteExempt");
        }

        long muteTimestamp = 0;
        final String time;
        String muteReason = null;

        if (!isUnmute && args.length > 1) {
            time = args[1];
            try {
                muteTimestamp = DateUtil.parseDateDiff(time, true);
                muteReason = getFinalArg(args, 2);
            } catch (final Exception e) {
                muteReason = getFinalArg(args, 1);
            }
            final long maxMuteLength = essentials.getSettings().getMaxMute() * 1000;
            if (maxMuteLength > 0 && ((muteTimestamp - GregorianCalendar.getInstance().getTimeInMillis()) > maxMuteLength) && sender.isPlayer() && !essentials.getUser(sender.getPlayer()).isAuthorized("essentials.mute.unlimited")) {
                sender.sendTl("oversizedMute");
                return;
            }
        }

        final boolean willMute = !isUnmute && ((args.length > 1) || !user.getMuted());
        final User controller = sender.isPlayer() ? essentials.getUser(sender.getPlayer()) : null;
        final MuteStatusChangeEvent event = new MuteStatusChangeEvent(user, controller, willMute, muteTimestamp, muteReason);
        essentials.getServer().getPluginManager().callEvent(event);

        if (!event.isCancelled()) {
            if (muteReason != null) {
                user.setMuteReason(muteReason.isEmpty() ? null : muteReason);
                user.setMuted(true);
            } else {
                user.setMuted(!user.getMuted());
                if (!user.getMuted()) {
                    user.setMuteReason(null);
                }
            }
            user.setMuteTimeout(muteTimestamp);
            final boolean muted = user.getMuted();
            final String muteTime = DateUtil.formatDateDiff(muteTimestamp);

            if (nomatch) {
                sender.sendTl("userUnknown", user.getName());
            }

            if (muted) {
                if (muteTimestamp > 0) {
                    if (!user.hasMuteReason()) {
                        sender.sendTl("mutedPlayerFor", user.getDisplayName(), muteTime);
                        user.sendTl("playerMutedFor", muteTime);
                    } else {
                        sender.sendTl("mutedPlayerForReason", user.getDisplayName(), muteTime, user.getMuteReason());
                        user.sendTl("playerMutedForReason", muteTime, user.getMuteReason());
                    }
                } else {
                    if (!user.hasMuteReason()) {
                        sender.sendTl("mutedPlayer", user.getDisplayName());
                        user.sendTl("playerMuted");
                    } else {
                        sender.sendTl("mutedPlayerReason", user.getDisplayName(), user.getMuteReason());
                        user.sendTl("playerMutedReason", user.getMuteReason());
                    }
                }

                final String tlKey;
                final Object[] objects;
                if (user.hasMuteReason()) {
                    if (muteTimestamp > 0) {
                        tlKey = "muteNotifyForReason";
                        objects = new Object[]{sender.getSender().getName(), user.getName(), muteTime, user.getMuteReason()};
                    } else {
                        tlKey = "muteNotify";
                        objects = new Object[]{sender.getSender().getName(), user.getName(), user.getMuteReason()};
                    }
                } else {
                    tlKey = muteTimestamp > 0 ? "muteNotifyFor" : "muteNotify";
                    objects = new Object[]{sender.getSender().getName(), user.getName(), muteTime};
                }

                essentials.getLogger().log(Level.INFO, essentials.getAdventureFacet().miniToLegacy(tlLiteral(tlKey, objects)));
                essentials.broadcastTl(null, "essentials.mute.notify", tlKey, objects);
            } else {
                sender.sendTl("unmutedPlayer", user.getDisplayName());
                user.sendTl("playerUnmuted");
                essentials.getLogger().log(Level.INFO, essentials.getAdventureFacet().miniToLegacy(tlLiteral("unmuteNotify", sender.getSender().getName(), user.getName())));
                essentials.broadcastTl(null, "essentials.mute.notify", "unmuteNotify", new Object[]{sender.getSender().getName(), user.getName()});
            }
        }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, commandLabel);
        }
    }

    private static String getFinalArg(final String[] args, final int start) {
        return start >= args.length ? "" : String.join(" ", Arrays.copyOfRange(args, start, args.length));
    }

    @CustomSuggestion
    public @interface MuteSuggestions {
    }

    @MuteSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        if (args.length == 1) {
            for (final User user : essentials.getOnlineUsers()) {
                if (essentials.canInteractWith(sender, user)) {
                    builder.suggest(user.getName());
                }
            }
        } else {
            final SuggestionsBuilder dateBuilder = builder.createOffset(builder.getStart() + args[0].length() + 1);
            for (final String date : new String[] {"1m", "5m", "10m", "1h", "1d"}) {
                dateBuilder.suggest(date);
            }
            return dateBuilder.buildFuture();
        }
        return builder.buildFuture();
    }
}
