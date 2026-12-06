package com.earth2me.essentials;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PayCommandTest {
    private Essentials essentials;
    private PlayerMock sender;
    private PlayerMock target;

    @BeforeEach
    public void setUp() throws Exception {
        final ServerMock server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        sender = server.addPlayer("paySender");
        target = server.addPlayer("payTarget");
        target.setOp(false);
        essentials.getUser(sender);
        essentials.getUser(target);
        essentials.getUser(target).setAcceptingPay(true);
        essentials.getUser(sender).setMoney(new BigDecimal("100"));
        essentials.getUser(sender).setPromptingPayConfirm(false);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testTransfersMoneyToRecipient() throws Exception {
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("pay", essentials, sender, new String[] {"payTarget", "25"});
            assertEquals(new BigDecimal("75"), essentials.getUser(sender).getMoney());
            assertEquals(new BigDecimal("25"), essentials.getUser(target).getMoney());
        } finally {
            Essentials.TESTING = true;
        }
    }
}