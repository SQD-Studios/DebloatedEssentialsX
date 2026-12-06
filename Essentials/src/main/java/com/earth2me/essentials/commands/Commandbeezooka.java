package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Mob;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.VersionUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

@Command("beezooka")
@Aliases({"ebeezooka", "beecannon", "ebeecannon"})
@Permission("essentials.beezooka")
public class Commandbeezooka {
    private final Essentials essentials;

    public Commandbeezooka(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        essentials.recordCommand("beezooka");
        final User user = essentials.getUser(player);

        try {
            final Entity bee = Mob.BEE.spawn(user.getWorld(), essentials.getServer(), user.getBase().getEyeLocation());
            bee.setVelocity(user.getBase().getEyeLocation().getDirection().multiply(2));

            essentials.scheduleSyncDelayedTask(() -> {
                final Location loc = bee.getLocation();
                bee.remove();
                loc.getWorld().createExplosion(loc, 0F);
            }, 20);
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "beezooka");
        }
    }

}
