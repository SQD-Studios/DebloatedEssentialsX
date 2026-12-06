package com.earth2me.essentials;

import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TimeCommandTest {
    private Essentials ess;
    private PlayerMock player;
    private ServerMock server;
    private World world;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
        Essentials.TESTING = true;
        ess = MockBukkit.load(Essentials.class);
        player = server.addPlayer("timeUser");
        ess.getUser(player);
        world = server.getWorlds().get(0);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testSetTimeAndDayNightAliases() throws Exception {
        player.addAttachment(ess, "essentials.time.set", true);
        player.addAttachment(ess, "essentials.time.world.all", true);
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("time", ess, player, new String[] {"set", "night"});
            assertEquals(14_000L, Math.floorMod(world.getTime(), 24_000L));

            StrokkCommandTestUtil.runCommand("day", ess, player, new String[0]);
            assertEquals(0L, Math.floorMod(world.getTime(), 24_000L));

            StrokkCommandTestUtil.runCommand("night", ess, player, new String[0]);
            assertEquals(14_000L, Math.floorMod(world.getTime(), 24_000L));
        } finally {
            Essentials.TESTING = true;
        }
    }
}
