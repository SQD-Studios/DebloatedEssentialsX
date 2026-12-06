package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.StringUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Command("powertoollist")
@Aliases({"epowertoollist", "ptlist", "eptlist"})
@Permission("essentials.powertoollist")
public class Commandpowertoollist {
    private final Essentials essentials;

    public Commandpowertoollist(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        essentials.recordCommand("powertoollist");
        final User user = essentials.getUser(player);
        if (!user.hasPowerTools()) {
            user.sendTl("noPowerTools");
            return;
        }
        final Map<String, List<String>> powertools = user.getAllPowertools();
        for (Map.Entry<String, List<String>> entry : powertools.entrySet()) {
            final String itemName = entry.getKey().toLowerCase(Locale.ENGLISH).replaceAll("_", " ");
            final List<String> commands = entry.getValue();
            user.sendTl("powerToolList", StringUtil.joinList(commands), itemName);
        }
    }
}
