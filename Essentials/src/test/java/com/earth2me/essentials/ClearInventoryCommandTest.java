package com.earth2me.essentials;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class ClearInventoryCommandTest {
    private Essentials essentials;
    private PlayerMock player;

    @BeforeEach
    public void setUp() {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        player = server.addPlayer("clearUser");
        essentials.getUser(player);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testClearOwnInventory() throws Exception {
        player.getInventory().addItem(new ItemStack(Material.STONE));
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("clearinventory", essentials, player, new String[0]);
            assertFalse(player.getInventory().contains(Material.STONE));
        } finally {
            Essentials.TESTING = true;
        }
    }
}