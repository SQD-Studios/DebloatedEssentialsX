package com.earth2me.essentials.commands;

import com.earth2me.essentials.Backup;
import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

@Command("backup")
@Aliases("ebackup")
@Permission("essentials.backup")
public class Commandbackup {
    private final Essentials essentials;

    public Commandbackup(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        essentials.recordCommand("backup");
        final Backup backup = essentials.getBackup();
        if (backup == null) {
            new CommandSource(essentials, sender).sendTl("backupDisabled");
            return;
        }
        final String command = essentials.getSettings().getBackupCommand();
        if (command == null || "".equals(command) || "save-all".equalsIgnoreCase(command)) {
            new CommandSource(essentials, sender).sendTl("backupDisabled");
            return;
        }
        backup.run();
        new CommandSource(essentials, sender).sendTl("backupStarted");
    }
}
