package com.earth2me.essentials;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class ToggleJailCommandTest {
    private Essentials essentials;
    private PlayerMock sender;
    private PlayerMock target;

    @BeforeEach
    public void setUp() {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        sender = server.addPlayer("jailSender");
        target = server.addPlayer("jailTarget");
        target.setOp(false);
        essentials.getUser(sender);
        essentials.getUser(target).setJailed(true);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testUnjailAliasReleasesPlayer() throws Exception {
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("togglejail", essentials, sender, new String[] {"jailTarget"});
            assertFalse(essentials.getUser(target).isJailed());
        } finally {
            Essentials.TESTING = true;
        }
    }
}