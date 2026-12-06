package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.ISettings;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.DateUtil;
import com.earth2me.essentials.utils.EnumUtil;
import com.google.common.collect.Iterables;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.events.JailStatusChangeEvent;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.Server;
import org.bukkit.Statistic;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import static com.earth2me.essentials.I18n.tlLiteral;
import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("togglejail")
@Aliases({"jail", "ejail", "tjail", "etjail", "etogglejail", "unjail", "eunjail"})
@Permission("essentials.togglejail")
public class Commandtogglejail {
    private static final Statistic PLAY_ONE_TICK = EnumUtil.getStatistic("PLAY_ONE_MINUTE", "PLAY_ONE_TICK");
    private static final List<String> COMMON_DATE_DIFFS = List.of("1m", "5m", "10m", "1h", "1d", "1w");
    private final Essentials ess;

    public Commandtogglejail(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @JailSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        try {
            runCommand(ess.getServer(), sender, arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+"));
        } catch (final Exception exception) {
            ess.showError(sender, exception, "togglejail");
        }
    }

    private void runCommand(final Server server, final CommandSource sender, final String[] args) throws Exception {
        if (args.length == 0) {
            throw new NotEnoughArgumentsException();
        }

        final User sourceUser = sender.isPlayer() ? ess.getUser(sender.getPlayer()) : null;
        final User player = ess.matchUser(server, sourceUser, args[0], true, true);

        mainCommand:
        if (!player.isJailed()) {
            if (!player.getBase().isOnline()) {
                if (sender.isPlayer() && !ess.getUser(sender.getPlayer()).isAuthorized("essentials.togglejail.offline")) {
                    sender.sendTl("mayNotJailOffline");
                    return;
                }
            }

            if (player.isAuthorized("essentials.jail.exempt")) {
                sender.sendTl("mayNotJail");
                return;
            }

            final String jailName;
            if (args.length > 1) {
                jailName = args[1];
            } else if (ess.getJails().getCount() == 1) {
                jailName = Iterables.get(ess.getJails().getList(), 0);
            } else {
                break mainCommand;
            }
            // Check if jail exists
            ess.getJails().getJail(jailName);

            final JailStatusChangeEvent event = new JailStatusChangeEvent(player, sender.isPlayer() ? ess.getUser(sender.getPlayer()) : null, true);
            ess.getServer().getPluginManager().callEvent(event);

            if (!event.isCancelled()) {
                long displayTime = 0;
                long preTimeDiff = 0;
                if (args.length > 2) {
                    final String time = getFinalArg(args, 2);
                    displayTime = DateUtil.parseDateDiff(time, true);
                    preTimeDiff = DateUtil.parseDateDiff(time, true, ess.getSettings().isJailOnlineTime());
                }
                final long timeDiff = preTimeDiff;
                final long finalDisplayTime = displayTime;
                final CompletableFuture<Boolean> future = exceptionFuture(sender);
                future.thenAccept(success -> {
                    if (success) {
                        player.setJailed(true);
                        player.sendTl("userJailed");
                        player.setJail(null);
                        player.setJail(jailName);
                        if (args.length > 2) {
                            player.setJailTimeout(timeDiff);
                            // 50 MSPT (milliseconds per tick)
                            player.setOnlineJailedTime(ess.getSettings().isJailOnlineTime() ? ((player.getOffline().getStatistic(PLAY_ONE_TICK)) + (timeDiff / 50)) : 0);
                        }

                        final String tlKey;
                        final Object[] objects;
                        if (timeDiff > 0) {
                            tlKey = "jailNotifyJailedFor";
                            objects = new Object[]{player.getName(), DateUtil.formatDateDiff(finalDisplayTime), sender.getSender().getName()};
                            sender.sendTl("playerJailedFor", player.getName(), DateUtil.formatDateDiff(finalDisplayTime));
                        } else {
                            tlKey = "jailNotifyJailed";
                            objects = new Object[]{player.getName(), sender.getSender().getName(), sender.getSender().getName()};
                            sender.sendTl("playerJailed", player.getName());
                        }

                        ess.getLogger().log(Level.INFO, ess.getAdventureFacet().miniToLegacy(tlLiteral(tlKey, objects)));
                        ess.broadcastTl(null, "essentials.jail.notify", tlKey, objects);
                    }
                });
                if (player.getBase().isOnline()) {
                    ess.getJails().sendToJail(player, jailName, future);
                } else {
                    future.complete(true);
                }
            }
            return;
        }

        if (args.length >= 2 && player.isJailed() && !args[1].equalsIgnoreCase(player.getJail())) {
            sender.sendTl("jailAlreadyIncarcerated", player.getJail());
            return;
        }

        if (args.length >= 2 && player.isJailed() && args[1].equalsIgnoreCase(player.getJail())) {
            final String unparsedTime = getFinalArg(args, 2);
            final long displayTimeDiff = DateUtil.parseDateDiff(unparsedTime, true);
            final long timeDiff = DateUtil.parseDateDiff(unparsedTime, true, ess.getSettings().isJailOnlineTime());
            player.setJailTimeout(timeDiff);
            player.setOnlineJailedTime(ess.getSettings().isJailOnlineTime() ? ((player.getOffline().getStatistic(PLAY_ONE_TICK)) + (timeDiff / 50)) : 0);
            sender.sendTl("jailSentenceExtended", DateUtil.formatDateDiff(displayTimeDiff));

            final String tlKey = "jailNotifySentenceExtended";
            final Object[] objects = new Object[]{player.getName(), DateUtil.formatDateDiff(displayTimeDiff), sender.getSender().getName()};
            ess.getLogger().log(Level.INFO, ess.getAdventureFacet().miniToLegacy(tlLiteral(tlKey, objects)));
            ess.broadcastTl(null, "essentials.jail.notify", tlKey, objects);
            return;
        }

        if (args.length == 1 || (args.length == 2 && args[1].equalsIgnoreCase(player.getJail()))) {
            if (!player.isJailed()) {
                throw new NotEnoughArgumentsException();
            }

            final JailStatusChangeEvent event = new JailStatusChangeEvent(player, sender.isPlayer() ? ess.getUser(sender.getPlayer()) : null, false);
            ess.getServer().getPluginManager().callEvent(event);

            if (!event.isCancelled()) {
                player.setJailed(false);
                player.setJailTimeout(0);
                player.sendTl("jailReleasedPlayerNotify");
                player.setJail(null);
                if (player.getBase().isOnline()) {
                    final CompletableFuture<Boolean> future = exceptionFuture(sender);
                    future.thenAccept(success -> {
                        if (success) {
                            sender.sendTl("jailReleased", player.getName());
                        }
                    });
                    if (ess.getSettings().getTeleportWhenFreePolicy() == ISettings.TeleportWhenFreePolicy.BACK) {
                        player.getAsyncTeleport().back(future);
                        future.exceptionally(e -> {
                            player.getAsyncTeleport().respawn(null, PlayerTeleportEvent.TeleportCause.PLUGIN, new CompletableFuture<>());
                            sender.sendTl("jailReleased", player.getName());
                            return false;
                        });
                    } else if (ess.getSettings().getTeleportWhenFreePolicy() == ISettings.TeleportWhenFreePolicy.SPAWN) {
                        player.getAsyncTeleport().respawn(null, PlayerTeleportEvent.TeleportCause.PLUGIN, future);
                    }
                    return;
                }
                sender.sendTl("jailReleased", player.getName());
            }
        }
    }

    private CompletableFuture<Boolean> exceptionFuture(final CommandSource sender) {
        final CompletableFuture<Boolean> future = new CompletableFuture<>();
        future.exceptionally(exception -> {
            ess.showError(sender, exception, "togglejail");
            return false;
        });
        return future;
    }

    private static String getFinalArg(final String[] args, final int start) {
        return start >= args.length ? "" : String.join(" ", java.util.Arrays.copyOfRange(args, start, args.length));
    }

    @CustomSuggestion
    public @interface JailSuggestions {
    }

    @JailSuggestions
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
        } else if (args.length == 2) {
            try {
                final SuggestionsBuilder jailBuilder = builder.createOffset(builder.getStart() + args[0].length() + 1);
                for (final String jail : essentials.getJails().getList()) {
                    jailBuilder.suggest(jail);
                }
                return jailBuilder.buildFuture();
            } catch (final Exception ignored) {
            }
        } else {
            final SuggestionsBuilder durationBuilder = builder.createOffset(builder.getStart() + argumentOffset(args));
            COMMON_DATE_DIFFS.forEach(durationBuilder::suggest);
            return durationBuilder.buildFuture();
        }
        return builder.buildFuture();
    }

    private static int argumentOffset(final String[] args) {
        int offset = 0;
        for (int i = 0; i < args.length - 1; i++) {
            offset += args[i].length() + 1;
        }
        return offset;
    }
}
