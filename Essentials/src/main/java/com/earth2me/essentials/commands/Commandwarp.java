package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Trade;
import com.earth2me.essentials.User;
import com.earth2me.essentials.api.IWarps;
import com.earth2me.essentials.utils.NumberUtil;
import com.earth2me.essentials.utils.StringUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.IUser;
import net.ess3.api.TranslatableException;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("warp")
@Aliases({"ewarp", "warps", "ewarps"})
@Permission("essentials.warp")
public class Commandwarp {
    private static final int WARPS_PER_PAGE = 20;
    private final Essentials ess;

    public Commandwarp(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @WarpSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender commandSender, final String arguments) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        try {
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            if (sender.isPlayer()) {
                final User owner = ess.getUser(sender.getPlayer());
                if (args.length == 0 || NumberUtil.isInt(args[0])) {
                    if (!owner.isAuthorized("essentials.warp.list")) {
                        throw new TranslatableException("warpListPermission");
                    }
                    warpList(sender, args, owner);
                    return;
                }
                if (args.length == 2 && (owner.isAuthorized("essentials.warp.otherplayers") || owner.isAuthorized("essentials.warp.others"))) {
                    final User target = ess.matchUser(ess.getServer(), owner, args[1], owner.canInteractVanished(), false);
                    warpUser(owner, target, args[0]);
                    return;
                }
                warpUser(owner, owner, args[0]);
            } else if (args.length < 2 || NumberUtil.isInt(args[0])) {
                warpList(sender, args, null);
            } else {
                final User target = ess.matchUser(ess.getServer(), null, args[1], true, false);
                target.getAsyncTeleport().warp(target, args[0], null, TeleportCause.COMMAND, exceptionFuture(sender));
            }
        } catch (final Exception exception) {
            ess.showError(sender, exception, "warp");
        }
    }

    //TODO: Use one of the new text classes, like /help ?
    private void warpList(final CommandSource sender, final String[] args, final IUser user) throws Exception {
        final IWarps warps = ess.getWarps();
        final List<String> warpNameList = getAvailableWarpsFor(user);

        if (warpNameList.isEmpty()) {
            throw new TranslatableException("noWarpsDefined");
        }
        int page = 1;
        if (args.length > 0 && NumberUtil.isInt(args[0])) {
            page = Integer.parseInt(args[0]);
        }

        final int maxPages = (int) Math.ceil(warpNameList.size() / (double) WARPS_PER_PAGE);

        if (page > maxPages) {
            page = maxPages;
        }

        final int warpPage = (page - 1) * WARPS_PER_PAGE;
        final String warpList = StringUtil.joinList(warpNameList.subList(warpPage, warpPage + Math.min(warpNameList.size() - warpPage, WARPS_PER_PAGE)));

        if (warpNameList.size() > WARPS_PER_PAGE) {
            sender.sendTl("warpsCount", warpNameList.size(), page, maxPages);
            sender.sendTl("warpList", warpList);
        } else {
            sender.sendTl("warps", warpList);
        }
    }

    private void warpUser(final User owner, final User user, final String name) throws Exception {
        final Trade chargeWarp = new Trade("warp-" + name.toLowerCase(Locale.ENGLISH).replace('_', '-'), ess);
        final Trade chargeCmd = new Trade("warp", ess);
        final BigDecimal fullCharge = chargeWarp.getCommandCost(user).add(chargeCmd.getCommandCost(user));
        final Trade charge = new Trade(fullCharge, ess);
        charge.isAffordableFor(owner);
        if (ess.getSettings().getPerWarpPermission() && !owner.isAuthorized("essentials.warps." + name)) {
            throw new TranslatableException("warpUsePermission");
        }
        owner.getAsyncTeleport().warp(user, name, charge, TeleportCause.COMMAND, exceptionFuture(user.getSource()));
    }

    private CompletableFuture<Boolean> exceptionFuture(final CommandSource sender) {
        final CompletableFuture<Boolean> future = new CompletableFuture<>();
        future.exceptionally(exception -> {
            ess.showError(sender, exception, "warp");
            return false;
        });
        return future;
    }

    private List<String> getAvailableWarpsFor(final IUser user) {
        if (ess.getSettings().getPerWarpPermission() && user != null) {
            return ess.getWarps().getList().stream()
                .filter(warpName -> user.isAuthorized("essentials.warps." + warpName))
                .collect(Collectors.toList());
        }

        return new ArrayList<>(ess.getWarps().getList());
    }

    @CustomSuggestion
    public @interface WarpSuggestions {
    }

    @WarpSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = org.bukkit.plugin.java.JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        final String[] args = context.getInput().substring(builder.getStart()).split("\\s+", -1);
        if (args.length == 1) {
            final User user = sender.isPlayer() ? essentials.getUser(sender.getPlayer()) : null;
            if (user == null || user.isAuthorized("essentials.warp.list")) {
                for (final String warp : essentials.getWarps().getList()) {
                    builder.suggest(warp);
                }
            }
            return builder.buildFuture();
        }
        if (args.length == 2 && (!sender.isPlayer() || sender.isAuthorized("essentials.warp.otherplayers") || sender.isAuthorized("essentials.warp.others"))) {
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
