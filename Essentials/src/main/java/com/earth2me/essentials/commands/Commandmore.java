package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.NumberUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import net.ess3.api.TranslatableException;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("more")
@Aliases("emore")
@Permission("essentials.more")
public class Commandmore {
    private final Essentials essentials;

    public Commandmore(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        execute(player, null);
    }

    @Executes
    void runWithAmount(final @Executor Player player, @StringArg(WORD) final String amount) {
        execute(player, amount);
    }

    private void execute(final Player player, final String amount) {
        essentials.recordCommand("more");
        final User user = essentials.getUser(player);
        try {
            final ItemStack stack = user.getItemInHand();
            if (stack == null || stack.getType() == Material.AIR) {
                throw new TranslatableException("cantSpawnItem", "Air");
            }

            final boolean canOversized = user.isAuthorized("essentials.oversizedstacks");
            if (stack.getAmount() >= (canOversized ? essentials.getSettings().getOversizedStackSize() : stack.getMaxStackSize())) {
                throw new TranslatableException("fullStack");
            }

            final String itemname = stack.getType().toString().toLowerCase(Locale.ENGLISH).replace("_", "");
            if (!user.canSpawnItem(stack.getType())) {
                throw new TranslatableException("cantSpawnItem", itemname);
            }

            int newStackSize = stack.getAmount();
            if (amount != null) {
                if (!NumberUtil.isPositiveInt(amount)) {
                    throw new TranslatableException("nonZeroPosNumber");
                }
                final int cap = canOversized ? essentials.getSettings().getOversizedStackSize() : stack.getMaxStackSize();
                final long newSizeLong = (long) stack.getAmount() + Integer.parseInt(amount);
                if (newSizeLong > cap) {
                    user.sendTl(canOversized ? "fullStackDefaultOversize" : "fullStackDefault", cap);
                    newStackSize = cap;
                } else {
                    newStackSize = (int) newSizeLong;
                }
            } else if (canOversized) {
                newStackSize = essentials.getSettings().getOversizedStackSize();
            } else {
                newStackSize = stack.getMaxStackSize();
            }
            stack.setAmount(newStackSize);
            user.getBase().updateInventory();
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "more");
        }
    }
}
