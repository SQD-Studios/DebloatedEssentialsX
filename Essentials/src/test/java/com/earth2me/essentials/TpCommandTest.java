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

public class TpCommandTest {
    private Essentials essentials;
    private PlayerMock player;
    private Location requestedLocation;

    @BeforeEach
    public void setUp() {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        player = server.addPlayer("tpUser");
        essentials.getUser(player);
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
    public void testRelativePositionTeleport() throws Exception {
        player.addAttachment(essentials, "essentials.tp.position", true);
        final Location before = player.getLocation();
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("tp", essentials, player, new String[] {"~1", "~", "~2"});
            assertEquals(before.getX() + 1, requestedLocation.getX(), 0.1);
            assertEquals(before.getY(), requestedLocation.getY(), 0.1);
            assertEquals(before.getZ() + 2, requestedLocation.getZ(), 0.1);
        } finally {
            Essentials.TESTING = true;
        }
    }
}