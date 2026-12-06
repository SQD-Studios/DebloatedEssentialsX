package com.earth2me.essentials;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MuteCommandTest {
    private Essentials essentials;
    private PlayerMock sender;
    private PlayerMock target;

    @BeforeEach
    public void setUp() {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        sender = server.addPlayer("muteSender");
        target = server.addPlayer("muteTarget");
        target.setOp(false);
        essentials.getUser(sender);
        essentials.getUser(target);
        target.addAttachment(essentials, "essentials.mute.exempt", false);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testMuteAndUnmuteRoots() throws Exception {
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("mute", essentials, sender, new String[] {"muteTarget"});
            assertTrue(essentials.getUser(target).getMuted());

            StrokkCommandTestUtil.runCommand("unmute", essentials, sender, new String[] {"muteTarget"});
            assertFalse(essentials.getUser(target).getMuted());
        } finally {
            Essentials.TESTING = true;
        }
    }
}