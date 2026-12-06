package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.textreader.SimpleTextInput;
import com.earth2me.essentials.textreader.TextPager;
import com.earth2me.essentials.utils.EnumUtil;
import com.earth2me.essentials.utils.NumberUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.essentialsx.api.v2.services.BalanceTop;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.earth2me.essentials.I18n.tlLiteral;
import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("balancetop")
@Aliases({"ebalancetop", "baltop", "ebaltop"})
@Permission("essentials.balancetop")
public class Commandbalancetop {
    public static final int MINUSERS = 50;
    private static final int CACHETIME = 2 * 60 * 1000;
    private static SimpleTextInput cache = new SimpleTextInput();
    private final Essentials essentials;

    public Commandbalancetop(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender commandSender) {
        execute(commandSender, null);
    }

    @Executes
    void run(final CommandSender commandSender, @BalancetopSuggestions @StringArg(WORD) final String pageOrForce) {
        execute(commandSender, pageOrForce);
    }

    private void execute(final CommandSender commandSender, final String pageOrForce) {
        essentials.recordCommand("balancetop");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            int page = 0;
            boolean force = false;
            if (pageOrForce != null) {
                try {
                    page = Integer.parseInt(pageOrForce);
                } catch (final NumberFormatException exception) {
                    if (pageOrForce.equalsIgnoreCase("force") && (!(commandSender instanceof Player player)
                            || essentials.getUser(player).isAuthorized("essentials.balancetop.force"))) {
                        force = true;
                    }
                }
            }

            if (!force && essentials.getBalanceTop().getCacheAge() > System.currentTimeMillis() - CACHETIME) {
                outputCache(sender, page);
                return;
            }

            if (essentials.getUsers().getUserCount() > MINUSERS) {
                sender.sendTl("orderBalances", essentials.getUsers().getUserCount());
            }

            essentials.runTaskAsynchronously(new Viewer(sender, page, force));
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "balancetop");
        }
    }

    private void outputCache(final CommandSource sender, final int page) {
        final Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(essentials.getBalanceTop().getCacheAge());
        final DateFormat format = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
        final Runnable runnable = () -> {
            sender.sendTl("balanceTop", format.format(calendar.getTime()));
            new TextPager(cache).showPage(Integer.toString(page), null, "balancetop", sender);
        };
        if (sender.getSender() instanceof BlockCommandSender) {
            essentials.scheduleSyncDelayedTask(runnable);
        } else {
            runnable.run();
        }
    }

    @CustomSuggestion
    public @interface BalancetopSuggestions {
    }

    @BalancetopSuggestions
    public static CompletableFuture<Suggestions> suggestPages(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        builder.suggest("1");
        if (!(sender instanceof Player) || sender.hasPermission("essentials.balancetop.force")) {
            builder.suggest("force");
        }
        return builder.buildFuture();
    }

    private class Viewer implements Runnable {
        private final transient CommandSource sender;
        private final transient int page;
        private final transient boolean force;

        Viewer(final CommandSource sender, final int page, final boolean force) {
            this.sender = sender;
            this.page = page;
            this.force = force;
        }

        @Override
        public void run() {
            if (essentials.getSettings().isEcoDisabled()) {
                if (essentials.getSettings().isDebug()) {
                    essentials.getLogger().info("Internal economy functions disabled, aborting baltop.");
                }
                return;
            }

            final boolean fresh = force || essentials.getBalanceTop().isCacheLocked()
                    || essentials.getBalanceTop().getCacheAge() <= System.currentTimeMillis() - CACHETIME;
            final CompletableFuture<Void> future = fresh ? essentials.getBalanceTop().calculateBalanceTopMapAsync() : CompletableFuture.completedFuture(null);
            future.thenRun(() -> {
                if (fresh) {
                    final SimpleTextInput newCache = new SimpleTextInput();
                    newCache.getLines().add(essentials.getAdventureFacet().miniToLegacy(tlLiteral("serverTotal",
                            AdventureUtil.parsed(NumberUtil.displayCurrency(essentials.getBalanceTop().getBalanceTopTotal(), essentials)))));
                    int pos = 1;
                    for (final Map.Entry<UUID, BalanceTop.Entry> entry : essentials.getBalanceTop().getBalanceTopCache().entrySet()) {
                        final BigDecimal balance = entry.getValue().getBalance();
                        final User user = essentials.getUser(entry.getKey());

                        final Statistic playOneTick = EnumUtil.getStatistic("PLAY_ONE_MINUTE", "PLAY_ONE_TICK");
                        final long playtime;
                        if (user.getBase() == null || !user.getBase().isOnline()) {
                            playtime = Bukkit.getServer().getOfflinePlayer(entry.getKey()).getStatistic(playOneTick);
                        } else {
                            playtime = user.getBase().getStatistic(playOneTick);
                        }
                        final long playTimeSecs = Math.max(playtime / 20, 0);

                        if ((essentials.getSettings().showZeroBaltop() || balance.compareTo(BigDecimal.ZERO) > 0)
                                && balance.compareTo(essentials.getSettings().getBaltopMinBalance()) >= 0
                                && (playtime == -1 || playTimeSecs >= essentials.getSettings().getBaltopMinPlaytime())) {
                            newCache.getLines().add(essentials.getAdventureFacet().miniToLegacy(tlLiteral("balanceTopLine", pos,
                                    entry.getValue().getDisplayName(), AdventureUtil.parsed(NumberUtil.displayCurrency(balance, essentials)))));
                        }
                        pos++;
                    }
                    cache = newCache;
                }
                outputCache(sender, page);
            });
        }
    }
}
