package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Console;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.IUser;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.DateUtil;
import com.earth2me.essentials.utils.FormatUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.BanList;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import static com.earth2me.essentials.I18n.tlLiteral;
import static net.strokkur.commands.arguments.StringArgType.GREEDY;
import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("tempban")
@Aliases("etempban")
@Permission("essentials.tempban")
public class Commandtempban {
    private static final List<String> DATE_DIFFS = List.of("1m", "15m", "1h", "3h", "12h", "1d", "1w", "1mo", "1y");
    private final Essentials essentials;

    public Commandtempban(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, null, null);
    }

    @Executes
    void run(final CommandSender sender, @PlayerSuggestions @StringArg(WORD) final String target) {
        execute(sender, target, null);
    }

    @Executes
    void run(final CommandSender sender, @PlayerSuggestions @StringArg(WORD) final String target, @DateDiffSuggestions @StringArg(GREEDY) final String timeAndReason) {
        execute(sender, target, timeAndReason);
    }

    private void execute(final CommandSender commandSender, final String targetName, final String timeAndReason) {
        essentials.recordCommand("tempban");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            if (targetName == null || timeAndReason == null) {
                throw new NotEnoughArgumentsException();
            }

            final User sourceUser = commandSender instanceof Player player ? essentials.getUser(player) : null;
            final User target = essentials.matchUser(essentials.getServer(), sourceUser, targetName, true, true);
            if (!target.getBase().isOnline() && sourceUser != null && !sourceUser.isAuthorized("essentials.tempban.offline")) {
                sender.sendTl("tempbanExemptOffline");
                return;
            }
            if (sourceUser != null && target.isAuthorized("essentials.tempban.exempt")) {
                sender.sendTl("tempbanExempt");
                return;
            }

            final long banTimestamp = DateUtil.parseDateDiff(timeAndReason, true);
            String banReason = FormatUtil.replaceFormat(DateUtil.removeTimePattern(timeAndReason));

            final long maxBanLength = essentials.getSettings().getMaxTempban() * 1000;
            if (maxBanLength > 0 && (banTimestamp - GregorianCalendar.getInstance().getTimeInMillis()) > maxBanLength
                    && sourceUser != null && !sourceUser.isAuthorized("essentials.tempban.unlimited")) {
                sender.sendTl("oversizedTempban");
                return;
            }

            if (banReason.length() < 2) {
                banReason = tlLiteral("defaultBanReason");
            }

            final String senderName = commandSender instanceof Player player ? player.getDisplayName() : Console.NAME;
            final String senderDisplayName = commandSender instanceof Player player ? player.getDisplayName() : Console.displayName();
            essentials.getServer().getBanList(BanList.Type.NAME).addBan(target.getName(), banReason, new Date(banTimestamp), senderName);
            final String expiry = DateUtil.formatDateDiff(banTimestamp);

            final String banDisplay = target.playerTl("tempBanned", expiry, senderDisplayName, banReason);
            target.getBase().kickPlayer(essentials.getAdventureFacet().miniToLegacy(banDisplay));

            essentials.getLogger().log(Level.INFO, essentials.getAdventureFacet().miniToLegacy(tlLiteral("playerTempBanned", senderDisplayName, target.getName(), expiry, banReason)));
            essentials.broadcastTl((IUser) null, "essentials.ban.notify", "playerTempBanned", senderDisplayName, target.getName(), expiry, banReason);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "tempban");
        }
    }

    @CustomSuggestion
    public @interface PlayerSuggestions {
    }

    @PlayerSuggestions
    public static CompletableFuture<Suggestions> suggestPlayers(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        final User viewer = sender instanceof Player player ? essentials.getUser(player) : null;
        final boolean showHidden = viewer != null && viewer.canInteractVanished();
        for (final Player player : essentials.getServer().getOnlinePlayers()) {
            if (viewer == null || viewer.getBase().canSee(player) || showHidden) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface DateDiffSuggestions {
    }

    @DateDiffSuggestions
    public static CompletableFuture<Suggestions> suggestDateDiffs(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        for (final String dateDiff : DATE_DIFFS) {
            builder.suggest(dateDiff);
        }
        return builder.buildFuture();
    }
}
