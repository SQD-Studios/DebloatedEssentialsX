package com.earth2me.essentials;

import net.essentialsx.api.v2.services.mail.MailMessage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MailCommandTest {
    private Essentials essentials;
    private PlayerMock sender;
    private PlayerMock target;

    @BeforeEach
    public void setUp() {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        sender = server.addPlayer("mailSender");
        target = server.addPlayer("mailTarget");
        target.setOp(false);
        essentials.getUser(sender);
        essentials.getUser(target);
        sender.addAttachment(essentials, "essentials.mail.send", true);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testSendMailToPlayer() throws Exception {
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("mail", essentials, sender, new String[] {"send", "mailTarget", "Hello", "there"});
            final MailMessage message = essentials.getUser(target).getMailMessages().getFirst();
            assertEquals("Hello there", message.getMessage());
        } finally {
            Essentials.TESTING = true;
        }
    }
}