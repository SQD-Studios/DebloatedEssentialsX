package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import net.ess3.api.TranslatableException;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("deljail")
@Aliases({"edeljail", "remjail", "eremjail", "rmjail", "ermjail"})
@Permission("essentials.deljail")
public class Commanddeljail {
    private final Essentials essentials;

    public Commanddeljail(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender commandSender, @JailSuggestions @StringArg(WORD) final String jailName) {
        essentials.recordCommand("deljail");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        try {
            if (essentials.getJails().getJail(jailName) == null) {
                throw new TranslatableException("jailNotExist");
            }
            essentials.getJails().removeJail(jailName);
            sender.sendTl("deleteJail", jailName);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "deljail");
        }
    }

    @CustomSuggestion
    public @interface JailSuggestions {
    }

    @JailSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestJails(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        try {
            JavaPlugin.getPlugin(Essentials.class).getJails().getList().forEach(builder::suggest);
        } catch (final Exception ignored) {
        }
        return builder.buildFuture();
    }
}
