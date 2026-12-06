package com.earth2me.essentials;

import com.earth2me.essentials.utils.RegistryUtil;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.ess3.nms.refl.ReflUtil;
import net.kyori.adventure.key.Key;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import static com.earth2me.essentials.utils.EnumUtil.getEntityType;

public final class MobCompat {

    // Constants for mob interfaces added in later versions
    public static final Class<?> RAIDER = ReflUtil.getClassCached("org.bukkit.entity.Raider");

    // Stupid hacks to avoid Commodore rewrites.
    private static final Class<?> COW = ReflUtil.getClassCached("org.bukkit.entity.Cow");
    private static final Class<?> COW_VARIANT = ReflUtil.getClassCached("org.bukkit.entity.Cow$Variant");
    private static final MethodHandle COW_VARIANT_HANDLE;

    static {
        MethodHandle handle = null;
        try {
            handle = MethodHandles.lookup().findVirtual(COW, "setVariant", MethodType.methodType(void.class, COW_VARIANT));
        } catch (final Throwable ignored) {
        }
        COW_VARIANT_HANDLE = handle;
    }

    // Constants for mobs added in later versions
    public static final EntityType LLAMA = getEntityType("LLAMA");
    public static final EntityType PARROT = getEntityType("PARROT");
    public static final EntityType TROPICAL_FISH = getEntityType("TROPICAL_FISH");
    public static final EntityType PANDA = getEntityType("PANDA");
    public static final EntityType TRADER_LLAMA = getEntityType("TRADER_LLAMA");
    public static final EntityType SHULKER = getEntityType("SHULKER");
    public static final EntityType STRAY = getEntityType("STRAY");
    public static final EntityType FOX = getEntityType("FOX");
    public static final EntityType PHANTOM = getEntityType("PHANTOM");
    public static final EntityType AXOLOTL = getEntityType("AXOLOTL");
    public static final EntityType GOAT = getEntityType("GOAT");
    public static final EntityType FROG = getEntityType("FROG");
    public static final EntityType CAMEL = getEntityType("CAMEL");
    public static final EntityType SALMON = getEntityType("SALMON");
    public static final EntityType CAMEL_HUSK = getEntityType("CAMEL_HUSK");
    public static final EntityType NAUTILUS = getEntityType("NAUTILUS");
    public static final EntityType ZOMBIE_NAUTILUS = getEntityType("ZOMBIE_NAUTILUS");

    // Constants for mobs that have changed since earlier versions
    public static final EntityType CAT = getEntityType("CAT", "OCELOT");
    public static final EntityType ZOMBIFIED_PIGLIN = getEntityType("ZOMBIFIED_PIGLIN", "PIG_ZOMBIE");
    public static final EntityType MOOSHROOM = getEntityType("MOOSHROOM", "MUSHROOM_COW");
    public static final EntityType SNOW_GOLEM = getEntityType("SNOW_GOLEM", "SNOWMAN");
    public static final EntityType CHEST_MINECART = getEntityType("CHEST_MINECART", "MINECART_CHEST");
    public static final EntityType FURNACE_MINECART = getEntityType("FURNACE_MINECART", "MINECART_FURNACE");
    public static final EntityType TNT_MINECART = getEntityType("TNT_MINECART", "MINECART_TNT");
    public static final EntityType HOPPER_MINECART = getEntityType("HOPPER_MINECART", "MINECART_HOPPER");
    public static final EntityType SPAWNER_MINECART = getEntityType("SPAWNER_MINECART", "MINECART_MOB_SPAWNER");
    public static final EntityType END_CRYSTAL = getEntityType("END_CRYSTAL", "ENDER_CRYSTAL");
    public static final EntityType FIREWORK_ROCKET = getEntityType("FIREWORK_ROCKET", "FIREWORK");
    public static final EntityType OAK_BOAT = getEntityType("BOAT", "OAK_BOAT");
    public static final EntityType OAK_CHEST_BOAT = getEntityType("CHEST_BOAT", "OAK_CHEST_BOAT");

    private MobCompat() {
    }

    public static void setCatType(final Entity entity, final CatType type) {
        if (entity instanceof Cat cat) {
            Cat.Type catType = RegistryAccess.registryAccess().getRegistry(RegistryKey.CAT_VARIANT).get(type.registryKey);
            if (catType != null) {
                cat.setCatType(
                        catType
                );
            }
        }
    }

