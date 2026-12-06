package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Mob;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.RegistryUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.entity.Cat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Ocelot;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;

import java.util.Random;

// This command is not documented on the wiki #EasterEgg
@Command("kittycannon")
@Aliases({"ekittycannon"})
@Permission("essentials.kittycannon")
public class Commandkittycannon {
    private static final Random random = new Random();
    private final Essentials essentials;

    public Commandkittycannon(final Essentials essentials) {
        this.essentials = essentials;
    }

    private static Ocelot spawnOcelot(final Server server, final User user) throws Mob.MobException {
        final Ocelot ocelot = (Ocelot) Mob.OCELOT.spawn(user.getWorld(), server, user.getBase().getEyeLocation());
        //noinspection deprecation
        final Object[] values = RegistryUtil.values(Ocelot.Type.class);

        final int i = random.nextInt(values.length);
        //noinspection deprecation
        ocelot.setCatType((Ocelot.Type) values[i]);
        ((Tameable) ocelot).setTamed(true);
        ocelot.setBaby();
        ocelot.setVelocity(user.getBase().getEyeLocation().getDirection().multiply(2));
        return ocelot;
    }

    private static Entity spawnCat(final Server server, final User user) throws Mob.MobException {
        final Cat cat = (Cat) Mob.CAT.spawn(user.getWorld(), server, user.getBase().getEyeLocation());
        final Object[] values = RegistryUtil.values(Cat.Type.class);

        final int i = random.nextInt(values.length);
        cat.setCatType((Cat.Type) values[i]);
        cat.setTamed(true);
        cat.setBaby();
        cat.setVelocity(user.getBase().getEyeLocation().getDirection().multiply(2));
        return cat;
    }

    @Executes
    void run(final @Executor Player player) {
        essentials.recordCommand("kittycannon");
        final User user = essentials.getUser(player);
        try {
            final Entity ocelot = Mob.CAT.getType() == null ? spawnOcelot(essentials.getServer(), user) : spawnCat(essentials.getServer(), user);
            essentials.scheduleSyncDelayedTask(() -> {
                final Location loc = ocelot.getLocation();
                ocelot.remove();
                loc.getWorld().createExplosion(loc, 0F);
            }, 20);
        } catch (final Exception exception) {
            essentials.showError(user.getSource(), exception, "kittycannon");
        }

    }
}
