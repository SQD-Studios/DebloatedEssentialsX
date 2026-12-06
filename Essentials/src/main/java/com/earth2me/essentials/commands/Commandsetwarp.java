package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.api.IWarps;
import com.earth2me.essentials.utils.NumberUtil;
import com.earth2me.essentials.utils.StringUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import net.ess3.api.TranslatableException;
import net.essentialsx.api.v2.events.WarpModifyEvent;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("setwarp")
@Aliases({"createwarp", "ecreatewarp", "esetwarp"})
@Permission("essentials.setwarp")
public class Commandsetwarp {
    private final Essentials essentials;

    public Commandsetwarp(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player, @StringArg(WORD) final String warpName) {
        essentials.recordCommand("setwarp");
        final User user = essentials.getUser(player);
        try {
            if (NumberUtil.isInt(warpName) || warpName.isEmpty() || StringUtil.isReservedFileName(warpName)) {
                throw new TranslatableException("invalidWarpName");
            }

            final IWarps warps = essentials.getWarps();
            final Location currentLocation = user.getLocation();
            Location existingLocation = null;
            try {
                existingLocation = warps.getWarp(warpName);
            } catch (final WarpNotFoundException ignored) {
            }

            final WarpModifyEvent.WarpModifyCause cause = existingLocation == null
                    ? WarpModifyEvent.WarpModifyCause.CREATE : WarpModifyEvent.WarpModifyCause.UPDATE;
            if (existingLocation != null && !user.isAuthorized("essentials.warp.overwrite." + StringUtil.safeString(warpName))) {
                throw new TranslatableException("warpOverwrite");
            }

            final WarpModifyEvent event = new WarpModifyEvent(user, warpName, existingLocation, currentLocation, cause);
            essentials.getServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                return;
            }
            warps.setWarp(user, warpName, currentLocation);
            user.sendTl("warpSet", warpName);
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "setwarp");
        }
    }
}
