package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Mob;
import com.earth2me.essentials.SpawnMob;
import com.earth2me.essentials.User;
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
import org.bukkit.Server;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("spawnmob")
@Aliases({"mob", "emob", "spawnentity", "espawnentity", "espawnmob"})
@Permission("essentials.spawnmob")
public class Commandspawnmob {
    private final Essentials ess;

    public Commandspawnmob(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @SpawnMobSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            final User user = sender.isPlayer() ? ess.getUser(sender.getPlayer()) : null;
            if (user != null && args.length == 0) {
                throw new NotEnoughArgumentsException(user.playerTl("mobsAvailable", StringUtil.joinList(Mob.getMobList())));
            }
            if (user == null && args.length < 3) {
                throw new NotEnoughArgumentsException(sender.tl("mobsAvailable", StringUtil.joinList(Mob.getMobList())));
            }

            final List<String> mobParts = SpawnMob.mobParts(args[0]);
            final List<String> mobData = SpawnMob.mobData(args[0]);
            final int mobCount = args.length >= 2 ? Integer.parseInt(args[1]) : 1;
            if (user != null && mobParts.size() > 1 && !user.isAuthorized("essentials.spawnmob.stack")) {
                throw new TranslatableException("cannotStackMob");
            }

            final Server server = ess.getServer();
            if (user != null) {
                if (args.length >= 3) {
                    final User target = ess.matchUser(server, user, args[2], user.canInteractVanished(), false);
                    SpawnMob.spawnmob(ess, server, sender, target, mobParts, mobData, mobCount);
                } else {
                    SpawnMob.spawnmob(ess, server, user, mobParts, mobData, mobCount);
                }
            } else {
                final User target = ess.matchUser(server, null, args[2], true, false);
                SpawnMob.spawnmob(ess, server, sender, target, mobParts, mobData, mobCount);
            }
        } catch (final Exception exception) {
            ess.showError(sender, exception, "spawnmob");
        }
    }

    @CustomSuggestion
    public @interface SpawnMobSuggestions {
    }

    @SpawnMobSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        if (args.length == 1) {
            for (final String mob : Mob.getMobList()) {
                builder.suggest(mob);
            }
        } else if (args.length == 2) {
            builder.createOffset(builder.getStart() + args[0].length() + 1).suggest("1").suggest("10");
        } else if (args.length == 3) {
            final SuggestionsBuilder targetBuilder = builder.createOffset(builder.getStart() + args[0].length() + args[1].length() + 2);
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
