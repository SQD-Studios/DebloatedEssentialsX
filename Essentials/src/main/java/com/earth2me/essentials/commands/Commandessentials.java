package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.commands.essentials.CleanupCommand;
import com.earth2me.essentials.commands.essentials.CommandMapCommand;
import com.earth2me.essentials.commands.essentials.DebugCommand;
import com.earth2me.essentials.commands.essentials.DumpCommand;
import com.earth2me.essentials.commands.essentials.HomesCommand;
import com.earth2me.essentials.commands.essentials.ItemTestCommand;
import com.earth2me.essentials.commands.essentials.MooCommand;
import com.earth2me.essentials.commands.essentials.NyanCommand;
import com.earth2me.essentials.commands.essentials.ReloadCommand;
import com.earth2me.essentials.commands.essentials.UsermapCommand;
import com.earth2me.essentials.commands.essentials.VersionCommand;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.Subcommand;
import org.bukkit.command.CommandSender;

@Command("essentials")
@Aliases({"eessentials", "ess", "eess", "essversion"})
public class Commandessentials {
    private final Essentials ess;

    @Subcommand("version")
    final VersionCommand version;

    @Subcommand("ver")
    final VersionCommand versionAlias;

    @Subcommand("debug")
    final DebugCommand debug;

    @Subcommand("verbose")
    final DebugCommand verbose;

    @Subcommand("cmd")
    final CommandMapCommand commandMap;

    @Subcommand("commands")
    final CommandMapCommand commandMapAlias;

    @Subcommand("dump")
    final DumpCommand dump;

    @Subcommand("reload")
    final ReloadCommand reload;

    @Subcommand("cleanup")
    final CleanupCommand cleanup;

    @Subcommand("homes")
    final HomesCommand homes;

    @Subcommand("usermap")
    final UsermapCommand usermap;

    @Subcommand("itemtest")
    final ItemTestCommand itemtest;

    @Subcommand("nyan")
    final NyanCommand nyan;

    @Subcommand("nya")
    final NyanCommand nyanAlias;

    @Subcommand("moo")
    final MooCommand moo;

    public Commandessentials(final Essentials essentials) {
        ess = essentials;
        version = new VersionCommand(essentials);
        versionAlias = new VersionCommand(essentials);
        debug = new DebugCommand(essentials);
        verbose = new DebugCommand(essentials);
        commandMap = new CommandMapCommand(essentials);
        commandMapAlias = new CommandMapCommand(essentials);
        dump = new DumpCommand(essentials);
        reload = new ReloadCommand(essentials);
        cleanup = new CleanupCommand(essentials);
        homes = new HomesCommand(essentials);
        usermap = new UsermapCommand(essentials);
        itemtest = new ItemTestCommand(essentials);
        nyan = new NyanCommand(essentials);
        nyanAlias = new NyanCommand(essentials);
        moo = new MooCommand(essentials);
    }

    @Executes
    void run(final CommandSender sender) {
        ess.showError(new CommandSource(ess, sender), new NotEnoughArgumentsException(), "essentials");
    }
}
