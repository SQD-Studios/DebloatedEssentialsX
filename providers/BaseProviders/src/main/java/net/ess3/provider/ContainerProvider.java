package net.ess3.provider;

import net.essentialsx.providers.NullableProvider;
import org.bukkit.entity.Player;

@NullableProvider
public interface ContainerProvider extends Provider {

    void openAnvil(Player player);

    void openCartographyTable(Player player);

    void openGrindstone(Player player);

    void openLoom(Player player);

    void openSmithingTable(Player player);

    void openStonecutter(Player player);

}
