package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.MetaItemStack;
import com.earth2me.essentials.MobCompat;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.MaterialUtil;
import com.earth2me.essentials.utils.NumberUtil;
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
import org.bukkit.DyeColor;
import org.bukkit.FireworkEffect;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("firework")
@Aliases("efirework")
public class Commandfirework {
    private final Essentials essentials;

    public Commandfirework(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @FireworkSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender sender, final String arguments) {
        final CommandSource source = new CommandSource(essentials, sender);
        essentials.recordCommand("firework");
        try {
            if (!(sender instanceof Player)) {
                throw new TranslatableException("onlyPlayers");
            }
            final User user = essentials.getUser((Player) sender);
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            if (args.length == 0) {
                throw new NotEnoughArgumentsException();
            }

            final ItemStack stack = user.getItemInHand();
            if (!MaterialUtil.isFirework(stack.getType())) {
                throw new TranslatableException("holdFirework");
            }

            if (args[0].equalsIgnoreCase("clear")) {
                final FireworkMeta meta = (FireworkMeta) stack.getItemMeta();
                meta.clearEffects();
                stack.setItemMeta(meta);
                user.sendTl("fireworkEffectsCleared");
            } else if (args.length > 1 && (args[0].equalsIgnoreCase("power") || args[0].equalsIgnoreCase("p"))) {
                final FireworkMeta meta = (FireworkMeta) stack.getItemMeta();
                try {
                    final int power = Integer.parseInt(args[1]);
                    meta.setPower(power > 3 ? 4 : power);
                } catch (final NumberFormatException exception) {
                    throw new TranslatableException("invalidFireworkFormat", args[1], args[0]);
                }
                stack.setItemMeta(meta);
            } else if ((args[0].equalsIgnoreCase("fire") || args[0].equalsIgnoreCase("f")) && user.isAuthorized("essentials.firework.fire")) {
                int amount = 1;
                boolean direction = false;
                if (args.length > 1) {
                    if (NumberUtil.isInt(args[1])) {
                        final int serverLimit = essentials.getSettings().getSpawnMobLimit();
                        amount = Integer.parseInt(args[1]);
                        if (amount > serverLimit) {
                            amount = serverLimit;
                            user.sendTl("mobSpawnLimit");
                        }
                    } else {
                        direction = true;
                    }
                }
                for (int i = 0; i < amount; i++) {
                    final Firework firework = (Firework) user.getWorld().spawnEntity(user.getLocation(), MobCompat.FIREWORK_ROCKET);
                    final FireworkMeta meta = (FireworkMeta) stack.getItemMeta();
                    if (direction) {
                        final Vector vector = user.getBase().getEyeLocation().getDirection().multiply(0.070);
                        if (meta.getPower() > 1) {
                            meta.setPower(1);
                        }
                        firework.setVelocity(vector);
                    }
                    firework.setFireworkMeta(meta);
                }
            } else {
                final MetaItemStack metaStack = new MetaItemStack(stack);
                for (final String argument : args) {
                    try {
                        metaStack.addFireworkMeta(user.getSource(), true, argument, essentials);
                    } catch (final Exception exception) {
                        user.sendTl("fireworkSyntax");
                        throw exception;
                    }
                }

                if (metaStack.isValidFirework()) {
                    final FireworkMeta meta = (FireworkMeta) metaStack.getItemStack().getItemMeta();
                    final FireworkEffect effect = metaStack.getFireworkBuilder().build();
                    if (meta.getEffects().size() > 0 && !user.isAuthorized("essentials.firework.multiple")) {
                        throw new TranslatableException("multipleCharges");
                    }
                    meta.addEffect(effect);
                    stack.setItemMeta(meta);
                } else {
                    user.sendTl("fireworkSyntax");
                    throw new TranslatableException("fireworkColor");
                }
            }
        } catch (final Exception exception) {
            essentials.showError(source, exception, "firework");
        }
    }

    @CustomSuggestion
    public @interface FireworkSuggestions {
    }

    @FireworkSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final String input = context.getInput().substring(builder.getStart());
        final String[] args = input.split("\\s+", -1);
        final String current = args[args.length - 1];
        final SuggestionsBuilder suggestions = builder.createOffset(builder.getStart() + input.length() - current.length());

        if (args.length == 1) {
            if (current.startsWith("color:")) {
                suggestColors(suggestions, current.substring("color:".length()), "color:");
            } else {
                suggestions.suggest("clear").suggest("power").suggest("color:");
                final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
                if (essentials != null && new CommandSource(essentials, context.getSource().getSender()).isAuthorized("essentials.firework.fire")) {
                    suggestions.suggest("fire");
                }
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("power")) {
            suggestions.suggest("1").suggest("2").suggest("3").suggest("4");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("fire")) {
            suggestions.suggest("1");
        } else if (args.length == 2 && args[0].startsWith("color:")) {
            if (!current.startsWith("fade:")) {
                suggestions.suggest("fade:");
            } else {
                suggestColors(suggestions, current.substring("fade:".length()), "fade:");
            }
        } else if (args.length == 3 && args[0].startsWith("color:")) {
            suggestions.suggest("shape:star").suggest("shape:ball").suggest("shape:large").suggest("shape:creeper").suggest("shape:burst");
        } else if (args.length == 4 && args[0].startsWith("color:")) {
            suggestions.suggest("effect:trail").suggest("effect:twinkle").suggest("effect:trail,twinkle").suggest("effect:twinkle,trail");
        }
        return suggestions.buildFuture();
    }

    private static void suggestColors(final SuggestionsBuilder builder, final String colors, final String argument) {
        final String prefix = colors.contains(",") ? argument + colors.substring(0, colors.lastIndexOf(',') + 1) : argument;
        for (final DyeColor color : DyeColor.values()) {
            builder.suggest(prefix + color.name().toLowerCase() + ",");
        }
    }
}
