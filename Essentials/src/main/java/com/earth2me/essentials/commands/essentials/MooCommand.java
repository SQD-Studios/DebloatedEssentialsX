package com.earth2me.essentials.commands.essentials;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.utils.RegistryUtil;
import net.strokkur.commands.Executes;
import org.bukkit.command.CommandSender;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class MooCommand {
    private static final Sound MOO_SOUND = RegistryUtil.valueOf(Sound.class, "COW_IDLE", "ENTITY_COW_MILK");
    private static final String[] CONSOLE_MOO = new String[] {"         (__)", "         (oo)", "   /------\\/", "  / |    ||", " *  /\\---/\\", "    ~~   ~~", "....\"Have you mooed today?\"..."};
    private static final String[] PLAYER_MOO = new String[] {"            (__)", "            (oo)", "   /------\\/", "  /  |      | |", " *  /\\---/\\", "    ~~    ~~", "....\"Have you mooed today?\"..."};

    private final Essentials ess;

    public MooCommand(final Essentials essentials) {
        ess = essentials;
    }

    @Executes
    public void run(final CommandSender commandSender) {
        final CommandSource sender = new CommandSource(ess, commandSender);
        if (sender.isPlayer()) {
            sender.getSender().sendMessage(PLAYER_MOO);
            final Player player = sender.getPlayer();
            player.playSound(player.getLocation(), MOO_SOUND, 1, 1.0f);
        } else {
            sender.getSender().sendMessage(CONSOLE_MOO);
        }
    }

    @Executes("moo")
    public void runServerWide(final CommandSender commandSender) {
        for (final String line : CONSOLE_MOO) {
            ess.getLogger().info(line);
        }
        for (final Player player : ess.getOnlinePlayers()) {
            player.sendMessage(PLAYER_MOO);
            player.playSound(player.getLocation(), MOO_SOUND, 1, 1.0f);
        }
    }
}
