package com.earth2me.essentials;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class SudoCommandTest {
    private Essentials essentials;
    private PlayerMock sender;
    private ServerMock server;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        sender = server.addPlayer("sudoSender");
        final PlayerMock target = server.addPlayer("sudoTarget");
        target.setOp(false);
        essentials.getUser(sender);
        essentials.getUser(target);
        target.addAttachment(essentials, "essentials.sudo.exempt", false);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testRunsCommandAsTargetPlayer() throws Exception {
        final int pendingTasks = server.getScheduler().getPendingTasks().size();
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("sudo", essentials, sender, new String[] {"sudoTarget", "probe value"});
            assertTrue(server.getScheduler().getPendingTasks().size() > pendingTasks);
        } finally {
            Essentials.TESTING = true;
        }
    }
}