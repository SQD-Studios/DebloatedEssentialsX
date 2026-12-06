package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.craftbukkit.SetExpFix;
import com.earth2me.essentials.utils.NumberUtil;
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
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("exp")
@Aliases({"eexp", "xp"})
@Permission("essentials.exp")
public class Commandexp {
    private final Essentials essentials;

    public Commandexp(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender);
    }

    @Executes
    void run(final CommandSender sender, @ExpSuggestions @StringArg(WORD) final String action) {
        execute(sender, action);
    }

    @Executes
    void run(final CommandSender sender, @ExpSuggestions @StringArg(WORD) final String action, @ExpSuggestions @StringArg(WORD) final String argument) {
        execute(sender, action, argument);
    }

    @Executes
    void run(final CommandSender sender, @ExpSuggestions @StringArg(WORD) final String action, @ExpSuggestions @StringArg(WORD) final String targetName, @ExpSuggestions @StringArg(WORD) final String amount) {
        execute(sender, action, targetName, amount);
    }

    private void execute(final CommandSender commandSender, final String... args) {
        essentials.recordCommand("exp");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        final User user = commandSender instanceof Player player ? essentials.getUser(player) : null;
        try {
            if (args.length == 0) {
                if (user == null) {
                    throw new NotEnoughArgumentsException();
                }
                showExp(sender, user);
                return;
            }

            final ExpCommands command;
            try {
                command = ExpCommands.valueOf(args[0].toUpperCase(Locale.ENGLISH));
            } catch (final IllegalArgumentException exception) {
                throw new NotEnoughArgumentsException(exception);
            }

            if (!command.hasPermission(user)) {
                user.sendTl("noAccessSubCommand", "/exp " + command.name().toLowerCase(Locale.ENGLISH));
                return;
            }

            switch (command) {
                case SET:
                    if (args.length == 3 && command.hasOtherPermission(user)) {
                        forOnlineTargets(user, args[1], target -> setExp(sender, target, args[2], false));
                    } else if (args.length == 2 && user != null) {
                        setExp(sender, user, args[1], false);
                    } else {
                        throw new NotEnoughArgumentsException();
                    }
                    return;
                case GIVE:
                    if (args.length == 3 && command.hasOtherPermission(user)) {
                        forOnlineTargets(user, args[1], target -> setExp(sender, target, args[2], true));
                    } else if (args.length == 2 && user != null) {
                        setExp(sender, user, args[1], true);
                    } else {
                        throw new NotEnoughArgumentsException();
                    }
                    return;
                case TAKE:
                    if (args.length == 3 && command.hasOtherPermission(user)) {
                        forOnlineTargets(user, args[1], target -> setExp(sender, target, "-" + args[2], true));
                    } else if (args.length == 2 && user != null) {
                        setExp(sender, user, "-" + args[1], true);
                    } else {
                        throw new NotEnoughArgumentsException();
                    }
                    return;
                case RESET:
                    if (args.length == 2 && command.hasOtherPermission(user)) {
                        forOnlineTargets(user, args[1], target -> setExp(sender, target, "0", false));
                    } else if (user != null) {
                        setExp(sender, user, "0", false);
                    } else {
                        throw new NotEnoughArgumentsException();
                    }
                    return;
                case SHOW:
                    if (args.length == 2 && (user == null || user.isAuthorized("essentials.exp.others"))) {
                        final User target = essentials.matchUser(essentials.getServer(), user, args[1], false, false);
                        showExp(sender, target);
                    } else if (user != null) {
                        showExp(sender, user);
                    } else {
                        throw new NotEnoughArgumentsException();
                    }
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "exp");
        }
    }

    private void forOnlineTargets(final User sourceUser, final String targetName, final ExpAction action) throws Exception {
        if (targetName.isEmpty()) {
            throw new PlayerNotFoundException();
        }

        if (targetName.equals("*") || targetName.equals("**")) {
            final boolean skipHidden = sourceUser != null && !sourceUser.canInteractVanished();
            for (final User target : essentials.getOnlineUsers()) {
                if (!skipHidden || !target.isHidden(sourceUser.getBase()) || !target.isHiddenFrom(sourceUser.getBase())) {
                    action.accept(target);
                }
            }
            return;
        }

        action.accept(essentials.matchUser(essentials.getServer(), sourceUser, targetName, false, false));
    }

    private void showExp(final CommandSource sender, final User target) {
        sender.sendTl("exp", target.getDisplayName(), SetExpFix.getTotalExperience(target.getBase()), target.getBase().getLevel(), SetExpFix.getExpUntilNextLevel(target.getBase()));
    }

    private void setExp(final CommandSource sender, final User target, String amountText, final boolean give) throws NotEnoughArgumentsException {
        long amount;
        amountText = amountText.toLowerCase(Locale.ENGLISH);
        if (amountText.contains("l")) {
            amountText = amountText.replace("l", "");
            int neededLevel = Integer.parseInt(amountText);
            if (give) {
                neededLevel += target.getBase().getLevel();
            }
            amount = SetExpFix.getExpToLevel(neededLevel);
            SetExpFix.setTotalExperience(target.getBase(), 0);
        } else {
            amount = Long.parseLong(amountText);
            if (amount > Integer.MAX_VALUE || amount < Integer.MIN_VALUE) {
                throw new NotEnoughArgumentsException();
            }
        }

        if (give) {
            amount += SetExpFix.getTotalExperience(target.getBase());
        }
        amount = Math.max(0L, Math.min(Integer.MAX_VALUE, amount));
        SetExpFix.setTotalExperience(target.getBase(), (int) amount);
        sender.sendTl("expSet", target.getDisplayName(), amount);
    }

    @CustomSuggestion
    public @interface ExpSuggestions {
    }

    @ExpSuggestions
    public static CompletableFuture<Suggestions> suggestExp(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        final User user = sender instanceof Player player ? essentials.getUser(player) : null;
        final String input = builder.getInput();
        final String trimmedInput = input.trim();
        final String[] tokens = trimmedInput.isEmpty() ? new String[0] : trimmedInput.split("\\s+");
        final int argumentIndex = input.endsWith(" ") ? tokens.length : tokens.length - 1;

        if (argumentIndex <= 1) {
            builder.suggest("show");
            for (final ExpCommands command : ExpCommands.values()) {
                if (command.hasPermission(user)) {
                    builder.suggest(command.name().toLowerCase(Locale.ENGLISH));
                }
            }
            return builder.buildFuture();
        }

        final ExpCommands command;
        try {
            command = ExpCommands.valueOf(tokens[1].toUpperCase(Locale.ENGLISH));
        } catch (final IllegalArgumentException exception) {
            return builder.buildFuture();
        }

        if (argumentIndex == 2 && sender instanceof Player && command.hasOtherPermission(user)) {
            addOnlinePlayers(essentials, user, builder);
        } else if ((command == ExpCommands.SET || command == ExpCommands.GIVE) && command.hasPermission(user)) {
            suggestLevels(builder);
        } else if (argumentIndex == 2 && command == ExpCommands.SHOW && (user == null || user.isAuthorized("essentials.exp.others"))) {
            addOnlinePlayers(essentials, user, builder);
        } else if (argumentIndex >= 3 && (command == ExpCommands.SET || command == ExpCommands.GIVE || command == ExpCommands.TAKE)) {
            suggestLevels(builder);
        }
        return builder.buildFuture();
    }

    private static void addOnlinePlayers(final Essentials essentials, final User viewer, final SuggestionsBuilder builder) {
        final boolean showHidden = viewer != null && viewer.canInteractVanished();
        for (final User target : essentials.getOnlineUsers()) {
            if (viewer == null || target.getBase().equals(viewer.getBase()) || viewer.getBase().canSee(target.getBase()) || showHidden) {
                builder.suggest(target.getName());
            }
        }
        builder.suggest("*").suggest("**");
    }

    private static void suggestLevels(final SuggestionsBuilder builder) {
        final String remaining = builder.getRemaining().toLowerCase(Locale.ENGLISH).replace("l", "");
        if (NumberUtil.isInt(remaining)) {
            builder.suggest(remaining).suggest(remaining + "l");
        } else {
            builder.suggest("0").suggest("1").suggest("10").suggest("100");
        }
    }

    @FunctionalInterface
    private interface ExpAction {
        void accept(User target) throws Exception;
    }

    private enum ExpCommands {
        SET,
        GIVE,
        TAKE,
        RESET,
        SHOW(false);

        private final boolean permissionCheck;

        ExpCommands() {
            this(true);
        }

        ExpCommands(final boolean permissionCheck) {
            this.permissionCheck = permissionCheck;
        }

        boolean hasPermission(final User user) {
            return user == null || !permissionCheck || user.isAuthorized("essentials.exp." + name().toLowerCase(Locale.ENGLISH));
        }

        boolean hasOtherPermission(final User user) {
            return user == null || user.isAuthorized("essentials.exp." + name().toLowerCase(Locale.ENGLISH) + ".others");
        }
    }
}
