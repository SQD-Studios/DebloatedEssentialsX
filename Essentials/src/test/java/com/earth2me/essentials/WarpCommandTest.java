package com.earth2me.essentials;

import net.ess3.api.events.teleport.PreTeleportEvent;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WarpCommandTest {
    private Essentials essentials;
    private PlayerMock player;
    private Location requestedLocation;

    @BeforeEach
    public void setUp() throws Exception {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        player = server.addPlayer("warpUser");
        essentials.getUser(player);
        essentials.getWarps().setWarp("test", new Location(player.getWorld(), 20, 70, 20));
        server.getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onPreTeleport(final PreTeleportEvent event) {
                requestedLocation = event.getTarget().getLocation();
            }
        }, essentials);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testWarpUsesConfiguredTarget() throws Exception {
        player.addAttachment(essentials, "essentials.warps.test", true);
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("warp", essentials, player, new String[] {"test"});
            assertEquals(20, requestedLocation.getX(), 0.1);
            assertEquals(70, requestedLocation.getY(), 0.1);
            assertEquals(20, requestedLocation.getZ(), 0.1);
        } finally {
            Essentials.TESTING = true;
        }
    }
}