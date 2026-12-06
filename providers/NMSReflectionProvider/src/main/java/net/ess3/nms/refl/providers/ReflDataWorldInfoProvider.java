package net.ess3.nms.refl.providers;

import net.ess3.provider.WorldInfoProvider;
import net.essentialsx.providers.ProviderData;
import net.essentialsx.providers.ProviderTest;
import org.bukkit.World;

@ProviderData(description = "Reflection World Info Provider", weight = 1)
public class ReflDataWorldInfoProvider implements WorldInfoProvider {
    @Override
    public int getMaxHeight(World world) {
        // Method has existed since Beta 1.7 (yes, *beta*) (Chamogelastos: xD)
        return world.getMaxHeight();
    }

    @Override
    public int getLogicalHeight(World world) {
        return world.getLogicalHeight();
    }

    @Override
    public int getMinHeight(World world) {
        return world.getMinHeight();
    }

    @ProviderTest
    public static boolean test() {
        // TODO: THIS IS INCORRECT
        return false;
    }
}
