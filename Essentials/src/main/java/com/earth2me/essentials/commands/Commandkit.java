package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Kit;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.utils.StringUtil;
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
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("kit")
@Aliases({"ekit", "kits", "ekits"})
@Permission("essentials.kit")
public class Commandkit {
    private final Essentials ess;

    public Commandkit(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @KitSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            if (sender.isPlayer()) {
                final User user = ess.getUser(sender.getPlayer());
                if (args.length < 1) {
                    final String kitList = ess.getKits().listKits(ess, user);
                    user.sendTl(!kitList.isEmpty() ? "kits" : "noKits", AdventureUtil.parsed(kitList));
                    return;
                }
                if (args.length > 1 && user.isAuthorized("essentials.kit.others")) {
                    final User target = CommandTargetUtil.onlineUsers(ess, sender, args[1]).getFirst();
                    giveKits(target, user, StringUtil.sanitizeString(args[0].toLowerCase(Locale.ENGLISH)).trim());
                } else {
                    giveKits(user, user, StringUtil.sanitizeString(args[0].toLowerCase(Locale.ENGLISH)).trim());
                }
            } else if (args.length < 2) {
                final String kitList = ess.getKits().listKits(ess, null);
                sender.sendTl(!kitList.isEmpty() ? "kits" : "noKits", AdventureUtil.parsed(kitList));
            } else {
                final User target = CommandTargetUtil.onlineUsers(ess, sender, args[1]).getFirst();
                for (final String kitName : args[0].toLowerCase(Locale.ENGLISH).split(",")) {
                    new Kit(kitName, ess).expandItems(target);
                    sender.sendTl("kitGiveTo", kitName, target.getDisplayName());
                    target.sendTl("kitReceive", kitName);
                }
            }
        } catch (final Exception exception) {
            ess.showError(sender, exception, "kit");
        }
    }

    private void giveKits(final User userTo, final User userFrom, final String kitNames) throws Exception {
        if (kitNames.isEmpty()) {
            throw new TranslatableException("kitNotFound");
        }

        final List<Kit> kits = new ArrayList<>();

        for (final String kitName : kitNames.split(",")) {
            if (kitName.isEmpty()) {
                throw new TranslatableException("kitNotFound");
            }

            final Kit kit = new Kit(kitName, ess);
            kit.checkPerms(userFrom);
            kit.checkDelay(userFrom);
            kit.checkAffordable(userFrom);
            kits.add(kit);
        }

        for (final Kit kit : kits) {
            try {

                kit.checkDelay(userFrom);
                kit.checkAffordable(userFrom);
                if (!kit.expandItems(userTo))
                    continue;
                kit.setTime(userFrom);
                kit.chargeUser(userTo);

                if (!userFrom.equals(userTo)) {
                    userFrom.sendTl("kitGiveTo", kit.getName(), userTo.getDisplayName());
                }

                userTo.sendTl("kitReceive", kit.getName());

            } catch (final NoChargeException ex) {
                if (ess.getSettings().isDebug()) {
                    ess.getLogger().log(Level.INFO, "Soft kit error, abort spawning " + kit.getName(), ex);
                }
            } catch (final Exception ex) {
                ess.showError(userFrom.getSource(), ex, "\\ kit: " + kit.getName());
            }
        }
    }

    @CustomSuggestion
    public @interface KitSuggestions {
    }

    @KitSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        if (args.length == 1) {
            for (final String kitName : essentials.getKits().getKitKeys()) {
                if (sender.isPlayer() && !sender.isAuthorized("essentials.kits." + kitName)) {
                    continue;
                }
                builder.suggest(kitName);
            }
            return builder.buildFuture();
        }
        if (args.length == 2 && (!sender.isPlayer() || sender.isAuthorized("essentials.kit.others"))) {
            final SuggestionsBuilder targetBuilder = builder.createOffset(builder.getStart() + args[0].length() + 1);
            for (final User user : essentials.getOnlineUsers()) {
                if (essentials.canInteractWith(sender, user)) {
                    targetBuilder.suggest(user.getName());
                }
            }
            return targetBuilder.buildFuture();
        }
        return builder.buildFuture();
    }
}
