package net.essentialsx.discordlink.commands.bukkit;

import com.earth2me.essentials.User;
import net.essentialsx.api.v2.events.discordlink.DiscordLinkStatusChangeEvent;
import net.essentialsx.discordlink.EssentialsDiscordLink;
import net.essentialsx.discordlink.AccountLinkManager;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.entity.Player;

@Command("unlink")
@Aliases({"eunlink", "discordunlink", "ediscordunlink"})
@Permission("essentials.unlink")
public class Commandunlink {
    private final EssentialsDiscordLink plugin;

    public Commandunlink(final EssentialsDiscordLink plugin) {
        this.plugin = plugin;
    }

    @Executes
    void run(@Executor final Player player) {
        final User user = plugin.getEss().getUser(player);
        final AccountLinkManager manager = plugin.getLinkManager();
        if (!manager.removeAccount(user, DiscordLinkStatusChangeEvent.Cause.UNSYNC_PLAYER)) {
            user.sendTl("discordLinkNoAccount");
            return;
        }

        user.sendTl("discordLinkUnlinked");
    }
}
