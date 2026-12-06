package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.adventure.AdventureUtil;
import com.earth2me.essentials.craftbukkit.Inventories;
import com.earth2me.essentials.utils.EnumUtil;
import com.earth2me.essentials.utils.NumberUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import net.ess3.provider.InventoryViewProvider;
import net.kyori.adventure.text.format.NamedTextColor;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.TransmuteRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("recipe")
@Aliases({"formula", "eformula", "method", "emethod", "erecipe", "recipes", "erecipes"})
@Permission("essentials.recipe")
public class Commandrecipe {
    private static final Material FIREWORK_ROCKET = EnumUtil.getMaterial("FIREWORK_ROCKET", "FIREWORK");
    private static final Material FIREWORK_STAR = EnumUtil.getMaterial("FIREWORK_STAR", "FIREWORK_CHARGE");
    private static final Material GUNPOWDER = EnumUtil.getMaterial("GUNPOWDER", "SULPHUR");
    private final boolean unsupported;
    private final Essentials ess;

    public Commandrecipe(final Essentials essentials) {
        this.ess = essentials;
        // On versions at or above 1.12, we need recipe book API
        boolean unsupported = false;
        try {
            Class.forName("com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent");
        } catch (final ClassNotFoundException e) {
            unsupported = true;
        }
        this.unsupported = unsupported;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, null, null);
    }

    @Executes
    void run(final CommandSender sender, @ItemSuggestions @StringArg(WORD) final String item) {
        execute(sender, item, null);
    }

    @Executes
    void run(final CommandSender sender, @ItemSuggestions @StringArg(WORD) final String item, @StringArg(WORD) final String recipeIndex) {
        execute(sender, item, recipeIndex);
    }

    private void execute(final CommandSender commandSender, final String item, final String recipeIndex) {
        ess.recordCommand("recipe");
        final CommandSource sender = new CommandSource(ess, commandSender);
        try {
            if (unsupported) {
                sender.sendTl("unsupportedFeature");
                return;
            }

            if (item == null) {
                throw new NotEnoughArgumentsException();
            }

            final ItemStack itemType;

            if (item.equalsIgnoreCase("hand")) {
                if (!(commandSender instanceof Player player)) {
                    throw new TranslatableException("consoleCannotUseCommand");
                }

                itemType = Inventories.getItemInHand(player);
            } else {
                itemType = ess.getItemDb().get(item);
            }

            int recipeNo = 0;

            if (recipeIndex != null) {
                if (NumberUtil.isInt(recipeIndex)) {
                    recipeNo = Integer.parseInt(recipeIndex) - 1;
                } else {
                    throw new TranslatableException("invalidNumber");
                }
            }

            final List<Recipe> bukkitRecipes = ess.getServer().getRecipesFor(itemType);
            if (bukkitRecipes.isEmpty()) {
                throw new TranslatableException("recipeNone", getMaterialName(sender, itemType));
            }

            final List<Recipe> recipes = new ArrayList<>();
            for (Recipe recipe : bukkitRecipes) {
                if (recipe instanceof TransmuteRecipe transmuteRecipe) {
                    for (ItemStack inputChoice : toChoices(transmuteRecipe.getInput())) {
                        for (ItemStack materialChoice : toChoices(transmuteRecipe.getMaterial())) {
                            final ShapelessRecipe shapelessRecipe = new ShapelessRecipe(new NamespacedKey(ess, "transmute"), itemType);
                            shapelessRecipe.addIngredient(inputChoice);
                            shapelessRecipe.addIngredient(materialChoice);
                            recipes.add(shapelessRecipe);
                        }
                    }
                } else {
                    recipes.add(recipe);
                }
            }

            if (recipeNo < 0 || recipeNo >= recipes.size()) {
                throw new TranslatableException("recipeBadIndex");
            }

            final Recipe selectedRecipe = recipes.get(recipeNo);
            sender.sendTl("recipe", getMaterialName(sender, itemType), recipeNo + 1, recipes.size());

            if (selectedRecipe instanceof FurnaceRecipe) {
                furnaceRecipe(sender, (FurnaceRecipe) selectedRecipe);
            } else if (selectedRecipe instanceof ShapedRecipe) {
                shapedRecipe(sender, (ShapedRecipe) selectedRecipe, sender.isPlayer());
            } else if (selectedRecipe instanceof ShapelessRecipe) {
                if (recipes.size() == 1 && itemType.getType() == FIREWORK_ROCKET) {
                    final ShapelessRecipe shapelessRecipe = new ShapelessRecipe(itemType);
                    shapelessRecipe.addIngredient(GUNPOWDER);
                    shapelessRecipe.addIngredient(Material.PAPER);
                    shapelessRecipe.addIngredient(FIREWORK_STAR);
                    shapelessRecipe(sender, shapelessRecipe, sender.isPlayer());
                } else {
                    shapelessRecipe(sender, (ShapelessRecipe) selectedRecipe, sender.isPlayer());
                }
            }

            if (recipes.size() > 1 && recipeIndex == null) {
                sender.sendTl("recipeMore", "recipe", item, getMaterialName(sender, itemType));
            }
        } catch (final Exception exception) {
            ess.showError(sender, exception, "recipe");
        }
    }

    @CustomSuggestion
    public @interface ItemSuggestions {
    }

    @ItemSuggestions
    public static CompletableFuture<Suggestions> suggestItems(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        essentials.getItemDb().listNames().forEach(builder::suggest);
        return builder.buildFuture();
    }

    private List<ItemStack> toChoices(final RecipeChoice choice) {
        if (choice instanceof RecipeChoice.MaterialChoice) {
            final List<ItemStack> stacks = new ArrayList<>();
            for (final Material material : ((RecipeChoice.MaterialChoice) choice).getChoices()) {
                stacks.add(new ItemStack(material, 1));
            }
            return stacks;
        } else if (choice instanceof RecipeChoice.ExactChoice) {
            return ((RecipeChoice.ExactChoice) choice).getChoices();
        } else {
            return Collections.emptyList();
        }
    }

    public void furnaceRecipe(final CommandSource sender, final FurnaceRecipe recipe) {
        sender.sendTl("recipeFurnace", getMaterialName(sender, recipe.getInput()));
    }

    public void shapedRecipe(final CommandSource sender, final ShapedRecipe recipe, final boolean showWindow) {
        final Map<Character, ItemStack> recipeMap = recipe.getIngredientMap();

        if (showWindow) {
            final User user = ess.getUser(sender.getPlayer());
            user.getBase().closeInventory();
            user.setRecipeSee(true);
            final InventoryView view = openWorkbench(user);
            if (view == null) {
                user.setRecipeSee(false);
                return;
            }
            final Inventory topInventory = ess.provider(InventoryViewProvider.class).getTopInventory(view);

            final String[] recipeShape = recipe.getShape();
            final Map<Character, ItemStack> ingredientMap = recipe.getIngredientMap();
            for (int j = 0; j < recipeShape.length; j++) {
                for (int k = 0; k < recipeShape[j].length(); k++) {
                    final ItemStack item = ingredientMap.get(recipeShape[j].toCharArray()[k]);
                    if (item == null) {
                        continue;
                    }
                    topInventory.setItem(j * 3 + k + 1, item);
                }
            }
        } else {
            final HashMap<Material, String> colorMap = new HashMap<>();
            int i = 1;
            for (final Character c : "abcdefghi".toCharArray()) {
                final ItemStack item = recipeMap.get(c);
                if (!colorMap.containsKey(item == null ? null : item.getType())) {
                    colorMap.put(item == null ? null : item.getType(), String.valueOf(i++));
                }
            }
            final Material[][] materials = new Material[3][3];
            for (int j = 0; j < recipe.getShape().length; j++) {
                for (int k = 0; k < recipe.getShape()[j].length(); k++) {
                    final ItemStack item = recipe.getIngredientMap().get(recipe.getShape()[j].toCharArray()[k]);
                    materials[j][k] = item == null ? null : item.getType();
                }
            }
            sender.sendTl("recipeGrid", colorTag(colorMap, materials, 0, 0), colorTag(colorMap, materials, 0, 1), colorTag(colorMap, materials, 0, 2));
            sender.sendTl("recipeGrid", colorTag(colorMap, materials, 1, 0), colorTag(colorMap, materials, 1, 1), colorTag(colorMap, materials, 1, 2));
            sender.sendTl("recipeGrid", colorTag(colorMap, materials, 2, 0), colorTag(colorMap, materials, 2, 1), colorTag(colorMap, materials, 2, 2));

            final StringBuilder s = new StringBuilder();
            for (final Material items : colorMap.keySet().toArray(new Material[0])) {
                s.append(sender.tl("recipeGridItem", colorMap.get(items), getMaterialName(sender, items))).append(" ");
            }
            sender.sendTl("recipeWhere", AdventureUtil.parsed(s.toString()));
        }
    }

    private AdventureUtil.ParsedPlaceholder colorTag(final Map<Material, String> colorMap, final Material[][] materials, final int x, final int y) {
        final char colorChar = colorMap.get(materials[x][y]).charAt(0);
        final NamedTextColor namedTextColor = AdventureUtil.fromChar(colorChar);
        if (namedTextColor == null) {
            throw new IllegalStateException("Illegal amount of materials in recipe");
        }

        return AdventureUtil.parsed("<" + namedTextColor + ">" + colorChar);
    }

    public void shapelessRecipe(final CommandSource sender, final ShapelessRecipe recipe, final boolean showWindow) {
        final List<ItemStack> ingredients = recipe.getIngredientList();
        if (showWindow) {
            final User user = ess.getUser(sender.getPlayer());
            user.getBase().closeInventory();
            user.setRecipeSee(true);
            final InventoryView view = openWorkbench(user);
            if (view == null) {
                user.setRecipeSee(false);
                return;
            }
            for (int i = 0; i < ingredients.size(); i++) {
                final ItemStack item = ingredients.get(i);
                ess.provider(InventoryViewProvider.class).setItem(view, i + 1, item);
            }

        } else {
            final StringBuilder s = new StringBuilder();
            for (int i = 0; i < ingredients.size(); i++) {
                s.append(getMaterialName(sender, ingredients.get(i)));
                if (i != ingredients.size() - 1) {
                    s.append(",");
                }
                s.append(" ");
            }
            sender.sendTl("recipeShapeless", s.toString());
        }
    }

    private InventoryView openWorkbench(final User user) {
        final InventoryView view = user.getBase().openWorkbench(null, true);
        // If InventoryOpenEvent is canceled, the items can end up in the player's own crafting grid
        // which allows players to extract counterfeit items.
        if (view == null)
            return null;

        final Inventory inventory = ess.provider(InventoryViewProvider.class).getTopInventory(view);
        return inventory.getType() == InventoryType.WORKBENCH ? view : null;
    }

    public String getMaterialName(final CommandSource sender, final ItemStack stack) {
        if (stack == null) {
            return sender.tl("recipeNothing");
        }
        return getMaterialName(sender, stack.getType());
    }

    public String getMaterialName(final CommandSource sender, final Material type) {
        if (type == null) {
            return sender.tl("recipeNothing");
        }
        return type.toString().replace("_", " ").toLowerCase(Locale.ENGLISH);
    }

}
