package com.earth2me.essentials;

import com.earth2me.essentials.api.Economy;
import com.earth2me.essentials.api.NoLoanPermittedException;
import com.earth2me.essentials.api.UserDoesNotExistException;
import net.ess3.api.MaxMoneyException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import java.io.File;

public class EconomyTest {
    private static final String NPCNAME = "npc1";
    private static final String PLAYERNAME = "testPlayer1";
    private static final String PLAYERNAME2 = "testPlayer2";
    private Essentials ess;
    private ServerMock server;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        Essentials.TESTING = true;
        ess = MockBukkit.load(Essentials.class);

        // Proactively create the userdata folder to prevent async task failures
        final File userdataFolder = new File(ess.getDataFolder(), "userdata");
        if (!userdataFolder.exists()) {
            userdataFolder.mkdirs();
        }

        server.addPlayer(PLAYERNAME);
        server.addPlayer(PLAYERNAME2);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    // only one big test, since we use static instances
    @Test
    public void testEconomy() {
        // test NPC
        Assertions.assertFalse(Economy.playerExists(NPCNAME), "NPC does not exists");
        Assertions.assertTrue(Economy.createNPC(NPCNAME), "Create NPC");
        Assertions.assertTrue(Economy.playerExists(NPCNAME), "NPC exists");
        Assertions.assertNotNull(ess.getOfflineUser(NPCNAME), "NPC can be accessed");
        try {
            Economy.removeNPC(NPCNAME);
        } catch (final UserDoesNotExistException ex) {
            Assertions.fail(ex.getMessage());
        }
        Assertions.assertFalse(Economy.playerExists(NPCNAME), "NPC can be removed");

        //test Math
        try {

            Assertions.assertTrue(Economy.playerExists(PLAYERNAME), "Player exists");
            Economy.resetBalance(PLAYERNAME);
            Assertions.assertEquals(0.0, Economy.getMoney(PLAYERNAME), 0, "Player has no money");
            Economy.add(PLAYERNAME, 10.0);
            Assertions.assertEquals(10.0, Economy.getMoney(PLAYERNAME), 0, "Add money");
            Economy.subtract(PLAYERNAME, 5.0);
            Assertions.assertEquals(5.0, Economy.getMoney(PLAYERNAME), 0, "Subtract money");
            Economy.multiply(PLAYERNAME, 2.0);
            Assertions.assertEquals(10.0, Economy.getMoney(PLAYERNAME), 0, "Multiply money");
            Economy.divide(PLAYERNAME, 2.0);
            Assertions.assertEquals(5.0, Economy.getMoney(PLAYERNAME), 0, "Divide money");
            Economy.setMoney(PLAYERNAME, 10.0);
            Assertions.assertEquals(10.0, Economy.getMoney(PLAYERNAME), 0, "Set money");
        } catch (final NoLoanPermittedException | UserDoesNotExistException | MaxMoneyException ex) {
            Assertions.fail(ex.getMessage());
        }

        //test Format
        Assertions.assertEquals("$1,000", Economy.format(1000.0), "Format $1,000");
        Assertions.assertEquals("$10", Economy.format(10.0), "Format $10");
        Assertions.assertEquals("$10.10", Economy.format(10.10), "Format $10.10");
        Assertions.assertEquals("$10.10", Economy.format(10.1000001), "Format $10.10");
        Assertions.assertEquals("$10.10", Economy.format(10.1099999), "Format $10.10");

        //test Exceptions
        try {
            Assertions.assertTrue(Economy.playerExists(PLAYERNAME), "Player exists");
            Economy.resetBalance(PLAYERNAME);
            Assertions.assertEquals(0.0, Economy.getMoney(PLAYERNAME), 0, "Reset balance");
            Economy.subtract(PLAYERNAME, 5.0);
            Assertions.fail("Did not throw exception");
        } catch (final NoLoanPermittedException | MaxMoneyException ignored) {
        } catch (final UserDoesNotExistException ex) {
            Assertions.fail(ex.getMessage());
        }

        try {
            Economy.resetBalance("UnknownPlayer");
            Assertions.fail("Did not throw exception");
        } catch (final NoLoanPermittedException | MaxMoneyException ex) {
            Assertions.fail(ex.getMessage());
        } catch (final UserDoesNotExistException ignored) {
        }
    }

    @Test
    public void testNegativePayCommand() throws Exception {
        final User user1 = ess.getUser(PLAYERNAME);
        final User user2 = ess.getUser(PLAYERNAME2);
        Essentials.TESTING = false;
        try {
            StrokkCommandTestUtil.runCommand("pay", ess, user1.getBase(), new String[] {PLAYERNAME2, "-123"});
            Assertions.assertEquals(0, user1.getMoney().compareTo(java.math.BigDecimal.ZERO));
            Assertions.assertEquals(0, user2.getMoney().compareTo(java.math.BigDecimal.ZERO));
        } finally {
            Essentials.TESTING = true;
        }
    }
}
