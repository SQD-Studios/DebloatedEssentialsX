package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Console;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.FormatUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import net.ess3.api.TranslatableException;
import net.essentialsx.api.v2.events.UserKickEvent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import static com.earth2me.essentials.I18n.tlLiteral;
import static net.strokkur.commands.arguments.StringArgType.GREEDY;
import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("kick")
@Aliases("ekick")
@Permission("essentials.kick")
public class Commandkick {
    private final Essentials essentials;

    public Commandkick(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void kickWithDefaultReason(final CommandSender commandSender, @KickPlayerSuggestions @StringArg(WORD) final String targetName) {
        kick(commandSender, targetName, essentials.getAdventureFacet().miniToLegacy(tlLiteral("kickDefault")));
    }

    @Executes
    void kickWithReason(final CommandSender commandSender, @KickPlayerSuggestions @StringArg(WORD) final String targetName,
                        @StringArg(GREEDY) final String reason) {
        kick(commandSender, targetName, reason);
    }

    private void kick(final CommandSender commandSender, final String targetName, String kickReason) {
        essentials.recordCommand("kick");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            final User user = commandSender instanceof Player player ? essentials.getUser(player) : null;
            final User target = essentials.matchUser(essentials.getServer(), user, targetName, true, false);

            if (user != null) {
                if (target.isHidden(user.getBase()) && !user.canInteractVanished() && target.isHiddenFrom(user.getBase())) {
                    throw new PlayerNotFoundException();
                }

                if (target.isAuthorized("essentials.kick.exempt")) {
                    throw new TranslatableException("kickExempt");
                }
            }

            kickReason = FormatUtil.replaceFormat(kickReason.replace("\\n", "\n").replace("|", "\n"));
            final UserKickEvent event = new UserKickEvent(user, target, kickReason);
            essentials.getServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                return;
            }

            kickReason = event.getReason();
            target.getBase().kickPlayer(kickReason);
            final String senderDisplayName = user == null ? Console.displayName() : user.getBase().getDisplayName();
            final String translationKey = "playerKicked";
            final Object[] arguments = {senderDisplayName, target.getName(), kickReason};
            essentials.getLogger().log(Level.INFO, essentials.getAdventureFacet().miniToLegacy(tlLiteral(translationKey, arguments)));
            essentials.broadcastTl(null, "essentials.kick.notify", translationKey, arguments);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "kick");
        }
    }

    @CustomSuggestion
    public @interface KickPlayerSuggestions {
    }

    @KickPlayerSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (!(sender instanceof Player sourcePlayer) || sourcePlayer.canSee(player)) {
                builder.suggest(player.getName());
            }
        }
        return builder.buildFuture();
    }
}
