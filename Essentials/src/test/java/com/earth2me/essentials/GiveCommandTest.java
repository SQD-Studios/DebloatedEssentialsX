package com.earth2me.essentials;

import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class GiveCommandTest {
    private Essentials essentials;
    private PlayerMock sender;
    private PlayerMock target;

    @BeforeEach
    public void setUp() {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        sender = server.addPlayer("giveSender");
        target = server.addPlayer("giveTarget");
        target.setOp(false);
        essentials.getUser(sender);
        essentials.getUser(target);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testGiveItemToTarget() throws Exception {
        sender.addAttachment(essentials, "essentials.itemspawn.exempt", true);
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("give", essentials, sender, new String[] {"giveTarget", "stone", "3"});
            assertTrue(target.getInventory().contains(Material.STONE, 3));
        } finally {
            Essentials.TESTING = true;
        }
    }
}