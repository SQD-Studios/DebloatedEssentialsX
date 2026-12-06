package net.ess3.provider.providers;

import net.ess3.provider.ContainerProvider;
import net.essentialsx.providers.ProviderData;
import org.bukkit.entity.Player;
import org.bukkit.inventory.MenuType;

@ProviderData(description = "Paper Container Provider")
public class PaperContainerProvider implements ContainerProvider {

    @Override
    public void openAnvil(Player player) {
        MenuType.ANVIL.create(player).open();
    }

    @Override
    public void openCartographyTable(Player player) {
        MenuType.CARTOGRAPHY_TABLE.create(player).open();
    }

    @Override
    public void openGrindstone(Player player) {
        MenuType.GRINDSTONE.create(player).open();
    }

    @Override
    public void openLoom(Player player) {
        MenuType.LOOM.create(player).open();
    }

    @Override
    public void openSmithingTable(Player player) {
        MenuType.SMITHING.create(player).open();
    }

    @Override
    public void openStonecutter(Player player) {
        MenuType.STONECUTTER.create(player).open();
    }
}