    // Older villagers have professions and careers, 1.14+ villagers only have professions
    public static void setVillagerProfession(final Entity entity, final VillagerProfession profession) {
        if (!(entity instanceof Villager villager)) {
            return;
        }
        villager.setProfession(profession.asEnum());
    }

    public static void setVillagerType(final Entity entity, final String type) {
        if (entity instanceof Villager) {
            //noinspection DataFlowIssue
            ((Villager) entity).setVillagerType(RegistryUtil.valueOf(Villager.Type.class, type));
        }
    }

    public static void setLlamaColor(final Entity entity, final String color) {
        if (entity instanceof Llama) {
            ((Llama) entity).setColor(Llama.Color.valueOf(color));
        }
    }

    public static void setParrotVariant(final Entity entity, final String variant) {
        if (entity instanceof Parrot) {
            ((Parrot) entity).setVariant(Parrot.Variant.valueOf(variant));
        }
    }

    public static void setTropicalFishPattern(final Entity entity, final String pattern) {
        if (entity instanceof TropicalFish) {
            ((TropicalFish) entity).setPattern(TropicalFish.Pattern.valueOf(pattern));
        }
    }

    public static void setMooshroomVariant(final Entity entity, final String variant) {
        if (entity instanceof MushroomCow) {
            ((MushroomCow) entity).setVariant(MushroomCow.Variant.valueOf(variant));
        }
    }

    public static void setPandaGene(final Entity entity, final String gene, final boolean mainGene) {
        if (entity instanceof Panda panda) {
            final Panda.Gene pandaGene = Panda.Gene.valueOf(gene);
            if (mainGene) {
                panda.setMainGene(pandaGene);
            } else {
                panda.setHiddenGene(pandaGene);
            }
        }
    }

    public static void setFoxType(final Entity entity, final String type) {
        if (entity instanceof Fox) {
            ((Fox) entity).setFoxType(Fox.Type.valueOf(type));
        }
    }

    public static void setAxolotlVariant(final Entity entity, final String variant) {
        if (entity instanceof Axolotl) {
            ((Axolotl) entity).setVariant(Axolotl.Variant.valueOf(variant));
        }
    }

    public static void setFrogVariant(final Entity entity, final String variant) {
        if (entity instanceof Frog) {
            //noinspection DataFlowIssue
            ((Frog) entity).setVariant(RegistryUtil.valueOf(Frog.Variant.class, variant));
        }
    }

    public static void setCamelSaddle(final Entity entity, final Player target) {
        if (entity instanceof Camel camel) {
            camel.setTamed(true);
            camel.setOwner(target);
            camel.getInventory().setSaddle(new ItemStack(Material.SADDLE, 1));
        }
    }

    public static void setWolfVariant(final Entity entity, final String variant) {
        if (entity instanceof Wolf wolf) {
            //noinspection DataFlowIssue
            wolf.setVariant(RegistryUtil.valueOf(Wolf.Variant.class, variant));
        }
    }

    public static void setSalmonSize(Entity spawned, String s) {
        if (spawned instanceof org.bukkit.entity.Salmon) {
            ((Salmon) spawned).setVariant(Salmon.Variant.valueOf(s));
        }
    }

    public static void setCowVariant(final Entity spawned, final String variant) {
        if (spawned instanceof Cow) {
            try {
                COW_VARIANT_HANDLE.invoke(spawned, RegistryUtil.valueOf(COW_VARIANT, variant));
            } catch (Throwable ignored) {
            }
        }
    }

    public static void setChickenVariant(final Entity spawned, final String variant) {
        if (spawned instanceof Chicken) {
            //noinspection DataFlowIssue
            ((Chicken) spawned).setVariant(RegistryUtil.valueOf(Chicken.Variant.class, variant));
        }
    }

    public static void setPigVariant(final Entity spawned, final String variant) {
        if (spawned instanceof Pig) {
            //noinspection DataFlowIssue
            ((Pig) spawned).setVariant(RegistryUtil.valueOf(Pig.Variant.class, variant));
        }
    }

