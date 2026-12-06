package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Console;
import com.earth2me.essentials.User;
import com.earth2me.essentials.messaging.IMessageRecipient;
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
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("msg")
@Aliases({"w", "m", "t", "pm", "emsg", "epm", "tell", "etell", "whisper", "ewhisper"})
@Permission("essentials.msg")
public class Commandmsg {
    private final Essentials ess;

    public Commandmsg(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @MsgSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        ess.recordCommand("msg");
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+", 2);
            if (args.length < 2) {
                throw new NotEnoughArgumentsException();
            }

            String message = args[1];
            final IMessageRecipient messageSender;
            if (sender.isPlayer()) {
                final User user = ess.getUser(sender.getPlayer());
                messageSender = user;
                // Muted players are handled in SimpleMessageRecipient#sendMessage so the message can still
                // be shown to social spies before being dropped instead of being delivered to the recipient.
                message = FormatUtil.formatMessage(user, "essentials.msg", message);
            } else {
                messageSender = Console.getInstance();
                message = FormatUtil.replaceFormat(message);
            }

            if (args[0].equalsIgnoreCase(Console.NAME) || args[0].equalsIgnoreCase(Console.displayName())) {
                messageSender.sendMessage(Console.getInstance(), message);
                return;
            }

            final boolean canWildcard = sender.isAuthorized("essentials.msg.multiple");
            if ((args[0].equals("*") || args[0].equals("**")) && !canWildcard && sender.isPlayer()) {
                throw new PlayerNotFoundException();
            }
            final List<User> recipients = CommandTargetUtil.onlineUsers(ess, sender, args[0]);
            for (final User recipient : recipients) {
                messageSender.sendMessage(recipient, message);
            }
        } catch (final Exception exception) {
            ess.showError(sender, exception, "msg");
        }
    }

    @CustomSuggestion
    public @interface MsgSuggestions {
    }

    @MsgSuggestions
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
        }
        return builder.buildFuture();
    }
}
