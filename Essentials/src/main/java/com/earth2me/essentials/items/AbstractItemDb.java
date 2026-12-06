package com.earth2me.essentials.items;

import com.earth2me.essentials.Enchantments;
import com.earth2me.essentials.IConf;
import com.earth2me.essentials.User;
import com.earth2me.essentials.craftbukkit.Inventories;
import com.earth2me.essentials.utils.FormatUtil;
import com.earth2me.essentials.utils.MaterialUtil;
import com.earth2me.essentials.utils.RegistryUtil;
import com.earth2me.essentials.utils.VersionUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.ess3.api.IEssentials;
import net.ess3.api.PluginKey;
import net.ess3.provider.BannerDataProvider;
import net.ess3.provider.PotionMetaProvider;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.FireworkEffect;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Banner;
import org.bukkit.block.banner.PatternType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.FireworkEffectMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public abstract class AbstractItemDb implements IConf, net.ess3.api.IItemDb {

    protected final IEssentials ess;
    private final Map<PluginKey, ItemResolver> resolverMap = new HashMap<>();
    protected boolean ready = false;

    AbstractItemDb(final IEssentials ess) {
        this.ess = ess;
    }

    @Override
    public void registerResolver(final Plugin plugin, final String name, final ItemResolver resolver) throws Exception {
        final PluginKey key = PluginKey.fromKey(plugin, name);
        if (resolverMap.containsKey(key)) {
            throw new Exception("Tried to add a duplicate resolver with name " + key.toString());
        }

        resolverMap.put(key, resolver);
    }

    @Override
    public void unregisterResolver(final Plugin plugin, final String name) throws Exception {
        final PluginKey key = PluginKey.fromKey(plugin, name);
        if (!resolverMap.containsKey(key)) {
            throw new Exception("Tried to remove nonexistent resolver with name " + key.toString());
        }

        resolverMap.remove(key);
    }

    @Override
    public boolean isResolverPresent(final Plugin plugin, final String name) {
        return resolverMap.containsKey(PluginKey.fromKey(plugin, name));
    }

    @Override
    public Map<PluginKey, ItemResolver> getResolvers() {
        return new HashMap<>(resolverMap);
    }

    @Override
    public Map<PluginKey, ItemResolver> getResolvers(final Plugin plugin) {
        final Map<PluginKey, ItemResolver> matchingResolvers = new HashMap<>();
        for (final PluginKey key : resolverMap.keySet()) {
            if (key.getPlugin().equals(plugin)) {
                matchingResolvers.put(key, resolverMap.get(key));
            }
        }

        return matchingResolvers;
    }

    @Override
    public ItemResolver getResolver(final Plugin plugin, final String name) {
        return resolverMap.get(PluginKey.fromKey(plugin, name));
    }

    @Override
    public ItemStack get(final String id) throws Exception {
        return get(id, true);
    }

    ItemStack tryResolverDeserialize(final String id) {
        for (final PluginKey key : resolverMap.keySet()) {
            if (ess.getSettings().isDebug()) {
                ess.getLogger().info(String.format("Trying to deserialize item '%s' with resolver '%s'...", id, key));
            }

            final Function<String, ItemStack> resolver = resolverMap.get(key);
            final ItemStack stack = resolver.apply(id);

            if (stack != null) {
                return stack;
            }
        }

        return null;
    }

    String tryResolverSerialize(final ItemStack stack) {
        for (final PluginKey key : resolverMap.keySet()) {
            if (ess.getSettings().isDebug()) {
                ess.getLogger().info(String.format("Trying to serialize '%s' with resolver '%s'...", stack.toString(), key));
            }

            final ItemResolver resolver = resolverMap.get(key);
            final String serialized = resolver.serialize(stack);

            if (serialized != null) {
                return serialized;
            }
        }

        return null;
    }

    Collection<String> getResolverNames() {
        final List<String> result = new ArrayList<>();
        for (final ItemResolver resolver : resolverMap.values()) {
            final Collection<String> resolverNames = resolver.getNames();
            if (resolverNames != null) {
                result.addAll(resolverNames);
            }
        }
        return result;
    }

    @Override
    public List<ItemStack> getMatching(final User user, final String[] args) throws Exception {
        final List<ItemStack> is = new ArrayList<>();

        if (args.length < 1) {
            is.add(user.getItemInHand().clone());
        } else if (args[0].equalsIgnoreCase("hand")) {
            is.add(user.getItemInHand().clone());
        } else if (args[0].equalsIgnoreCase("inventory") || args[0].equalsIgnoreCase("invent") || args[0].equalsIgnoreCase("all")) {
            for (final ItemStack stack : Inventories.getInventory(user.getBase(), true)) {
                if (stack == null || stack.getType() == Material.AIR) {
                    continue;
                }
                is.add(stack.clone());
            }
        } else if (args[0].equalsIgnoreCase("blocks")) {
            for (final ItemStack stack : Inventories.getInventory(user.getBase(), true)) {
                if (stack == null || stack.getType() == Material.AIR || !stack.getType().isBlock()) {
                    continue;
                }
                is.add(stack.clone());
            }
        } else {
            is.add(get(args[0]));
        }

        if (is.isEmpty() || is.get(0).getType() == Material.AIR) {
            throw new Exception(user.playerTl("itemSellAir"));
        }

        return is;
    }

    @Override
    public String serialize(final ItemStack is) {
        return serialize(is, true);
    }

    @Override
    public String serialize(final ItemStack is, final boolean useResolvers) {
        if (useResolvers) {
            final String serialized = tryResolverSerialize(is);
            if (serialized != null) {
                return serialized;
            }
        }

        String mat = name(is);
        final int quantity = is.getAmount();
        final StringBuilder sb = new StringBuilder(); // Add space AFTER you add something. We can trim at end.
        sb.append(mat).append(" ").append(quantity).append(" ");

        // ItemMeta applies to anything.
        if (is.hasItemMeta()) {
            final ItemMeta meta = is.getItemMeta();
            final String displayName = getDisplayName(meta);
            if (displayName != null) {
                sb.append("name:").append(FormatUtil.unformatString(displayName).replace(" ", "_")).append(" ");
            }

            final List<String> lore = getLore(meta);
            if (lore != null && !lore.isEmpty()) {
                sb.append("lore:").append(serializeLines(lore)).append(" ");
            }

            final Integer customModelData = getCustomModelData(meta);
            if (customModelData != null) {
                sb.append("custom-model-data:").append(customModelData).append(" ");
            }

            if (meta.hasEnchants()) {
                for (final Enchantment e : meta.getEnchants().keySet()) {
                    sb.append(Enchantments.getRealName(e)).append(":").append(meta.getEnchantLevel(e)).append(" ");
                }
            }

            final Set<ItemFlag> flags = meta.getItemFlags();
            if (flags != null && !flags.isEmpty()) {
                sb.append("itemflags:");
                boolean first = true;
                for (final ItemFlag flag : flags) {
                    if (!first) {
                        sb.append(",");
                    }
                    sb.append(flag.name());
                    first = false;
                }
            }
        }

        final Material material = is.getType();

        switch (material) {
            case WRITTEN_BOOK:
            case WRITABLE_BOOK:
                // Everything from http://wiki.ess3.net/wiki/Item_Meta#Books in that order.
                // Interesting as I didn't see a way to do pages or chapters.
                final BookMeta bookMeta = (BookMeta) is.getItemMeta();
                if (bookMeta.hasTitle()) {
                    sb.append("title:").append(FormatUtil.unformatString(bookMeta.getTitle()).replace(' ', '_')).append(" ");
                }
                if (bookMeta.hasAuthor()) {
                    sb.append("author:").append(FormatUtil.unformatString(bookMeta.getAuthor()).replace(' ', '_')).append(" ");
                }
                final List<String> pages = getBookPages(bookMeta);
                if (pages != null && !pages.isEmpty()) {
                    for (int i = 0; i < pages.size(); i++) {
                        sb.append("page").append(i + 1).append(":");
                        sb.append(serializeLines(Arrays.asList(pages.get(i).split("\n"))));
                        sb.append(" ");
                    }
                }
                // Only other thing it could have is lore but that's done up there ^^^
                break;
            case ENCHANTED_BOOK:
                final EnchantmentStorageMeta enchantmentStorageMeta = (EnchantmentStorageMeta) is.getItemMeta();
                for (final Enchantment e : enchantmentStorageMeta.getStoredEnchants().keySet()) {
                    sb.append(Enchantments.getRealName(e)).append(":").append(enchantmentStorageMeta.getStoredEnchantLevel(e)).append(" ");
                }
                break;
        }

        if (MaterialUtil.isFirework(material)) {
            // Everything from http://wiki.ess3.net/wiki/Item_Meta#Fireworks in that order.
            final FireworkMeta fireworkMeta = (FireworkMeta) is.getItemMeta();
            if (fireworkMeta.hasEffects()) {
                for (final FireworkEffect effect : fireworkMeta.getEffects()) {
                    serializeEffectMeta(sb, effect);
                }
                sb.append("power:").append(fireworkMeta.getPower()).append(" ");
            }
        } else if (MaterialUtil.isFireworkCharge(material)) {
            final FireworkEffectMeta fireworkEffectMeta = (FireworkEffectMeta) is.getItemMeta();
            if (fireworkEffectMeta.hasEffect()) {
                serializeEffectMeta(sb, fireworkEffectMeta.getEffect());
            }
        } else if (MaterialUtil.isPotion(material)) {
            final PotionMetaProvider provider = ess.provider(PotionMetaProvider.class);
            final boolean splash = provider.isSplashPotion(is);
            final Collection<PotionEffect> effects = provider.getCustomEffects(is);

            for (final PotionEffect e : effects) {
                // long but needs to be effect:speed power:2 duration:120 in that order.
                sb.append("splash:").append(splash).append(" ").append("effect:").append(e.getType().getKey().getKey()).append(" ").append("power:").append(e.getAmplifier()).append(" ").append("duration:").append(e.getDuration() / 20).append(" ");
            }
        } else if (MaterialUtil.isPlayerHead(is)) {
            // item stack with meta
            final SkullMeta skullMeta = (SkullMeta) is.getItemMeta();
            if (skullMeta != null) {
                final String owner = getSkullOwnerName(skullMeta);
                if (owner != null) {
                    sb.append("player:").append(owner).append(" ");
                }
            }
        } else if (MaterialUtil.isBanner(material)) {
            if (material.toString().contains("SHIELD")) {
                // Hacky fix for accessing Shield meta - https://github.com/drtshock/Essentials/pull/745#issuecomment-234843795
                final BlockStateMeta shieldMeta = (BlockStateMeta) is.getItemMeta();
                final Banner shieldBannerMeta = (Banner) shieldMeta.getBlockState();
                final DyeColor baseDyeColor = shieldBannerMeta.getBaseColor();
                if (baseDyeColor != null) {
                    final int basecolor = baseDyeColor.getColor().asRGB();
                    sb.append("basecolor:").append(basecolor).append(" ");
                }
                for (final org.bukkit.block.banner.Pattern p : shieldBannerMeta.getPatterns()) {
                    final String type = getPatternTypeIdentifier(p.getPattern());
                    final int color = p.getColor().getColor().asRGB();
                    sb.append(type).append(",").append(color).append(" ");
                }
            } else {
                final BannerMeta bannerMeta = (BannerMeta) is.getItemMeta();
                if (bannerMeta != null) {
                    DyeColor baseDyeColor = ess.provider(BannerDataProvider.class).getBaseColor(is);
                    if (baseDyeColor == null) {
                        baseDyeColor = MaterialUtil.getColorOf(material);
                    }
                    if (baseDyeColor != null) {
                        final int basecolor = baseDyeColor
                            .getColor()
                            .asRGB();
                        sb.append("basecolor:").append(basecolor).append(" ");
                    }
                    for (final org.bukkit.block.banner.Pattern p : bannerMeta.getPatterns()) {
                        final String type = getPatternTypeIdentifier(p.getPattern());
                        final int color = p.getColor().getColor().asRGB();
                        sb.append(type).append(",").append(color).append(" ");
                    }
                }
            }
        } else if (MaterialUtil.isArmor(material)) {
            final ArmorTrim armorTrim = ((ArmorMeta) is.getItemMeta()).getTrim();

            if (armorTrim != null) {
                final String trimPattern = ((NamespacedKey) RegistryUtil.getKey("TRIM_PATTERN", armorTrim.getPattern())).getKey();
                final String trimMaterial = ((NamespacedKey) RegistryUtil.getKey("TRIM_MATERIAL", armorTrim.getMaterial())).getKey();

                sb.append("trim:").append(trimPattern).append("|").append(trimMaterial).append(" ");
            }

            if (MaterialUtil.isLeatherArmor(material)) {
                final LeatherArmorMeta leatherArmorMeta = (LeatherArmorMeta) is.getItemMeta();
                final int rgb = leatherArmorMeta.getColor().asRGB();
                sb.append("color:").append(rgb).append(" ");
            }
        }

        return sb.toString().trim().replaceAll("§", "&");
    }

    private static byte getLegacyData(final ItemStack itemStack) {
        try {
            final Object materialData = ItemStack.class.getMethod("getData").invoke(itemStack);
            if (materialData == null) {
                return 0;
            }
            return (Byte) materialData.getClass().getMethod("getData").invoke(materialData);
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to get legacy item data", e);
        }
    }

    private static String getDisplayName(final ItemMeta meta) {
        try {
            return toLegacyString(ItemMeta.class.getMethod("displayName").invoke(meta));
        } catch (final NoSuchMethodException e) {
            try {
                return (String) ItemMeta.class.getMethod("getDisplayName").invoke(meta);
            } catch (final ReflectiveOperationException legacyException) {
                throw new IllegalStateException("Failed to get item display name", legacyException);
            }
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to get item display name", e);
        }
    }

    private static List<String> getLore(final ItemMeta meta) {
        try {
            return toLegacyStrings(ItemMeta.class.getMethod("lore").invoke(meta));
        } catch (final NoSuchMethodException e) {
            try {
                return toLegacyStrings(ItemMeta.class.getMethod("getLore").invoke(meta));
            } catch (final ReflectiveOperationException legacyException) {
                throw new IllegalStateException("Failed to get item lore", legacyException);
            }
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to get item lore", e);
        }
    }

    private static List<String> getBookPages(final BookMeta meta) {
        try {
            return toLegacyStrings(BookMeta.class.getMethod("pages").invoke(meta));
        } catch (final NoSuchMethodException e) {
            try {
                return toLegacyStrings(BookMeta.class.getMethod("getPages").invoke(meta));
            } catch (final ReflectiveOperationException legacyException) {
                throw new IllegalStateException("Failed to get book pages", legacyException);
            }
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to get book pages", e);
        }
    }

    private static String getSkullOwnerName(final SkullMeta meta) {
        try {
            final Object owner = SkullMeta.class.getMethod("getOwningPlayer").invoke(meta);
            return owner == null ? null : (String) owner.getClass().getMethod("getName").invoke(owner);
        } catch (final NoSuchMethodException e) {
            try {
                return (String) SkullMeta.class.getMethod("getOwner").invoke(meta);
            } catch (final ReflectiveOperationException legacyException) {
                throw new IllegalStateException("Failed to get skull owner", legacyException);
            }
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to get skull owner", e);
        }
    }

    private static String toLegacyString(final Object line) {
        if (line == null) {
            return null;
        }
        if (line instanceof Component) {
            return LegacyComponentSerializer.legacySection().serialize((Component) line);
        }
        return (String) line;
    }

    private static List<String> toLegacyStrings(final Object value) {
        if (value == null) {
            return null;
        }
        final List<String> strings = new ArrayList<>(((List<?>) value).size());
        for (final Object line : (List<?>) value) {
            strings.add(toLegacyString(line));
        }
        return strings;
    }

    @SuppressWarnings("UnstableApiUsage")
    private static Integer getCustomModelData(final ItemMeta meta) {
        final List<Float> floats = meta.getCustomModelDataComponent().getFloats();
        return floats.isEmpty() ? null : floats.getFirst().intValue();
    }

    private void serializeEffectMeta(StringBuilder sb, FireworkEffect effect) {
        if (effect.getColors() != null && !effect.getColors().isEmpty()) {
            sb.append("color:");
            boolean first = true;
            for (final Color c : effect.getColors()) {
                if (!first) {
                    sb.append(","); // same thing as above.
                }
                sb.append("#").append(Integer.toHexString(c.asRGB()));
                first = false;
            }
            sb.append(" ");
        }

        sb.append("shape:").append(effect.getType().name()).append(" ");
        if (effect.getFadeColors() != null && !effect.getFadeColors().isEmpty()) {
            sb.append("fade:");
            boolean first = true;
            for (final Color c : effect.getFadeColors()) {
                if (!first) {
                    sb.append(","); // same thing as above.
                }
                sb.append("#").append(Integer.toHexString(c.asRGB()));
                first = false;
            }
            sb.append(" ");
        }
    }

    private static String getPatternTypeIdentifier(final PatternType patternType) {
        try {
            try {
                return ((NamespacedKey) PatternType.class.getMethod("getKey").invoke(patternType)).getKey();
            } catch (final NoSuchMethodException ignored) {
                return (String) PatternType.class.getMethod("getIdentifier").invoke(patternType);
            }
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to get banner pattern identifier", e);
        }
    }

    private String serializeLines(Iterable<String> lines) {
        final StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (final String line : lines) {
            // Add | before the line if it's not the first one. Easy but weird way
            // to do this since we need each line separated by |
            if (!first) {
                sb.append("|");
            }
            first = false;
            sb.append(FormatUtil.unformatString(line).replace(" ", "_").replace("|", "\\|"));
        }
        return sb.toString();
    }

    @Override
    public boolean isReady() {
        return ready;
    }
}
