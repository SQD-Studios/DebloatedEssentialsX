package net.essentialsx.discordlink.commands.bukkit;

import com.earth2me.essentials.User;
import net.essentialsx.discordlink.EssentialsDiscordLink;
import net.essentialsx.discordlink.AccountLinkManager;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.entity.Player;

@Command("link")
@Aliases({"elink", "discordlink", "ediscordlink"})
@Permission("essentials.link")
public class Commandlink {
    private final EssentialsDiscordLink plugin;

    public Commandlink(final EssentialsDiscordLink plugin) {
        this.plugin = plugin;
    }

    @Executes
    void run(@Executor final Player player) {
        final User user = plugin.getEss().getUser(player);
        final AccountLinkManager manager = plugin.getLinkManager();
        if (manager.isLinked(user.getUUID())) {
            user.sendTl("discordLinkLinkedAlready");
            return;
        }

        try {
            final String code = manager.createCode(user.getBase().getUniqueId());
            user.sendTl("discordLinkLinked", "/link " + code);
        } catch (final IllegalArgumentException e) {
            user.sendTl("discordLinkPending", "/link " + e.getMessage());
        }
    }
}
