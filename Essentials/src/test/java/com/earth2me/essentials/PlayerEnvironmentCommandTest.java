package com.earth2me.essentials;

import org.bukkit.WeatherType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class PlayerEnvironmentCommandTest {
    private Essentials essentials;
    private PlayerMock player;

    @BeforeEach
    public void setUp() {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        player = server.addPlayer("environmentUser");
        essentials.getUser(player);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testPlayerWeatherCanBeSetAndReset() throws Exception {
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("pweather", essentials, player, new String[] {"storm"});
            assertEquals(WeatherType.DOWNFALL, player.getPlayerWeather());

            StrokkCommandTestUtil.runCommand("pweather", essentials, player, new String[] {"reset"});
            assertNull(player.getPlayerWeather());
        } finally {
            Essentials.TESTING = true;
        }
    }

    @Test
    public void testPlayerTimeCanBeSetAndReset() throws Exception {
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("ptime", essentials, player, new String[] {"night"});
            assertEquals(14_000L, Math.floorMod(player.getPlayerTime(), 24_000L));

            StrokkCommandTestUtil.runCommand("ptime", essentials, player, new String[] {"reset"});
            assertEquals(0L, player.getPlayerTimeOffset());
        } finally {
            Essentials.TESTING = true;
        }
    }
}