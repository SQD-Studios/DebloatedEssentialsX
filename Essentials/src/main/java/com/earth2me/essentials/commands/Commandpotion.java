package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.MetaItemStack;
import com.earth2me.essentials.Potions;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.StringUtil;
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
import net.strokkur.commands.permission.Permission;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("potion")
@Aliases({"epotion", "elixer", "eelixer"})
@Permission("essentials.potion")
public class Commandpotion {
    private final Essentials essentials;

    public Commandpotion(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, "");
    }

    @Executes
    void run(final CommandSender sender, @PotionSuggestions @StringArg(GREEDY) final String arguments) {
        execute(sender, arguments);
    }

    private void execute(final CommandSender sender, final String arguments) {
        final CommandSource source = new CommandSource(essentials, sender);
        essentials.recordCommand("potion");
        try {
            if (!(sender instanceof Player)) {
                throw new TranslatableException("onlyPlayers");
            }
            final User user = essentials.getUser((Player) sender);
            final String[] args = arguments.trim().isEmpty() ? new String[0] : arguments.trim().split("\\s+");
            final ItemStack stack = user.getItemInHand();
            if (args.length == 0) {
                final Set<String> potions = new TreeSet<>();
                for (final Map.Entry<String, PotionEffectType> entry : Potions.entrySet()) {
                    final String potionName = entry.getValue().getName().toLowerCase(Locale.ENGLISH);
                    if (potions.contains(potionName) || user.isAuthorized("essentials.potions." + potionName)) {
                        potions.add(entry.getKey());
                    }
                }
                throw new NotEnoughArgumentsException(user.playerTl("potions", StringUtil.joinList(potions.toArray())));
            }

            boolean holdingPotion = stack.getType() == Material.POTION;
            if (!holdingPotion) {
                holdingPotion = stack.getType() == Material.SPLASH_POTION || stack.getType() == Material.LINGERING_POTION || stack.getType() == Material.TIPPED_ARROW;
            }
            if (!holdingPotion) {
                throw new TranslatableException("holdPotion");
            }

            PotionMeta meta = (PotionMeta) stack.getItemMeta();
            if (args[0].equalsIgnoreCase("clear")) {
                meta.clearCustomEffects();
                stack.setItemMeta(meta);
            } else if (args[0].equalsIgnoreCase("apply") && user.isAuthorized("essentials.potion.apply")) {
                for (final PotionEffect effect : meta.getCustomEffects()) {
                    effect.apply(user.getBase());
                }
            } else if (args.length < 3) {
                throw new NotEnoughArgumentsException();
            } else {
                final MetaItemStack metaStack = new MetaItemStack(stack);
                for (final String argument : args) {
                    metaStack.addPotionMeta(user.getSource(), true, argument, essentials);
                }
                if (metaStack.completePotion()) {
                    meta = (PotionMeta) metaStack.getItemStack().getItemMeta();
                    stack.setItemMeta(meta);
                } else {
                    user.sendTl("invalidPotion");
                    throw new NotEnoughArgumentsException();
                }
            }
        } catch (final Exception exception) {
            essentials.showError(source, exception, "potion");
        }
    }

    @CustomSuggestion
    public @interface PotionSuggestions {
    }

    @PotionSuggestions
    public static CompletableFuture<Suggestions> suggestArguments(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSender sender = context.getSource().getSender();
        final CommandSource source = new CommandSource(essentials, sender);
        final String input = context.getInput().substring(builder.getStart());
        final String[] args = input.split("\\s+", -1);
        final String current = args[args.length - 1];
        final SuggestionsBuilder suggestions = builder.createOffset(builder.getStart() + input.length() - current.length());

        if (args.length == 1) {
            suggestions.suggest("clear");
            if (source.isAuthorized("essentials.potion.apply")) {
                suggestions.suggest("apply");
            }
            for (final Map.Entry<String, PotionEffectType> entry : Potions.entrySet()) {
                final String potionName = entry.getValue().getName().toLowerCase(Locale.ENGLISH);
                if (source.isAuthorized("essentials.potions." + potionName)) {
                    suggestions.suggest("effect:" + entry.getKey());
                }
            }
        } else if (args.length == 2 && args[0].startsWith("effect:")) {
            suggestions.suggest("power:1").suggest("power:2").suggest("power:3").suggest("power:4");
            suggestions.suggest("amplifier:0").suggest("amplifier:1").suggest("amplifier:2").suggest("amplifier:3");
        } else if (args.length == 3 && args[0].startsWith("effect:")) {
            for (final String duration : CommandSuggestionUtil.COMMON_DURATIONS) {
                suggestions.suggest("duration:" + duration);
            }
        } else if (args.length == 4 && args[0].startsWith("effect:")) {
            suggestions.suggest("splash:true").suggest("splash:false");
        }
        return suggestions.buildFuture();
    }
}
