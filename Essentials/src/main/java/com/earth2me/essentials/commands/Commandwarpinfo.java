package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("warpinfo")
@Aliases("ewarpinfo")
@Permission("essentials.warpinfo")
public class Commandwarpinfo {
    private final Essentials essentials;

    public Commandwarpinfo(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender commandSender, @WarpSuggestions @StringArg(WORD) final String name) {
        essentials.recordCommand("warpinfo");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            final Location location = essentials.getWarps().getWarp(name);
            sender.sendTl("warpInfo", name);
            sender.sendTl("whoisLocation", location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "warpinfo");
        }
    }

    @CustomSuggestion
    public @interface WarpSuggestions {
    }

    @WarpSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestWarps(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        final List<String> warps = new ArrayList<>();
        for (final String warp : essentials.getWarps().getList()) {
            if (!essentials.getSettings().getPerWarpPermission() || !(sender instanceof Player) || sender.hasPermission("essentials.warps." + warp)) {
                warps.add(warp);
            }
        }
        warps.forEach(builder::suggest);
        return builder.buildFuture();
    }
}
