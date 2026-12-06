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

public class HomeCommandTest {
    private Essentials essentials;
    private PlayerMock player;
    private Location requestedLocation;

    @BeforeEach
    public void setUp() throws Exception {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        player = server.addPlayer("homeUser");
        essentials.getUser(player).setHome("main", new Location(player.getWorld(), 21, 70, 19));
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
    public void testNamedHomeUsesSavedLocation() throws Exception {
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("home", essentials, player, new String[] {"main"});
            assertEquals(21, requestedLocation.getX(), 0.1);
            assertEquals(70, requestedLocation.getY(), 0.1);
            assertEquals(19, requestedLocation.getZ(), 0.1);
        } finally {
            Essentials.TESTING = true;
        }
    }
}