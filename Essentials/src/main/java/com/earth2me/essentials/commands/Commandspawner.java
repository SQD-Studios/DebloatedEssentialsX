package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Mob;
import com.earth2me.essentials.Trade;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.EnumUtil;
import com.earth2me.essentials.utils.LocationUtil;
import com.earth2me.essentials.utils.NumberUtil;
import com.earth2me.essentials.utils.StringUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import net.ess3.api.TranslatableException;
import net.ess3.provider.SpawnerBlockProvider;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.block.CreatureSpawner;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("spawner")
@Aliases({"changems", "echangems", "espawner", "mobspawner", "emobspawner"})
@Permission("essentials.spawner")
public class Commandspawner {
    private static final Material MOB_SPAWNER = EnumUtil.getMaterial("SPAWNER", "MOB_SPAWNER");
    private final Essentials essentials;

    public Commandspawner(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        execute(player, null, null);
    }

    @Executes
    void run(final @Executor Player player, @MobSuggestions @StringArg(WORD) final String mobName) {
        execute(player, mobName, null);
    }

    @Executes
    void run(final @Executor Player player, @MobSuggestions @StringArg(WORD) final String mobName, @StringArg(WORD) final String delayArgument) {
        execute(player, mobName, delayArgument);
    }

    private void execute(final Player player, final String mobName, final String delayArgument) {
        essentials.recordCommand("spawner");
        final User user = essentials.getUser(player);
        final CommandSource sender = user.getSource();
        try {
            if (mobName == null || mobName.length() < 2) {
                throw new NotEnoughArgumentsException(user.playerTl("mobsAvailable", StringUtil.joinList(Mob.getMobList())));
            }

            final Location target = LocationUtil.getTarget(user.getBase());
            if (target.getBlock().getType() != MOB_SPAWNER) {
                throw new TranslatableException("mobSpawnTarget");
            }

            final Mob mob = Mob.fromName(mobName);
            if (mob == null) {
                throw new TranslatableException("invalidMob");
            }

            if (essentials.getSettings().getProtectPreventSpawn(mob.getType().toString().toLowerCase(Locale.ENGLISH))) {
                throw new TranslatableException("disabledToSpawnMob");
            }
            if (!user.isAuthorized("essentials.spawner." + mob.name.toLowerCase(Locale.ENGLISH))) {
                throw new TranslatableException("noPermToSpawnMob");
            }

            int delay = 0;
            if (delayArgument != null && NumberUtil.isInt(delayArgument) && user.isAuthorized("essentials.spawner.delay")) {
                delay = Integer.parseInt(delayArgument);
            }
            final Trade charge = new Trade("spawner-" + mob.name.toLowerCase(Locale.ENGLISH), essentials);
            charge.isAffordableFor(user);
            try {
                final CreatureSpawner spawner = (CreatureSpawner) target.getBlock().getState();
                spawner.setSpawnedType(mob.getType());
                if (delay > 0) {
                    final SpawnerBlockProvider spawnerBlockProvider = essentials.provider(SpawnerBlockProvider.class);
                    spawnerBlockProvider.setMinSpawnDelay(spawner, 1);
                    spawnerBlockProvider.setMaxSpawnDelay(spawner, Integer.MAX_VALUE);
                    spawnerBlockProvider.setMinSpawnDelay(spawner, delay);
                    spawnerBlockProvider.setMaxSpawnDelay(spawner, delay);
                }
                spawner.setDelay(delay);
                spawner.update();
            } catch (final Throwable exception) {
                throw new TranslatableException(exception, "mobSpawnError");
            }
            charge.charge(user);
            user.sendTl("setSpawner", mob.name);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "spawner");
        }
    }

    @CustomSuggestion
    public @interface MobSuggestions {
    }

    @MobSuggestions
    public static CompletableFuture<Suggestions> suggestMobs(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        Mob.getMobList().forEach(builder::suggest);
        return builder.buildFuture();
    }
}
