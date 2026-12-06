package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.utils.DateUtil;
import com.earth2me.essentials.utils.EnumUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("playtime")
@Aliases("eplaytime")
@Permission("essentials.playtime")
public class Commandplaytime {
    // For some reason, in 1.13 PLAY_ONE_MINUTE = ticks played = what used to be PLAY_ONE_TICK
    // https://hub.spigotmc.org/stash/projects/SPIGOT/repos/bukkit/commits/b848d8ce633871b52115247b089029749c02f579
    private static final Statistic PLAY_ONE_TICK = EnumUtil.getStatistic("PLAY_ONE_MINUTE", "PLAY_ONE_TICK");

    private final Essentials essentials;

    public Commandplaytime(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void self(final CommandSender commandSender) {
        essentials.recordCommand("playtime");
        if (!(commandSender instanceof Player player)) {
            essentials.showError(new CommandSource(essentials, commandSender), new NotEnoughArgumentsException(), "playtime");
            return;
        }
        sendPlaytime(new CommandSource(essentials, player), player.getDisplayName(), player.getStatistic(PLAY_ONE_TICK), "playtime");
    }

    @Executes
    void other(final CommandSender commandSender, @PlaytimePlayerSuggestions @StringArg(WORD) final String targetName) {
        essentials.recordCommand("playtime");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            if (!sender.isAuthorized("essentials.playtime.others")) {
                throw new net.ess3.api.TranslatableException("noPerm", "essentials.playtime.others");
            }

            final User sourceUser = sender.isPlayer() ? essentials.getUser(sender.getPlayer()) : null;
            final User target;
            String displayName;
            long playtime;
            try {
                target = essentials.matchUser(essentials.getServer(), sourceUser, targetName, sourceUser == null || sourceUser.canInteractVanished(), false);
                displayName = target.getDisplayName();
                playtime = target.getBase().getStatistic(PLAY_ONE_TICK);
            } catch (final PlayerNotFoundException exception) {
                final User offlineTarget = essentials.matchUser(essentials.getServer(), sourceUser, targetName, true, true);
                displayName = offlineTarget.getName();
                long offlinePlaytime = Bukkit.getOfflinePlayer(offlineTarget.getBase().getUniqueId()).getStatistic(PLAY_ONE_TICK);
                if (offlineTarget.getBase().isOnline() && offlineTarget.isVanished()) {
                    offlinePlaytime -= (System.currentTimeMillis() - offlineTarget.getLastVanishTime()) / 50L;
                }
                playtime = offlinePlaytime;
            }
            sendPlaytime(sender, displayName, playtime, "playtimeOther");
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "playtime");
        }
    }

    private void sendPlaytime(final CommandSource sender, final String displayName, final long playtime, final String key) {
        final long playtimeMs = System.currentTimeMillis() - (playtime * 50L);
        sender.sendTl(key, DateUtil.formatDateDiff(playtimeMs), AdventureUtil.parsed(essentials.getAdventureFacet().legacyToMini(displayName)));
    }

    @CustomSuggestion
    public @interface PlaytimePlayerSuggestions {
    }

    @PlaytimePlayerSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        for (final Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
            if (plugin instanceof Essentials essentials) {
                final CommandSource source = new CommandSource(essentials, context.getSource().getSender());
                if (source.isAuthorized("essentials.playtime.others")) {
                    for (final User user : essentials.getOnlineUsers()) {
                        if (essentials.canInteractWith(source, user)) {
                            builder.suggest(essentials.getSettings().changeTabCompleteName() ? com.earth2me.essentials.utils.FormatUtil.stripFormat(user.getDisplayName()) : user.getName());
                        }
                    }
                }
                break;
            }
        }
        return builder.buildFuture();
    }
}
