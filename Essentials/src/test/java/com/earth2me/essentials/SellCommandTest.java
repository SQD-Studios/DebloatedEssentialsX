package com.earth2me.essentials;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SellCommandTest {
    private Essentials essentials;
    private PlayerMock player;

    @BeforeEach
    public void setUp() {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        player = server.addPlayer("sellUser");
        essentials.getUser(player);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testSellHandCreditsConfiguredWorth() throws Exception {
        player.addAttachment(essentials, "essentials.sell.hand", true);
        player.getInventory().setItemInMainHand(new ItemStack(Material.STONE_SWORD));
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("sell", essentials, player, new String[] {"hand"});
            assertFalse(player.getInventory().contains(Material.STONE_SWORD));
            assertTrue(essentials.getUser(player).getMoney().compareTo(BigDecimal.ZERO) > 0);
        } finally {
            Essentials.TESTING = true;
        }
    }
}