package com.earth2me.essentials;

import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ItemCommandTest {
    private Essentials essentials;
    private PlayerMock player;

    @BeforeEach
    public void setUp() {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        player = server.addPlayer("itemUser");
        essentials.getUser(player);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testSpawnItemWithAmount() throws Exception {
        player.addAttachment(essentials, "essentials.itemspawn.exempt", true);
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("item", essentials, player, new String[] {"stone", "3"});
            assertTrue(player.getInventory().contains(Material.STONE, 3));
        } finally {
            Essentials.TESTING = true;
        }
    }
}