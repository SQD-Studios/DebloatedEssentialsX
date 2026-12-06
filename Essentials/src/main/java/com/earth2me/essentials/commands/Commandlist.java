package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.PlayerList;
import com.earth2me.essentials.User;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("list")
@Aliases({"elist", "online", "eonline", "playerlist", "eplayerlist", "plist", "eplist", "who", "ewho"})
@Permission("essentials.list")
public class Commandlist {
    private final Essentials essentials;

    public Commandlist(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void list(final CommandSender commandSender) {
        runList(commandSender, null);
    }

    @Executes
    void listGroup(final CommandSender commandSender, @GroupSuggestions @StringArg(WORD) final String group) {
        runList(commandSender, group);
    }

    private void runList(final CommandSender commandSender, final String group) {
        essentials.recordCommand("list");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        final User user = sender.isPlayer() ? essentials.getUser(sender.getPlayer()) : null;
        final boolean showHidden = user == null || user.isAuthorized("essentials.list.hidden") || user.canInteractVanished();
        sender.sendComponent(essentials.getAdventureFacet().deserializeMiniMessage(PlayerList.listSummary(essentials, user, showHidden)));
        final Map<String, List<User>> playerList = PlayerList.getPlayerLists(essentials, user, showHidden);
        if (group != null) {
            try {
                sender.sendComponent(essentials.getAdventureFacet().deserializeMiniMessage(PlayerList.listGroupUsers(essentials, playerList, group.toLowerCase())));
            } catch (final Exception exception) {
                essentials.showError(sender, exception, "list");
            }
            return;
        }
        for (final String output : PlayerList.prepareGroupedList(essentials, sender, "list", playerList)) {
            sender.sendComponent(essentials.getAdventureFacet().deserializeMiniMessage(output));
        }
    }

    @CustomSuggestion
    public @interface GroupSuggestions {
    }

    @GroupSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestGroups(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        for (final Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
            if (plugin instanceof Essentials essentials) {
                final CommandSender sender = context.getSource().getSender();
                final User user = sender instanceof Player player ? essentials.getUser(player) : null;
                for (final String group : PlayerList.getPlayerLists(essentials, user, false).keySet()) {
                    builder.suggest(group);
                }
                break;
            }
        }
        return builder.buildFuture();
    }
}
