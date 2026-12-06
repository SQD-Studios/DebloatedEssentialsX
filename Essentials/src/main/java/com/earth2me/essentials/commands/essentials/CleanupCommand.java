package com.earth2me.essentials.commands.essentials;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.DateUtil;
import com.earth2me.essentials.utils.FloatUtil;
import com.earth2me.essentials.utils.NumberUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

public class CleanupCommand {
    private static final List<String> COMMON_DURATIONS = List.of("1m", "5m", "10m", "1h", "1d", "1w");
    private final Essentials ess;

    public CleanupCommand(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    public void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    public void run(final CommandSender sender, @CleanupSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        try {
            runCommand(sender, arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+"));
        } catch (final Exception exception) {
            ess.showError(sender, exception, "essentials cleanup");
        }
    }

    private void runCommand(final CommandSource sender, final String[] args) throws Exception {
        if (args.length < 1 || !NumberUtil.isInt(args[0])) {
            sender.sendMessage("This sub-command will delete users who haven't logged in in the last <days> days.");
            sender.sendMessage("Optional parameters define the minimum amount required to prevent deletion.");
            sender.sendMessage("Unless you define larger default values, this command will ignore people who have more than 0 money/homes.");
            throw new Exception("/essentials cleanup <days> [money] [homes]");
        }

        sender.sendTl("cleaning");

        final long daysArg = Long.parseLong(args[0]);
        final double moneyArg = args.length >= 2 ? FloatUtil.parseDouble(args[1].replaceAll("[^0-9.]", "")) : 0;
        final int homesArg = args.length >= 3 && NumberUtil.isInt(args[2]) ? Integer.parseInt(args[2]) : 0;

        ess.runTaskAsynchronously(() -> {
            final long currTime = System.currentTimeMillis();
            for (final UUID u : ess.getUsers().getAllUserUUIDs()) {
                final User user = ess.getUsers().loadUncachedUser(u);
                if (user == null) {
                    continue;
                }

                long lastLog = user.getLastLogout();
                if (lastLog == 0) {
                    lastLog = user.getLastLogin();
                }
                if (lastLog == 0) {
                    user.setLastLogin(currTime);
                }

                if (user.isNPC()) {
                    continue;
                }

                final long timeDiff = currTime - lastLog;
                final long milliDays = daysArg * 24L * 60L * 60L * 1000L;
                final int homeCount = user.getHomes().size();
                final double moneyCount = user.getMoney().doubleValue();

                if (lastLog == 0 || timeDiff < milliDays || homeCount > homesArg || moneyCount > moneyArg) {
                    continue;
                }

                if (ess.getSettings().isDebug()) {
                    ess.getLogger().info("Deleting user: " + user.getName() + " Money: " + moneyCount + " Homes: " + homeCount + " Last seen: " + DateUtil.formatDateDiff(lastLog));
                }

                user.reset();
            }
            sender.sendTl("cleaned");
        });
    }

    @CustomSuggestion
    public @interface CleanupSuggestions {
    }

    @CleanupSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        if (args.length == 1) {
            COMMON_DURATIONS.forEach(builder::suggest);
        } else if (args.length == 2 || args.length == 3) {
            builder.createOffset(builder.getStart() + argumentOffset(args)).suggest("-1").suggest("0");
        }
        return builder.buildFuture();
    }

    private static int argumentOffset(final String[] args) {
        int offset = 0;
        for (int i = 0; i < args.length - 1; i++) {
            offset += args[i].length() + 1;
        }
        return offset;
    }
}
