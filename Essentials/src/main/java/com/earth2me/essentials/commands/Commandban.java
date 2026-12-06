package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Console;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.OfflinePlayerStub;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.FormatUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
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

@Command("ban")
@Aliases("eban")
@Permission("essentials.ban")
public class Commandban {
    private final Essentials essentials;

    public Commandban(final Essentials essentials) {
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
        essentials.recordCommand("ban");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        final User sourceUser = commandSender instanceof Player player ? essentials.getUser(player) : null;
        try {
            if (target == null) {
                throw new NotEnoughArgumentsException();
            }

            User user;
            boolean noMatch = false;
            try {
                user = essentials.matchUser(essentials.getServer(), sourceUser, target, true, true);
            } catch (final PlayerNotFoundException exception) {
                noMatch = true;
                user = essentials.getUser(new OfflinePlayerStub(target, essentials.getServer()));
            }

            if (!user.getBase().isOnline()) {
                if (sourceUser != null && !sourceUser.isAuthorized("essentials.ban.offline")) {
                    throw new TranslatableException("banExemptOffline");
                }
            } else if (user.isAuthorized("essentials.ban.exempt") && sourceUser != null) {
                throw new TranslatableException("banExempt");
            }

            final String senderName = commandSender instanceof Player player ? player.getDisplayName() : Console.NAME;
            final String senderDisplayName = commandSender instanceof Player player ? player.getDisplayName() : Console.displayName();
            final String banReason = reason == null
                    ? tlLiteral("defaultBanReason")
                    : FormatUtil.replaceFormat(reason.replace("\\n", "\n").replace("|", "\n"));

            essentials.getServer().getBanList(BanList.Type.NAME).addBan(user.getName(), banReason, null, senderName);
            final String banDisplay = tlLiteral("banFormat", banReason, senderDisplayName);

            user.getBase().kickPlayer(essentials.getAdventureFacet().miniToLegacy(banDisplay));
            essentials.getLogger().log(Level.INFO, essentials.getAdventureFacet().miniToLegacy(tlLiteral("playerBanned", senderDisplayName, user.getName(), banDisplay)));

            if (noMatch) {
                sender.sendTl("userUnknown", user.getName());
            }

            essentials.broadcastTl(null, recipient -> !recipient.isAuthorized("essentials.ban.notify"), "playerBanned", senderDisplayName, user.getName(), banReason);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "ban");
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
