package com.earth2me.essentials;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class RemoveCommandTest {
    private Essentials essentials;
    private PlayerMock player;
    private World world;

    @BeforeEach
    public void setUp() {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        player = server.addPlayer("removeUser");
        essentials.getUser(player);
        world = player.getWorld();
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testRemoveDrops() throws Exception {
        world.getChunkAt(player.getLocation());
        final Item item = world.dropItem(player.getLocation(), new ItemStack(Material.STONE));
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("remove", essentials, player, new String[] {"drops"});
            assertFalse(item.isValid());
        } finally {
            Essentials.TESTING = true;
        }
    }
}