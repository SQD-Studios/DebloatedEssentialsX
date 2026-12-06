package com.earth2me.essentials;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EcoCommandTest {
    private Essentials essentials;
    private ServerMock server;
    private PlayerMock target;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
        Essentials.TESTING = true;
        essentials = MockBukkit.load(Essentials.class);
        target = server.addPlayer("ecoTarget");
        target.setOp(false);
        essentials.getUser(target);
    }

    @AfterEach
    public void tearDown() {
        Essentials.TESTING = true;
        MockBukkit.unmock();
    }

    @Test
    public void testConsoleCanSetPlayerBalance() throws Exception {
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("eco", essentials, server.getConsoleSender(), new String[] {"set", "ecoTarget", "25"});
            assertEquals(new BigDecimal("25"), essentials.getUser(target).getMoney());
        } finally {
            Essentials.TESTING = true;
        }
    }
}