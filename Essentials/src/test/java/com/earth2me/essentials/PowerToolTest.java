package com.earth2me.essentials;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PowerToolTest {
    private Essentials ess;
    private PlayerMock player;
    private ServerMock server;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
        Essentials.TESTING = true;
        ess = MockBukkit.load(Essentials.class);
        player = server.addPlayer("powerToolUser");
        ess.getUser(player);
        player.getInventory().setItemInMainHand(new ItemStack(Material.DIAMOND_SWORD));
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    private void runPlayerCommand(final String... arguments) throws Exception {
        StrokkCommandTestUtil.runCommand("powertool", ess, player, arguments);
    }

    @Test
    public void testPlayerPowerToolOperations() throws Exception {
        final User user = ess.getUser(player);
        final ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);

        runPlayerCommand("say hello");
        assertEquals(List.of("say hello"), user.getPowertool(sword));
        assertTrue(user.arePowerToolsEnabled());

        player.addAttachment(ess, "essentials.powertool.append", true);
        assertTrue(player.hasPermission("essentials.powertool.append"));
        Essentials.TESTING = false;
        try {
            runPlayerCommand("a:home");
        } finally {
            Essentials.TESTING = true;
        }
        assertEquals(List.of("say hello", "home"), user.getPowertool(sword));

        runPlayerCommand("r:say hello");
        assertEquals(List.of("home"), user.getPowertool(sword));

        runPlayerCommand();
        assertNull(user.getPowertool(sword));

        user.setPowertool(new ItemStack(Material.STICK), List.of("help"));
        runPlayerCommand("d:");
        assertFalse(user.hasPowerTools());
    }

    @Test
    public void testConsoleCanAssignPowerToolToTarget() throws Exception {
        final User user = ess.getUser(player);
        final ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);

        StrokkCommandTestUtil.runCommand("powertool", ess, server.getConsoleSender(), new String[] {player.getName(), "diamond_sword", "say hello"});

        assertEquals(List.of("say hello"), user.getPowertool(sword));
        assertTrue(user.arePowerToolsEnabled());
    }
}
