package com.earth2me.essentials;

import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SpawnMobCommandTest {
    private Essentials essentials;
    private ServerMock server;
    private PlayerMock target;
    private World world;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        target = server.addPlayer("spawnTarget");
        target.setOp(false);
        essentials.getUser(target);
        world = target.getWorld();
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testInvalidMobIsRejectedWithoutSpawning() throws Exception {
        final int entitiesBefore = world.getEntities().size();
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("spawnmob", essentials, server.getConsoleSender(), new String[] {"not-a-mob", "1", "spawnTarget"});
            assertEquals(entitiesBefore, world.getEntities().size());
        } finally {
            Essentials.TESTING = true;
        }
    }
}