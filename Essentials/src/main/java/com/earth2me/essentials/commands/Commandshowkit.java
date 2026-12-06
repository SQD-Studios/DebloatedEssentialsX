package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Kit;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("showkit")
@Aliases({"kitpreview", "preview", "kitshow"})
@Permission("essentials.showkit")
public class Commandshowkit {
    private final Essentials essentials;

    public Commandshowkit(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void showKit(final @Executor Player player, @KitSuggestions @StringArg(WORD) final String kitNames) {
        essentials.recordCommand("showkit");
        final CommandSource sender = new CommandSource(essentials, player);
        try {
            for (final String kitName : kitNames.toLowerCase(Locale.ENGLISH).split(",")) {
                sender.sendTl("kitContains", kitName);
                for (final String item : new Kit(kitName, essentials).getItems()) {
                    sender.sendTl("kitItem", item);
                }
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "showkit");
        }
    }

    @CustomSuggestion
    public @interface KitSuggestions {
    }

    @KitSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestKits(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        for (final Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
            if (plugin instanceof Essentials essentials) {
                for (final String kit : essentials.getKits().getKitKeys()) {
                    builder.suggest(kit);
                }
                break;
            }
        }
        return builder.buildFuture();
    }
}
