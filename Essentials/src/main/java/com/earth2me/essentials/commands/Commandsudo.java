package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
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
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("sudo")
@Aliases("esudo")
@Permission("essentials.sudo")
public class Commandsudo {
    private final Essentials ess;

    public Commandsudo(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @SudoSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+", 2);
            if (args.length < 2) {
                throw new NotEnoughArgumentsException();
            }
            final boolean multiple = !sender.isPlayer() || sender.isAuthorized("essentials.sudo.multiple");
            if ((args[0].equals("*") || args[0].equals("**")) && !multiple) {
                throw new PlayerNotFoundException();
            }

            final List<User> targets = CommandTargetUtil.onlineUsers(ess, sender, args[0]);
            sender.sendTl("sudoRun", args[0], args[1], "");
            for (final User target : targets) {
                updatePlayer(sender, target, args[1]);
            }
        } catch (final Exception exception) {
            ess.showError(sender, exception, "sudo");
        }
    }

    private void updatePlayer(final CommandSource sender, final User user, final String command) {
        if (user.getName().equals(sender.getSender().getName())) {
            return;
        }
        if (user.isAuthorized("essentials.sudo.exempt") && sender.isPlayer()) {
            sender.sendTl("sudoExempt", user.getName());
            return;
        }

        if (command.toLowerCase(Locale.ENGLISH).startsWith("c:")) {
            user.getBase().chat(command.substring(2));
            return;
        }

        if (command.length() > 0) {
            ess.scheduleSyncDelayedTask(() -> {
                try {
                    user.getBase().chat("/" + command);
                } catch (final Exception exception) {
                    sender.sendTl("errorCallingCommand", command);
                }
            });
        }
    }

    @CustomSuggestion
    public @interface SudoSuggestions {
    }

    @SudoSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String input = context.getInput().substring(builder.getStart());
        if (!input.contains(" ")) {
            for (final User user : essentials.getOnlineUsers()) {
                if (essentials.canInteractWith(sender, user)) {
                    builder.suggest(user.getName());
                }
            }
            if (!sender.isPlayer() || sender.isAuthorized("essentials.sudo.multiple")) {
                builder.suggest("*").suggest("**");
            }
        } else {
            builder.createOffset(builder.getStart() + input.indexOf(' ') + 1).suggest("c:");
        }
        return builder.buildFuture();
    }
}
