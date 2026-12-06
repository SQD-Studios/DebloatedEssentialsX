package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Console;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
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

import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import static com.earth2me.essentials.I18n.tlLiteral;
import static net.strokkur.commands.arguments.StringArgType.GREEDY;
import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("banip")
@Aliases("ebanip")
@Permission("essentials.banip")
public class Commandbanip {
    private final Essentials essentials;

    public Commandbanip(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        ban(sender, null, null);
    }

    @Executes
    void run(final CommandSender sender, @PlayerSuggestions @StringArg(WORD) final String target) {
        ban(sender, target, null);
    }

    @Executes
    void run(final CommandSender sender, @PlayerSuggestions @StringArg(WORD) final String target, @StringArg(GREEDY) final String reason) {
        ban(sender, target, reason);
    }

    private void ban(final CommandSender commandSender, final String target, final String reason) {
        essentials.recordCommand("banip");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        final User sourceUser = commandSender instanceof Player player ? essentials.getUser(player) : null;
        try {
            if (target == null) {
                throw new NotEnoughArgumentsException();
            }

            final String senderName = commandSender instanceof Player player ? player.getDisplayName() : Console.NAME;
            final String senderDisplayName = commandSender instanceof Player player ? player.getDisplayName() : Console.displayName();

            String ipAddress;
            if (FormatUtil.validIP(target)) {
                ipAddress = target;
            } else {
                try {
                    final User player = essentials.matchUser(essentials.getServer(), sourceUser, target, true, true);
                    ipAddress = player.getLastLoginAddress();
                } catch (final PlayerNotFoundException exception) {
                    ipAddress = target;
                }
            }

            if (ipAddress.isEmpty()) {
                throw new PlayerNotFoundException();
            }

            final String banReason = reason == null
                    ? tlLiteral("defaultBanReason")
                    : FormatUtil.replaceFormat(reason.replace("\\n", "\n").replace("|", "\n"));
            final String banDisplay = essentials.getAdventureFacet().miniToLegacy(tlLiteral("banFormat", banReason, senderDisplayName));

            essentials.getServer().getBanList(BanList.Type.IP).addBan(ipAddress, banReason, null, senderName);
            essentials.getLogger().log(Level.INFO, essentials.getAdventureFacet().miniToLegacy(tlLiteral("playerBanIpAddress", senderDisplayName, ipAddress, banReason)));

            for (final Player player : essentials.getServer().getOnlinePlayers()) {
                if (player.getAddress().getAddress().getHostAddress().equalsIgnoreCase(ipAddress)) {
                    player.kickPlayer(banDisplay);
                }
            }

            essentials.broadcastTl(null, user -> !user.isAuthorized("essentials.banip.notify"), "playerBanIpAddress", senderDisplayName, ipAddress, banReason);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "banip");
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
}
