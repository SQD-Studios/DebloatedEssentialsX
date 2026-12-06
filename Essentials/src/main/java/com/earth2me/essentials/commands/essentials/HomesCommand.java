package com.earth2me.essentials.commands.essentials;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

public class HomesCommand {
    private static final String HOMES_USAGE = "/<command> homes (fix | delete [world])";
    private final Essentials ess;

    public HomesCommand(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    public void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    public void run(final CommandSender sender, @HomesSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
        try {
        if (args.length < 1) {
            sender.sendMessage("This sub-command provides a utility to mass-delete homes based on user options:");
            sender.sendMessage("Use \"fix\" to delete all homes inside non-existent or unloaded worlds.");
            sender.sendMessage("Use \"delete\" to delete all existing homes.");
            sender.sendMessage("Use \"delete <worldname>\" to delete all homes inside a specific world.");
            throw new Exception(HOMES_USAGE);
        }

        switch (args[0]) {
            case "fix":
                sender.sendTl("fixingHomes");
                ess.runTaskAsynchronously(() -> {
                    for (final UUID u : ess.getUsers().getAllUserUUIDs()) {
                        final User user = ess.getUsers().loadUncachedUser(u);
                        if (user == null) {
                            continue;
                        }
                        for (String homeName : user.getHomes()) {
                            try {
                                if (user.getHome(homeName) == null) {
                                    user.delHome(homeName);
                                }
                            } catch (Exception e) {
                                ess.getLogger().info("Unable to delete home " + homeName + " for " + user.getName());
                            }
                        }
                    }
                    sender.sendTl("fixedHomes");
                });
                break;
            case "delete":
                final boolean filterByWorld = args.length >= 2;
                if (filterByWorld && Bukkit.getWorld(args[1]) == null) {
                    throw new TranslatableException("invalidWorld");
                }
                if (filterByWorld) {
                    sender.sendTl("deletingHomesWorld", args[1]);
                } else {
                    sender.sendTl("deletingHomes");
                }
                ess.runTaskAsynchronously(() -> {
                    for (final UUID u : ess.getUsers().getAllUserUUIDs()) {
                        final User user = ess.getUsers().loadUncachedUser(u);
                        if (user == null) {
                            continue;
                        }
                        for (String homeName : user.getHomes()) {
                            try {
                                final Location home = user.getHome(homeName);
                                if (!filterByWorld || home != null && home.getWorld() != null && home.getWorld().getName().equals(args[1])) {
                                    user.delHome(homeName);
                                }
                            } catch (Exception e) {
                                ess.getLogger().info("Unable to delete home " + homeName + " for " + user.getName());
                            }
                        }
                    }

                    if (filterByWorld) {
                        sender.sendTl("deletedHomesWorld", args[1]);
                    } else {
                        sender.sendTl("deletedHomes");
                    }
                });
                break;
            default:
                throw new Exception(HOMES_USAGE);
        }
        } catch (final Exception exception) {
            ess.showError(sender, exception, "essentials homes");
        }
    }

    @CustomSuggestion
    public @interface HomesSuggestions {
    }

    @HomesSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        if (args.length == 1) {
            builder.suggest("fix").suggest("delete");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("delete")) {
            for (final World world : Bukkit.getWorlds()) {
                builder.createOffset(builder.getStart() + args[0].length() + 1).suggest(world.getName());
            }
        }
        return builder.buildFuture();
    }
}
