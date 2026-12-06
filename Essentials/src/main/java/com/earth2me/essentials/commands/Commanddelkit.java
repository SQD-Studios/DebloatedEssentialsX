package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Kit;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("delkit")
@Aliases({"edelkit", "remkit", "eremkit", "rmkit", "ermkit", "deletekit", "edeletekit"})
@Permission("essentials.delkit")
public class Commanddelkit {
    private final Essentials essentials;

    public Commanddelkit(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void listKits(final CommandSender commandSender) {
        essentials.recordCommand("delkit");
        try {
            final String kitList = essentials.getKits().listKits(essentials, null);
            new CommandSource(essentials, commandSender).sendTl(kitList.length() > 0 ? "kits" : "noKits", kitList);
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, commandSender), exception, "delkit");
        }
    }

    @Executes
    void deleteKit(final CommandSender commandSender, @KitSuggestions @StringArg(WORD) final String requestedKit) {
        essentials.recordCommand("delkit");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            final String kitName = essentials.getKits().matchKit(requestedKit);
            final Kit kit = new Kit(kitName, essentials);
            if (sender.isPlayer()) {
                kit.checkPerms(essentials.getUser(sender.getPlayer()));
            }
            essentials.getKits().removeKit(kitName);
            sender.sendTl("deleteKit", kitName);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "delkit");
        }
    }

    @CustomSuggestion
    public @interface KitSuggestions {
    }

    @KitSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestKits(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        JavaPlugin.getPlugin(Essentials.class).getKits().getKitKeys().forEach(builder::suggest);
        return builder.buildFuture();
    }
}
