package net.essentialsx.discord.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.CommandSource;
import net.essentialsx.discord.EssentialsDiscord;
import net.essentialsx.discord.JDADiscordService;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

@Command("discord")
@Aliases("ediscord")
@Permission("essentials.discord")
public class Commanddiscord {
    private final EssentialsDiscord plugin;

    public Commanddiscord(final EssentialsDiscord plugin) {
        this.plugin = plugin;
    }

    @Executes
    void run(final CommandSender sender) {
        final CommandSource source = new CommandSource((Essentials) plugin.getEss(), sender);
        source.sendTl("discordCommandLink", ((JDADiscordService) plugin.getJda()).getSettings().getDiscordUrl());
    }
}
