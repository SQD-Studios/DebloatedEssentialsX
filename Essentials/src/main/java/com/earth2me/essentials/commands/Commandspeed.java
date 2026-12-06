package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.utils.FloatUtil;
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
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("speed")
@Aliases("espeed")
@Permission("essentials.speed")
public class Commandspeed {
    private static final List<String> TYPES = Arrays.asList("walk", "fly", "1", "1.5", "1.75", "2");
    private static final List<String> SPEEDS = Arrays.asList("1", "1.5", "1.75", "2");
    private final Essentials ess;

    public Commandspeed(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(ess, sender, "", null);
    }

    @Executes
    void run(final CommandSender sender, @SpeedSuggestions @StringArg(GREEDY) final String arguments) {
        execute(ess, sender, arguments, null);
    }

    static void execute(final Essentials essentials, final CommandSender commandSender, final String arguments, final Boolean defaultFly) {
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            if (sender.isPlayer()) {
                final User user = essentials.getUser(sender.getPlayer());
                if (args.length < 1) {
                    throw new NotEnoughArgumentsException();
                }

                final boolean isBypass = user.isAuthorized("essentials.speed.bypass");
                final boolean isFly;
                final float speed;
                if (args.length == 1) {
                    final boolean inferredFly = defaultFly == null ? user.getBase().isFlying() : defaultFly;
                    isFly = flyPermCheck(user, inferredFly);
                    speed = getMoveSpeed(args[0]);
                } else {
                    isFly = flyPermCheck(user, isFlyMode(args[0]));
                    speed = getMoveSpeed(args[1]);
                    if (args.length > 2 && user.isAuthorized("essentials.speed.others")) {
                        if (args[2].trim().length() < 2) {
                            throw new PlayerNotFoundException();
                        }
                        speedOtherPlayers(essentials.getServer(), sender, isFly, isBypass, speed, args[2], essentials);
                        return;
                    }
                }

                if (isFly) {
                    user.getBase().setFlySpeed(getRealMoveSpeed(essentials, speed, true, isBypass));
                    user.sendTl("moveSpeed", AdventureUtil.parsed(user.playerTl("flying")), speed, user.getDisplayName());
                } else {
                    user.getBase().setWalkSpeed(getRealMoveSpeed(essentials, speed, false, isBypass));
                    user.sendTl("moveSpeed", AdventureUtil.parsed(user.playerTl("walking")), speed, user.getDisplayName());
                }
            } else {
                if (args.length < 3) {
                    throw new NotEnoughArgumentsException();
                }
                final boolean isFly = isFlyMode(args[0]);
                speedOtherPlayers(essentials.getServer(), sender, isFly, true, getMoveSpeed(args[1]), args[2], essentials);
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "speed");
        }
    }

    private static void speedOtherPlayers(final Server server, final CommandSource sender, final boolean isFly, final boolean isBypass, final float speed, final String name, final Essentials essentials) throws PlayerNotFoundException {
        final boolean skipHidden = sender.isPlayer() && !essentials.getUser(sender.getPlayer()).canInteractVanished();
        boolean foundUser = false;
        final List<Player> matchedPlayers = server.matchPlayer(name);
        for (final Player matchPlayer : matchedPlayers) {
            final User player = essentials.getUser(matchPlayer);
            if (skipHidden && player.isHidden(sender.getPlayer()) && player.isHiddenFrom(sender.getPlayer())) {
                continue;
            }
            foundUser = true;
            if (isFly) {
                matchPlayer.setFlySpeed(getRealMoveSpeed(essentials, speed, true, isBypass));
                sender.sendTl("moveSpeed", AdventureUtil.parsed(sender.tl("flying")), speed, matchPlayer.getDisplayName());
            } else {
                matchPlayer.setWalkSpeed(getRealMoveSpeed(essentials, speed, false, isBypass));
                sender.sendTl("moveSpeed", AdventureUtil.parsed(sender.tl("walking")), speed, matchPlayer.getDisplayName());
            }
        }
        if (!foundUser) {
            throw new PlayerNotFoundException();
        }
    }

    private static Boolean flyPermCheck(final User user, final boolean input) {
        final boolean canFly = user.isAuthorized("essentials.speed.fly");
        final boolean canWalk = user.isAuthorized("essentials.speed.walk");
        if (input && canFly || !input && canWalk || !canFly && !canWalk) {
            return input;
        } else return !canWalk;
    }

    private static boolean isFlyMode(final String modeString) throws NotEnoughArgumentsException {
        final boolean isFlyMode;
        if (modeString.contains("fly") || modeString.equalsIgnoreCase("f")) {
            isFlyMode = true;
        } else if (modeString.contains("walk") || modeString.contains("run") || modeString.equalsIgnoreCase("w") || modeString.equalsIgnoreCase("r")) {
            isFlyMode = false;
        } else {
            throw new NotEnoughArgumentsException();
        }
        return isFlyMode;
    }

    private static float getMoveSpeed(final String moveSpeed) throws NotEnoughArgumentsException {
        float userSpeed;
        try {
            userSpeed = FloatUtil.parseFloat(moveSpeed);
            if (userSpeed > 10f) {
                userSpeed = 10f;
            } else if (userSpeed < 0.0001f) {
                userSpeed = 0.0001f;
            }
        } catch (final NumberFormatException e) {
            throw new NotEnoughArgumentsException();
        }
        return userSpeed;
    }

    private static float getRealMoveSpeed(final Essentials essentials, final float userSpeed, final boolean isFly, final boolean isBypass) {
        final float defaultSpeed = isFly ? 0.1f : 0.2f;
        float maxSpeed = 1f;
        if (!isBypass) {
            maxSpeed = (float) (isFly ? essentials.getSettings().getMaxFlySpeed() : essentials.getSettings().getMaxWalkSpeed());
        }

        if (userSpeed < 1f) {
            return defaultSpeed * userSpeed;
        } else {
            final float ratio = ((userSpeed - 1) / 9) * (maxSpeed - defaultSpeed);
            return ratio + defaultSpeed;
        }
    }

    @CustomSuggestion
    public @interface SpeedSuggestions {
    }

    @SpeedSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        if (args.length == 1) {
            TYPES.forEach(builder::suggest);
        } else if (args.length == 2) {
            final SuggestionsBuilder speedBuilder = builder.createOffset(builder.getStart() + args[0].length() + 1);
            SPEEDS.forEach(speedBuilder::suggest);
            return speedBuilder.buildFuture();
        } else if (args.length == 3 && sender.isAuthorized("essentials.speed.others")) {
            final SuggestionsBuilder playerBuilder = builder.createOffset(builder.getStart() + args[0].length() + args[1].length() + 2);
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
