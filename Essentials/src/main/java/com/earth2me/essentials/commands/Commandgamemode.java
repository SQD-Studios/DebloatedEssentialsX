package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.IUser;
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
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("gamemode")
@Aliases({"egamemode", "gm", "egm"})
@Permission("essentials.gamemode")
public class Commandgamemode {
    private static final List<String> STANDARD_OPTIONS = Arrays.asList("creative", "survival", "adventure", "spectator", "toggle");
    private final Essentials ess;

    public Commandgamemode(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(ess, sender, "", null, false);
    }

    @Executes
    void run(final CommandSender sender, @GamemodeSuggestions @StringArg(GREEDY) final String arguments) {
        execute(ess, sender, arguments, null, false);
    }

    static void execute(final Essentials essentials, final CommandSender commandSender, final String arguments, final GameMode defaultMode, final boolean directMode) {
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            if (sender.isPlayer()) {
                final User actor = essentials.getUser(sender.getPlayer());
                GameMode gameMode;
                if (args.length == 0) {
                    if (!directMode) {
                        throw new NotEnoughArgumentsException();
                    }
                    gameMode = defaultMode;
                } else if (args.length > 1 && args[1].trim().length() > 2 && actor.isAuthorized("essentials.gamemode.others")) {
                    gameMode = matchGameMode(args[0].toLowerCase(Locale.ENGLISH));
                    for (final User target : CommandTargetUtil.onlineUsers(essentials, sender, args[1])) {
                        setUserGamemode(sender, gameMode, target);
                    }
                    return;
                } else {
                    try {
                        gameMode = matchGameMode(args[0].toLowerCase(Locale.ENGLISH));
                    } catch (final NotEnoughArgumentsException exception) {
                        if (actor.isAuthorized("essentials.gamemode.others") && directMode) {
                            for (final User target : CommandTargetUtil.onlineUsers(essentials, sender, args[0])) {
                                setUserGamemode(sender, defaultMode, target);
                            }
                            return;
                        }
                        throw new NotEnoughArgumentsException();
                    }
                }

                if (gameMode == null) {
                    gameMode = nextGameMode(actor);
                }
                if (isProhibitedChange(actor, gameMode)) {
                    actor.sendTl("cantGamemode", actor.playerTl(gameMode.toString().toLowerCase(Locale.ENGLISH)));
                    return;
                }
                actor.getBase().setGameMode(gameMode);
                actor.sendTl("gameMode", actor.playerTl(actor.getBase().getGameMode().toString().toLowerCase(Locale.ENGLISH)), actor.getDisplayName());
            } else {
                if (args.length == 0) {
                    throw new NotEnoughArgumentsException();
                }
                final GameMode gameMode;
                final String targetSelector;
                if (args.length == 1 && directMode) {
                    gameMode = defaultMode;
                    targetSelector = args[0];
                } else if (args.length > 1) {
                    gameMode = matchGameMode(args[0]);
                    targetSelector = args[1];
                } else {
                    throw new NotEnoughArgumentsException();
                }
                for (final User target : CommandTargetUtil.onlineUsers(essentials, sender, targetSelector)) {
                    setUserGamemode(sender, gameMode, target);
                }
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "gamemode");
        }
    }

    private static GameMode nextGameMode(final User user) {
        return user.getBase().getGameMode() == GameMode.SURVIVAL ? GameMode.CREATIVE : user.getBase().getGameMode() == GameMode.CREATIVE ? GameMode.ADVENTURE : GameMode.SURVIVAL;
    }

    private static void setUserGamemode(final CommandSource sender, final GameMode gameMode, final User user) throws NotEnoughArgumentsException {
        if (gameMode == null) {
            throw new NotEnoughArgumentsException(sender.tl("gameModeInvalid"));
        }

        if (sender.isPlayer() && isProhibitedChange(sender.getUser(), gameMode)) {
            sender.sendTl("cantGamemode", gameMode.name());
            return;
        }

        user.getBase().setGameMode(gameMode);
        sender.sendTl("gameMode", sender.tl(gameMode.toString().toLowerCase(Locale.ENGLISH)), user.getDisplayName());
    }

    // essentials.gamemode will let them change to any but essentials.gamemode.survival would only let them change to survival.
    private static boolean isProhibitedChange(final IUser user, final GameMode to) {
        return user != null && !user.isAuthorized("essentials.gamemode.all") && !user.isAuthorized("essentials.gamemode." + to.name().toLowerCase());
    }

    private static GameMode matchGameMode(String modeString) throws NotEnoughArgumentsException {
        GameMode mode = null;
        modeString = modeString.toLowerCase();
        if (modeString.equalsIgnoreCase("gmc") || modeString.equalsIgnoreCase("egmc") || modeString.contains("creat") || modeString.equalsIgnoreCase("1") || modeString.equalsIgnoreCase("c")) {
            mode = GameMode.CREATIVE;
        } else if (modeString.equalsIgnoreCase("gms") || modeString.equalsIgnoreCase("egms") || modeString.contains("survi") || modeString.equalsIgnoreCase("0") || modeString.equalsIgnoreCase("s")) {
            mode = GameMode.SURVIVAL;
        } else if (modeString.equalsIgnoreCase("gma") || modeString.equalsIgnoreCase("egma") || modeString.contains("advent") || modeString.equalsIgnoreCase("2") || modeString.equalsIgnoreCase("a")) {
            mode = GameMode.ADVENTURE;
        } else if (modeString.equalsIgnoreCase("gmsp") || modeString.equalsIgnoreCase("egmsp") || modeString.contains("spec") || modeString.equalsIgnoreCase("3") || modeString.equalsIgnoreCase("sp")) {
            mode = GameMode.SPECTATOR;
        } else if (!modeString.equalsIgnoreCase("gmt") && !modeString.equalsIgnoreCase("egmt") && !modeString.contains("toggle") && !modeString.contains("cycle") && !modeString.equalsIgnoreCase("t")) {
            throw new NotEnoughArgumentsException();
        }
        return mode;
    }

    @CustomSuggestion
    public @interface GamemodeSuggestions {
    }

    @GamemodeSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        if (args.length == 1) {
            STANDARD_OPTIONS.forEach(builder::suggest);
        }
        if (args.length == 2 && sender.isAuthorized("essentials.gamemode.others")) {
            final SuggestionsBuilder playerBuilder = builder.createOffset(builder.getStart() + args[0].length() + 1);
            for (final User user : essentials.getOnlineUsers()) {
                if (essentials.canInteractWith(sender, user)) {
                    playerBuilder.suggest(user.getName());
                }
            }
            return playerBuilder.buildFuture();
        }
        return builder.buildFuture();
    }
}
