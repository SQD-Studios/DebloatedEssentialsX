package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.FloatUtil;
import com.google.common.collect.ImmutableMap;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("fireball")
@Aliases({"efireball", "fireentity", "efireentity", "fireskull", "efireskull"})
@Permission("essentials.fireball")
public class Commandfireball {

    public static final String FIREBALL_META_KEY = "ess_fireball_proj";

    private static final Map<String, Class<? extends Projectile>> types;

    private final Essentials essentials;

    static {
        final ImmutableMap.Builder<String, Class<? extends Projectile>> builder = ImmutableMap.<String, Class<? extends Projectile>>builder()
                .put("fireball", Fireball.class)
                .put("small", SmallFireball.class)
                .put("large", LargeFireball.class)
                .put("arrow", Arrow.class)
                .put("skull", WitherSkull.class)
                .put("egg", Egg.class)
                .put("snowball", Snowball.class)
                .put("expbottle", ThrownExpBottle.class);

        builder.put("dragon", DragonFireball.class)
                .put("splashpotion", SplashPotion.class)
                .put("lingeringpotion", LingeringPotion.class)
                .put("trident", Trident.class)
                .put("windcharge", WindCharge.class);

        types = builder.build();
    }

    public Commandfireball(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        fire(player, null, null, null);
    }

    @Executes
    void run(final @Executor Player player, @ProjectileSuggestions @StringArg(WORD) final String type) {
        fire(player, type, null, null);
    }

    @Executes
    void run(final @Executor Player player, @ProjectileSuggestions @StringArg(WORD) final String type, @SpeedSuggestions @StringArg(WORD) final String speed) {
        fire(player, type, speed, null);
    }

    @Executes
    void run(final @Executor Player player, @ProjectileSuggestions @StringArg(WORD) final String type, @SpeedSuggestions @StringArg(WORD) final String speed, final String ride) {
        fire(player, type, speed, ride);
    }

    private void fire(final Player player, final String requestedType, final String speedArgument, final String rideArgument) {
        essentials.recordCommand("fireball");
        final CommandSource sender = new CommandSource(essentials, player);
        final User user = essentials.getUser(player);
        final String type = requestedType != null && types.containsKey(requestedType) ? requestedType : "fireball";
        double speed = 2;
        final boolean ride = rideArgument != null && rideArgument.equalsIgnoreCase("ride") && user.isAuthorized("essentials.fireball.ride");

        if (speedArgument != null) {
            try {
                speed = FloatUtil.parseDouble(speedArgument);
                speed = Double.max(0, Double.min(speed, essentials.getSettings().getMaxProjectileSpeed()));
            } catch (final Exception ignored) {
            }
        }

        if (!user.isAuthorized("essentials.fireball." + type)) {
            essentials.showError(sender, new TranslatableException("noPerm", "essentials.fireball." + type), "fireball");
            return;
        }

        final Vector direction = user.getBase().getEyeLocation().getDirection().multiply(speed);
        final Projectile projectile = user.getWorld().spawn(user.getBase().getEyeLocation().add(direction.getX(), direction.getY(), direction.getZ()), types.get(type));
        projectile.setShooter(user.getBase());
        projectile.setVelocity(direction);
        projectile.setMetadata(FIREBALL_META_KEY, new FixedMetadataValue(essentials, true));

        if (ride) {
            projectile.addPassenger(user.getBase());
        }
    }

    @CustomSuggestion
    public @interface ProjectileSuggestions {
    }

    @ProjectileSuggestions
    public static CompletableFuture<Suggestions> suggestProjectiles(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        types.keySet().stream()
                .filter(type -> sender.hasPermission("essentials.fireball." + type))
                .forEach(builder::suggest);
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface SpeedSuggestions {
    }

    @SpeedSuggestions
    public static CompletableFuture<Suggestions> suggestSpeeds(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        builder.suggest("1").suggest("2").suggest("3").suggest("4").suggest("5");
        return builder.buildFuture();
    }
}
