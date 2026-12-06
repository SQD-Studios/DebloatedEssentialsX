package com.earth2me.essentials;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SpeedCommandTest {
    private Essentials essentials;
    private PlayerMock player;

    @BeforeEach
    public void setUp() {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        player = server.addPlayer("speedUser");
        essentials.getUser(player);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testWalkAndFlySpeedAliases() throws Exception {
        player.addAttachment(essentials, "essentials.speed.walk", true);
        player.addAttachment(essentials, "essentials.speed.fly", true);
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("walkspeed", essentials, player, new String[] {"0.5"});
            StrokkCommandTestUtil.runCommand("flyspeed", essentials, player, new String[] {"0.5"});
            assertEquals(0.1f, player.getWalkSpeed(), 0.0001f);
            assertEquals(0.05f, player.getFlySpeed(), 0.0001f);
        } finally {
            Essentials.TESTING = true;
        }
    }
}