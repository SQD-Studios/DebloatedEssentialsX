package com.earth2me.essentials;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class NickCommandTest {
    private Essentials essentials;
    private PlayerMock player;

    @BeforeEach
    public void setUp() {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        player = server.addPlayer("nickUser");
        essentials.getUser(player);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testSetAndClearOwnNickname() throws Exception {
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("nick", essentials, player, new String[] {"CoolName"});
            assertEquals("CoolName", essentials.getUser(player).getNickname());

            StrokkCommandTestUtil.runCommand("nick", essentials, player, new String[] {"off"});
            assertNull(essentials.getUser(player).getNickname());
        } finally {
            Essentials.TESTING = true;
        }
    }
}