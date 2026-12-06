package com.earth2me.essentials;

import org.bukkit.GameMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GamemodeCommandTest {
    private Essentials essentials;
    private PlayerMock player;

    @BeforeEach
    public void setUp() {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        player = server.addPlayer("gamemodeUser");
        essentials.getUser(player);
        player.addAttachment(essentials, "essentials.gamemode.all", true);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testModeShortcutsAndToggle() throws Exception {
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("creative", essentials, player, new String[0]);
            assertEquals(GameMode.CREATIVE, player.getGameMode());

            StrokkCommandTestUtil.runCommand("gmt", essentials, player, new String[0]);
            assertEquals(GameMode.ADVENTURE, player.getGameMode());

            StrokkCommandTestUtil.runCommand("survival", essentials, player, new String[0]);
            assertEquals(GameMode.SURVIVAL, player.getGameMode());
        } finally {
            Essentials.TESTING = true;
        }
    }
}