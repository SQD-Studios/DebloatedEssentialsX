package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import net.ess3.provider.DamageEventProvider;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;

@Command("suicide")
@Aliases({"esuicide"})
@Permission("essentials.suicide")
public class Commandsuicide {
    private final Essentials essentials;

    public Commandsuicide(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender, @Executor final Player player) {
        essentials.recordCommand("suicide");
        final DamageEventProvider provider = essentials.provider(DamageEventProvider.class);

        final EntityDamageEvent ede = provider.callDamageEvent(player, EntityDamageEvent.DamageCause.SUICIDE, Float.MAX_VALUE);
        ede.getEntity().setLastDamageCause(ede);
        final com.earth2me.essentials.User user = essentials.getUser(player);
        player.setHealth(0);
        user.sendTl("suicideMessage");
        user.setDisplayNick();
        essentials.broadcastTl(user, "suicideSuccess", new Object[]{user.getDisplayName()});
    }
}