    public static void setZombieNautilusVariant(final Entity spawned, final String variant) {
        if (spawned instanceof ZombieNautilus) {
            //noinspection DataFlowIssue
            ((ZombieNautilus) spawned).setVariant(RegistryUtil.valueOf(ZombieNautilus.Variant.class, variant));
        }
    }

    public static void setNautilusSaddle(final Entity entity, final Player target) {
        if (entity instanceof AbstractNautilus nautilus) {
            nautilus.setTamed(true);
            nautilus.setOwner(target);
            nautilus.getInventory().setSaddle(new ItemStack(Material.SADDLE, 1));
        }
    }

    public enum CatType {
        // These are (loosely) Mojang names for the cats
        SIAMESE(Key.key("minecraft", "siamese")),
        WHITE(Key.key("minecraft", "white")),
        RED(Key.key("minecraft", "red")),
        TABBY(Key.key("minecraft", "tabby")),
        TUXEDO(Key.key("minecraft", "black")),
        BRITISH_SHORTHAIR(Key.key("minecraft", "british_shorthair")),
        CALICO(Key.key("minecraft", "calico")),
        PERSIAN(Key.key("minecraft", "persian")),
        RAGDOLL(Key.key("minecraft", "ragdoll")),
        JELLIE(Key.key("minecraft", "jellie")),
        BLACK(Key.key("minecraft", "all_black"))
        ;

        private final Key registryKey;

        CatType(final Key registryKey) {
            this.registryKey = registryKey;
        }
    }

    public enum VillagerProfession {
        // These are 1.14+ villager professions mapped to their respective pre-V&P profession and career
        NONE("FARMER", "FARMER", "NONE"),
        ARMORER("BLACKSMITH", "ARMORER"),
        BUTCHER("FARMER", "BUTCHER"),
        CARTOGRAPHER("LIBRARIAN", "CARTOGRAPHER"),
        CLERIC("PRIEST", "CLERIC"),
        FARMER("FARMER", "FARMER"),
        FISHERMAN("FARMER", "FISHERMAN"),
        FLETCHER("FARMER", "FLETCHER"),
        LEATHERWORKER("BUTCHER", "LEATHERWORKER"),
        LIBRARIAN("LIBRARIAN", "LIBRARIAN"),
        MASON(null, null, "MASON"),
        NITWIT("NITWIT", "NITWIT"),
        SHEPHERD("FARMER", "SHEPHERD"),
        TOOLSMITH("BLACKSMITH", "TOOL_SMITH", "TOOLSMITH"),
        WEAPONSMITH("BLACKSMITH", "WEAPON_SMITH", "WEAPONSMITH"),
        ;

        private final String oldProfession;
        private final String oldCareer;
        private final String newProfession;

        VillagerProfession(final String oldProfession, final String career) {
            this.oldProfession = oldProfession;
            this.oldCareer = career;
            this.newProfession = career;
        }

        VillagerProfession(final String oldProfession, final String oldCareer, final String newProfession) {
            this.oldProfession = oldProfession;
            this.oldCareer = oldCareer;
            this.newProfession = newProfession;
        }

        private Villager.Profession asEnum() {
            return RegistryUtil.valueOf(Villager.Profession.class, newProfession, oldProfession);
        }
    }

    public enum BoatVariant {
        // Mappings for TreeSpecies names
        ACACIA("ACACIA", "ACACIA"),
        BIRCH("BIRCH", "BIRCH"),
        DARKOAK("DARK_OAK", "DARK_OAK"),
        GENERIC("GENERIC", "OAK"),
        JUNGLE("JUNGLE", "JUNGLE"),
        REDWOOD("REDWOOD", "SPRUCE"),
        // Mappings for Boat.Type names (falling back to GENERIC where undefined)
        OAK("GENERIC", "OAK"),
        SPRUCE("REDWOOD", "SPRUCE"),
        MANGROVE("GENERIC", "MANGROVE"),
        POPLAR("GENERIC", "POPLAR"),
        ;

        private final String treeSpecies;
        private final String boatType;

        BoatVariant(final String treeSpecies, final String boatType) {
            this.treeSpecies = treeSpecies;
            this.boatType = boatType;
        }

        public String getTreeSpecies() {
            return treeSpecies;
        }

        public String getBoatType() {
            return boatType;
        }
    }
}
