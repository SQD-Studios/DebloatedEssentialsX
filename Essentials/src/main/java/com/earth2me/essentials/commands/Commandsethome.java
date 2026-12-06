package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.LocationUtil;
import com.earth2me.essentials.utils.NumberUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import net.ess3.api.TranslatableException;
import net.essentialsx.api.v2.events.HomeModifyEvent;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.concurrent.TimeUnit;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("sethome")
@Aliases({"esethome", "createhome", "ecreatehome"})
@Permission("essentials.sethome")
public class Commandsethome {
    private final Essentials essentials;

    public Commandsethome(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void setDefaultHome(final @Executor Player player) {
        essentials.recordCommand("sethome");
        executeSetHome(player, null, null);
    }

    @Executes
    void setNamedHome(final @Executor Player player, @StringArg(WORD) final String firstArgument) {
        essentials.recordCommand("sethome");
        executeSetHome(player, firstArgument, null);
    }

    @Executes
    void setOtherHome(final @Executor Player player, @StringArg(WORD) final String playerName, @StringArg(WORD) final String homeName) {
        essentials.recordCommand("sethome");
        executeSetHome(player, playerName, homeName);
    }

    private void executeSetHome(final Player player, final String firstArgument, final String secondArgument) {
        final User user = essentials.getUser(player);
        final CommandSource sender = new CommandSource(essentials, player);
        try {
            User usersHome = user;
            String name = "home";

            String first = firstArgument;
            String second = secondArgument;
            if (first != null) {
                //Allowing both formats /sethome khobbits house | /sethome khobbits:house
                final String[] nameParts = first.split(":");
                if (nameParts[0].length() != first.length()) {
                    first = nameParts[0];
                    second = nameParts.length > 1 ? nameParts[1] : "";
                }

                if (second == null) {
                    name = first.toLowerCase(Locale.ENGLISH);
                } else {
                    name = second.toLowerCase(Locale.ENGLISH);
                    if (user.isAuthorized("essentials.sethome.others")) {
                        usersHome = essentials.matchUser(essentials.getServer(), user, first, true, true);
                        if (usersHome == null) {
                            throw new PlayerNotFoundException();
                        }
                    }
                }
            }

            if (checkHomeLimit(user, usersHome, name)) {
                name = "home";
            }
            if ("bed".equals(name) || NumberUtil.isInt(name)) {
                throw new TranslatableException("invalidHomeName");
            }

            final Location location = user.getLocation();
            if ((!essentials.getSettings().isTeleportSafetyEnabled() || !essentials.getSettings().isForceDisableTeleportSafety()) && LocationUtil.isBlockUnsafeForUser(essentials, usersHome, location.getWorld(), location.getBlockX(), location.getBlockY(), location.getBlockZ())) {
                throw new TranslatableException("unsafeTeleportDestination", location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
            }

            if (essentials.getSettings().isConfirmHomeOverwrite() && usersHome.hasHome(name) && (!name.equals(usersHome.getLastHomeConfirmation()) || name.equals(usersHome.getLastHomeConfirmation()) && System.currentTimeMillis() - usersHome.getLastHomeConfirmationTimestamp() > TimeUnit.MINUTES.toMillis(2))) {
                usersHome.setLastHomeConfirmation(name);
                usersHome.setLastHomeConfirmationTimestamp();
                user.sendTl("homeConfirmation", name);
                return;
            }

            final Location prevHomeLoc = usersHome.getHome(name);

            final HomeModifyEvent event;
            if (prevHomeLoc == null) {
                event = new HomeModifyEvent(user, usersHome, name, location, true);
            } else {
                event = new HomeModifyEvent(user, usersHome, name, prevHomeLoc, location);
            }

            essentials.getServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                if (essentials.getSettings().isDebug()) {
                    essentials.getLogger().info("HomeModifyEvent canceled for /sethome execution by " + user.getDisplayName());
                }
                return;
            }

            usersHome.setHome(name, location);
            user.sendTl("homeSet", location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ(), name);
            usersHome.setLastHomeConfirmation(null);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "sethome");
        }
    }

    private boolean checkHomeLimit(final User user, final User usersHome, final String name) throws Exception {
        if (!user.isAuthorized("essentials.sethome.multiple.unlimited")) {
            final int limit = essentials.getSettings().getHomeLimit(user);
            if (usersHome.getHomes().size() >= limit) {
                if (usersHome.getHomes().contains(name)) {
                    return false;
                }
                throw new TranslatableException("maxHomes", essentials.getSettings().getHomeLimit(user));
            }
            return limit == 1;
        }
        return false;
    }
}
