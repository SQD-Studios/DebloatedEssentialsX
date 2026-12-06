package com.earth2me.essentials;

import com.destroystokyo.paper.ClientOption;
import com.destroystokyo.paper.Title;
import com.destroystokyo.paper.block.TargetBlockInfo;
import com.destroystokyo.paper.entity.TargetEntityInfo;
import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.connection.PlayerGameConnection;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.item.SwingAnimation;
import io.papermc.paper.entity.*;
import io.papermc.paper.math.Angle;
import io.papermc.paper.math.Position;
import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import io.papermc.paper.world.damagesource.CombatTracker;
import net.ess3.nms.refl.ReflUtil;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.Namespaced;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.util.TriState;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.*;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.*;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.sign.Side;
import org.bukkit.conversations.Conversation;
import org.bukkit.conversations.ConversationAbandonedEvent;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.*;
import org.bukkit.entity.memory.MemoryKey;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.*;
import org.bukkit.inventory.InventoryView.Property;
import org.bukkit.map.MapView;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.checkerframework.checker.index.qual.NonNegative;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class OfflinePlayerStub implements Player {
    protected final transient org.bukkit.OfflinePlayer base;
    private final transient Server server;
    private transient Location location = new Location(null, 0, 0, 0, 0, 0);
    private transient World world;
    private boolean allowFlight = false;
    private boolean isFlying = false;
    private String name;

    public OfflinePlayerStub(final UUID uuid, final Server server) {
        this.server = server;
        this.world = server.getWorlds().getFirst();
        this.base = server.getOfflinePlayer(uuid);
        this.name = base.getName();
        initializeLocation();
    }

    public OfflinePlayerStub(final String name, final Server server) {
        this.server = server;
        this.world = server.getWorlds().getFirst();
        this.base = server.getOfflinePlayer(name);
        this.name = name;
        initializeLocation();
    }

    private void initializeLocation() {
        if (!base.isOnline() && !base.hasPlayedBefore()) {
            location.setWorld(world);
            return;
        }

        final Location offlineLocation = base.getLocation();
        if (offlineLocation != null) {
            location = offlineLocation;
            world = offlineLocation.getWorld();
        } else {
            location.setWorld(world);
        }
    }

    private Player requireOnlinePlayer() {
        final Player player = base.getPlayer();
        if (player == null || player == this) {
            throw new UnsupportedOperationException();
        }
        return player;
    }

    @Override
    public void sendMessage(final String string) {
    }

    @Override
    public @Nullable String getDisplayName() {
        return base.getName();
    }

    @Override
    public void setDisplayName(final String string) {
    }

    @Override
    public void playerListName(@Nullable Component name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Component playerListName() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Component playerListHeader() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Component playerListFooter() {
        throw new UnsupportedOperationException();
    }

    @Override
    public InetSocketAddress getAddress() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getProtocolVersion() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable InetSocketAddress getVirtualHost() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable InetSocketAddress getHAProxyAddress() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isTransferred() {
        throw new UnsupportedOperationException();
    }

    @Override
    public CompletableFuture<byte @Nullable []> retrieveCookie(NamespacedKey key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void storeCookie(NamespacedKey key, byte[] value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void transfer(String host, int port) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void kickPlayer(final String string) {
    }

    @Override
    public void kick(@Nullable Component message, PlayerKickEvent.Cause cause) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable <E extends BanEntry<? super PlayerProfile>> E ban(@Nullable String reason, @Nullable Date expires, @Nullable String source, boolean kickPlayer) {
        final E entry = base.ban(reason, expires, source);
        if (kickPlayer && base.isOnline() && base.getPlayer() != null) {
            base.getPlayer().kickPlayer(reason);
        }
        return entry;
    }

    @Override
    public @Nullable <E extends BanEntry<? super PlayerProfile>> E ban(@Nullable String reason, @Nullable Instant expires, @Nullable String source, boolean kickPlayer) {
        final E entry = base.ban(reason, expires, source);
        if (kickPlayer && base.isOnline() && base.getPlayer() != null) {
            base.getPlayer().kickPlayer(reason);
        }
        return entry;
    }

    @Override
    public @Nullable <E extends BanEntry<? super PlayerProfile>> E ban(@Nullable String reason, @Nullable Duration duration, @Nullable String source, boolean kickPlayer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable BanEntry<InetAddress> banIp(@Nullable String reason, @Nullable Date expires, @Nullable String source, boolean kickPlayer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable BanEntry<InetAddress> banIp(@Nullable String reason, @Nullable Instant expires, @Nullable String source, boolean kickPlayer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable BanEntry<InetAddress> banIp(@Nullable String reason, @Nullable Duration duration, @Nullable String source, boolean kickPlayer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PlayerInventory getInventory() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ItemStack getItemInHand() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setItemInHand(final ItemStack is) {
    }

    @Override
    public double getHealth() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setHealth(final double d) {
    }

    @Override
    public void heal(double amount, EntityRegainHealthEvent.RegainReason reason) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAbsorptionAmount() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAbsorptionAmount(double amount) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isInsideVehicle() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean leaveVehicle() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Vehicle getVehicle() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Location getLocation() {
        return location;
    }

    public void setLocation(final Location loc) {
        location = loc;
        world = loc.getWorld();
    }

    @Override
    public World getWorld() {
        return world;
    }

    public void teleportTo(final Location lctn) {
        location = lctn;
        world = location.getWorld();
    }

    public void teleportTo(final Entity entity) {
        teleportTo(entity.getLocation());
    }

    @Override
    public int getEntityId() {
        return -1;
    }

    public BlockFace getFacing() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Pose getPose() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean performCommand(final String string) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getRemainingAir() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setRemainingAir(final int i) {
    }

    @Override
    public int getMaximumAir() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setMaximumAir(final int i) {
    }

    @Override
    public @org.jetbrains.annotations.Nullable ItemStack getItemInUse() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getItemInUseTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setItemInUseTicks(int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NonNegative int getArrowCooldown() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setArrowCooldown(@NonNegative int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NonNegative int getArrowsInBody() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setArrowsInBody(@NonNegative int count, boolean fireEvent) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NonNegative int getBeeStingerCooldown() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setBeeStingerCooldown(@NonNegative int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NonNegative int getBeeStingersInBody() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setBeeStingersInBody(@NonNegative int count) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isSneaking() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSneaking(final boolean bln) {
    }

    @Override
    public void setPose(@NotNull Pose pose, boolean b) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasFixedPose() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull SpawnCategory getSpawnCategory() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isInWorld() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable String getAsString() {
        return "";
    }

    @Override
    public @org.jetbrains.annotations.Nullable EntitySnapshot createSnapshot() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Entity copy() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Entity copy(@NotNull Location location) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void updateInventory() {
    }

    @Override
    public @Nullable GameMode getPreviousGameMode() {
        throw new UnsupportedOperationException();
    }


    @Override
    public void chat(final String string) {
    }

    @Override
    public double getEyeHeight() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getEyeHeight(final boolean bln) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<Block> getLineOfSight(final Set<Material> mat, final int i) {
        return Collections.emptyList();
    }

    @Override
    public Block getTargetBlock(final Set<Material> mat, final int i) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable Block getTargetBlock(int maxDistance, TargetBlockInfo.@NotNull FluidMode fluidMode) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable BlockFace getTargetBlockFace(int maxDistance, TargetBlockInfo.@NotNull FluidMode fluidMode) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable BlockFace getTargetBlockFace(int maxDistance, @NotNull FluidCollisionMode fluidMode) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable TargetBlockInfo getTargetBlockInfo(int maxDistance, TargetBlockInfo.@NotNull FluidMode fluidMode) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable Entity getTargetEntity(int maxDistance, boolean ignoreBlocks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable TargetEntityInfo getTargetEntityInfo(int maxDistance, boolean ignoreBlocks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable RayTraceResult rayTraceEntities(int maxDistance, boolean ignoreBlocks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<Block> getLastTwoTargetBlocks(final Set<Material> mat, final int i) {
        return Collections.emptyList();
    }

    @Override
    public @org.jetbrains.annotations.Nullable Block getTargetBlockExact(int maxDistance, @NotNull FluidCollisionMode fluidCollisionMode) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable RayTraceResult rayTraceBlocks(double maxDistance, @NotNull FluidCollisionMode fluidCollisionMode) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getFireTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setFireTicks(final int i) {
    }

    @Override
    public void setVisualFire(boolean fire) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setVisualFire(@NotNull TriState fire) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isVisualFire() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull TriState getVisualFire() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getFreezeTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getMaxFreezeTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setFreezeTicks(int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isFrozen() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setInvisible(boolean invisible) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isInvisible() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setNoPhysics(boolean noPhysics) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasNoPhysics() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isFreezeTickingLocked() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void lockFreezeTicks(boolean locked) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getMaxFireTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void remove() {
    }

    @Override
    public EntityRemoveEvent.@org.jetbrains.annotations.Nullable Cause getRemoveEventCause() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable RemovalReason getRemovalReason() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Server getServer() {
        return server;
    }

    @Override
    public boolean isPersistent() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPersistent(boolean persistent) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Vector getVelocity() {
        return new Vector(0, 0, 0);
    }

    @Override
    public void setVelocity(final Vector vector) {
    }

    @Override
    public double getHeight() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getWidth() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull BoundingBox getBoundingBox() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void damage(final double d) {
    }

    @Override
    public void damage(final double d, final Entity entity) {
    }

    @Override
    public void damage(double amount, DamageSource damageSource) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void kill(DamageSource damageSource) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Location getEyeLocation() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendRawMessage(final String string) {
    }

    @Override
    public void sendRawMessage(@org.jetbrains.annotations.Nullable UUID sender, @NotNull String message) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Location getCompassTarget() {
        throw new UnsupportedOperationException();
    }

    public @Nullable SocketAddress getSocketAddress() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setCompassTarget(final Location lctn) {
    }

    @Override
    public int getMaximumNoDamageTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setMaximumNoDamageTicks(final int i) {
    }

    @Override
    public double getLastDamage() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setLastDamage(final double d) {
    }

    @Override
    public int getNoDamageTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setNoDamageTicks(final int i) {
    }

    @Override
    public int getNoActionTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setNoActionTicks(int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean teleport(final Location lctn) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean teleport(final Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entity getPassenger() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean setPassenger(final Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<Entity> getPassengers() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addPassenger(final Entity passenger) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removePassenger(final Entity passenger) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isEmpty() {
        return true;
    }

    @Override
    public boolean eject() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull ItemStack getPickItemStack() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void saveData() {
    }

    @Override
    public void loadData() {
    }

    @Override
    public boolean isSleeping() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isClimbing() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getSleepTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Location getPotentialRespawnLocation() {
        return base.getRespawnLocation(true);
    }

    @Override
    public @Nullable FishHook getFishHook() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean sleep(Location location, boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void wakeup(boolean setSpawnLocation) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void startRiptideAttack(int duration, float attackStrength, @Nullable ItemStack attackItem) {
        throw new UnsupportedOperationException();
    }

    public boolean canCriticalAttack(Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Location getBedLocation() {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<Entity> getNearbyEntities(final double d, final double d1, final double d2) {
        return Collections.emptyList();
    }

    @Override
    public boolean isDead() {
        return true;
    }

    @Override
    public float getFallDistance() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setFallDistance(final float f) {
    }

    @Override
    public boolean isSleepingIgnored() {
        return true;
    }

    @Override
    public void setSleepingIgnored(final boolean bln) {
    }

    @Override
    public void incrementStatistic(final Statistic ststc) {
        base.incrementStatistic(ststc);
    }

    @Override
    public void decrementStatistic(final Statistic statistic) throws IllegalArgumentException {
        base.decrementStatistic(statistic);
    }

    @Override
    public void incrementStatistic(final Statistic ststc, final int i) {
        base.incrementStatistic(ststc, i);
    }

    @Override
    public void decrementStatistic(final Statistic statistic, final int i) throws IllegalArgumentException {
        base.decrementStatistic(statistic, i);
    }

    @Override
    public void setStatistic(final Statistic statistic, final int i) throws IllegalArgumentException {
        base.setStatistic(statistic, i);
    }

    @Override
    public int getStatistic(final Statistic statistic) throws IllegalArgumentException {
        return base.getStatistic(statistic);
    }

    @Override
    public void incrementStatistic(final Statistic ststc, final Material mtrl) {
        base.incrementStatistic(ststc, mtrl);
    }

    @Override
    public void decrementStatistic(final Statistic statistic, final Material material) throws IllegalArgumentException {
        base.decrementStatistic(statistic, material);
    }

    @Override
    public int getStatistic(final Statistic statistic, final Material material) throws IllegalArgumentException {
        return base.getStatistic(statistic, material);
    }

    @Override
    public void incrementStatistic(final Statistic ststc, final Material mtrl, final int i) {
        base.incrementStatistic(ststc, mtrl, i);
    }

    @Override
    public void decrementStatistic(final Statistic statistic, final Material material, final int i) throws IllegalArgumentException {
        base.decrementStatistic(statistic, material, i);
    }

    @Override
    public void setStatistic(final Statistic statistic, final Material material, final int i) throws IllegalArgumentException {
        base.setStatistic(statistic, material, i);
    }

    @Override
    public void incrementStatistic(final Statistic statistic, final EntityType entityType) throws IllegalArgumentException {
        base.incrementStatistic(statistic, entityType);
    }

    @Override
    public void decrementStatistic(final Statistic statistic, final EntityType entityType) throws IllegalArgumentException {
        base.decrementStatistic(statistic, entityType);
    }

    @Override
    public int getStatistic(final Statistic statistic, final EntityType entityType) throws IllegalArgumentException {
        return base.getStatistic(statistic, entityType);
    }

    @Override
    public void incrementStatistic(final Statistic statistic, final EntityType entityType, final int i) throws IllegalArgumentException {
        base.incrementStatistic(statistic, entityType, i);
    }

    @Override
    public void decrementStatistic(final Statistic statistic, final EntityType entityType, final int i) {
        base.decrementStatistic(statistic, entityType, i);
    }

    @Override
    public void setStatistic(final Statistic statistic, final EntityType entityType, final int i) {
        base.setStatistic(statistic, entityType, i);
    }

    @Override
    public void sendBlockChange(final Location lctn, final Material mtrl, final byte b) {
    }

    @Override
    public void sendBlockChange(Location loc, BlockData block) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendBlockChanges(Collection<BlockState> blocks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendMultiBlockChange(Map<? extends Position, BlockData> blockChanges) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendBlockDamage(Location loc, float progress, Entity source) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendBlockDamage(Location loc, float progress, int sourceId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendEquipmentChange(LivingEntity entity, EquipmentSlot slot, @Nullable ItemStack item) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendEquipmentChange(LivingEntity entity, Map<EquipmentSlot, @Nullable ItemStack> items) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendSignChange(Location loc, @Nullable List<? extends Component> lines, DyeColor color, boolean hasGlowingText) {
        throw new UnsupportedOperationException();
    }


    @Override
    public EntityDamageEvent getLastDamageCause() {
        throw new UnsupportedOperationException();
    }

    public @org.jetbrains.annotations.Nullable ItemStack getWeapon() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setLastDamageCause(final EntityDamageEvent ede) {
    }

    @Override
    public void playEffect(final Location lctn, final Effect effect, final int i) {
    }

    public boolean sendChunkChange(final Location lctn, final int i, final int i1, final int i2, final byte[] bytes) {
        return true;
    }

    public void sendBlockChange(final Location location, final int i, final byte b) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playNote(final Location lctn, final Instrument i, final Note note) {
    }

    @Override
    public void setPlayerTime(final long l, final boolean bln) {
    }

    @Override
    public long getPlayerTime() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getPlayerTimeOffset() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isPlayerTimeRelative() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void resetPlayerTime() {
    }

    @Override
    public boolean isPermissionSet(final String string) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isPermissionSet(final Permission prmsn) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasPermission(final String string) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasPermission(final Permission prmsn) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PermissionAttachment addAttachment(final Plugin plugin, final String string, final boolean bln) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PermissionAttachment addAttachment(final Plugin plugin) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PermissionAttachment addAttachment(final Plugin plugin, final String string, final boolean bln, final int i) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PermissionAttachment addAttachment(final Plugin plugin, final int i) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void removeAttachment(final PermissionAttachment pa) {
    }

    @Override
    public void recalculatePermissions() {
    }

    @Override
    public Set<PermissionAttachmentInfo> getEffectivePermissions() {
        return Collections.emptySet();
    }

    @Override
    public void sendMap(final MapView mv) {
    }

    @Override
    public void showWinScreen() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasSeenWinScreen() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setHasSeenWinScreen(boolean hasSeenWinScreen) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendActionBar(String message) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendActionBar(char alternateChar, String message) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendActionBar(BaseComponent... message) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPlayerListHeaderFooter(BaseComponent @Nullable [] header, BaseComponent @Nullable [] footer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPlayerListHeaderFooter(@Nullable BaseComponent header, @Nullable BaseComponent footer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setTitleTimes(int fadeInTicks, int stayTicks, int fadeOutTicks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSubtitle(BaseComponent[] subtitle) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSubtitle(BaseComponent subtitle) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void showTitle(@Nullable BaseComponent[] title) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void showTitle(@Nullable BaseComponent title) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void showTitle(@Nullable BaseComponent[] title, @Nullable BaseComponent[] subtitle, int fadeInTicks, int stayTicks, int fadeOutTicks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void showTitle(@Nullable BaseComponent title, @Nullable BaseComponent subtitle, int fadeInTicks, int stayTicks, int fadeOutTicks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendTitle(Title title) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void updateTitle(Title title) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void hideTitle() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendHurtAnimation(float yaw) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendLinks(ServerLinks links) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addCustomChatCompletions(Collection<String> completions) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void removeCustomChatCompletions(Collection<String> completions) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setCustomChatCompletions(Collection<String> completions) {
        throw new UnsupportedOperationException();
    }

    @Override
    public GameMode getGameMode() {
        return GameMode.SURVIVAL;
    }

    @Override
    public void setGameMode(final GameMode gm) {
    }

    @Override
    public int getLevel() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setLevel(final int i) {
    }

    @Override
    public int getTotalExperience() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setTotalExperience(final int i) {
    }

    @Override
    public @Range(from = 0L, to = 2147483647L) int calculateTotalExperiencePoints() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setExperienceLevelAndProgress(@Range(from = 0L, to = 2147483647L) int totalExperience) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getExperiencePointsNeededForNextLevel() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendExperienceChange(float progress) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendExperienceChange(float progress, int level) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getExhaustion() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setExhaustion(final float f) {
    }

    @Override
    public float getSaturation() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSaturation(final float f) {
    }

    @Override
    public int getFoodLevel() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setFoodLevel(final int i) {
    }

    @Override
    public int getSaturatedRegenRate() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSaturatedRegenRate(int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getUnsaturatedRegenRate() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setUnsaturatedRegenRate(int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getStarvationRate() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setStarvationRate(int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Location getLastDeathLocation() {
        return base.getLastDeathLocation();
    }

    @Override
    public org.bukkit.persistence.PersistentDataContainer getPersistentDataContainer() {
        final Player player = base.getPlayer();
        if (player == null) {
            throw new UnsupportedOperationException();
        }
        return player.getPersistentDataContainer();
    }

    @Override
    public void setLastDeathLocation(@Nullable Location location) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Firework fireworkBoost(ItemStack boosterItem) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isSprinting() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSprinting(final boolean bln) {
    }

    @Override
    public String getPlayerListName() {
        return name;
    }

    @Override
    public void setPlayerListName(final String name) {
    }

    @Override
    public int getPlayerListOrder() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPlayerListOrder(int order) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable String getPlayerListHeader() {
        return "";
    }

    @Override
    public @Nullable String getPlayerListFooter() {
        return "";
    }

    @Override
    public void setPlayerListHeader(@Nullable String header) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPlayerListFooter(@Nullable String footer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPlayerListHeaderFooter(@Nullable String header, @Nullable String footer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getTicksLived() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setTicksLived(final int i) {
    }

    @Override
    public double getMaxHealth() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setMaxHealth(final double i) {
    }

    @Override
    public int getExpCooldown() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setExpCooldown(int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void giveExp(int amount, boolean applyMending) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int applyMending(int amount) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getExp() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setExp(final float f) {
    }

    @Override
    public boolean teleport(final Location lctn, final TeleportCause tc) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean teleport(final Entity entity, final TeleportCause tc) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull CompletableFuture<Boolean> teleportAsync(@NotNull Location loc, @NotNull TeleportCause cause, @NotNull TeleportFlag @NotNull ... teleportFlags) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Player getKiller() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setKiller(@org.jetbrains.annotations.Nullable Player killer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendPluginMessage(final Plugin plugin, final String string, final byte[] bytes) {
    }

    @Override
    public Set<String> getListeningPluginChannels() {
        return Collections.emptySet();
    }

    @Override
    public boolean getAllowFlight() {
        return allowFlight;
    }

    @Override
    public void setAllowFlight(final boolean bln) {
        allowFlight = bln;
    }

    @Override
    public void setFlyingFallDamage(TriState flyingFallDamage) {
        throw new UnsupportedOperationException();
    }

    @Override
    public TriState hasFlyingFallDamage() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void resetFlyingTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setRespawnLocation(@Nullable Location location, boolean force) {
        throw new UnsupportedOperationException();

    }

    @Override
    public Collection<EnderPearl> getEnderPearls() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Input getCurrentInput() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playEffect(final EntityEffect ee) {
    }

    @Override
    public void hidePlayer(final Player player) {
    }

    @Override
    public void showPlayer(final Player player) {
    }

    @Override
    public boolean canSee(final Player player) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void hideEntity(Plugin plugin, Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void showEntity(Plugin plugin, Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean canSee(Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isListed(Player other) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean unlistPlayer(Player other) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean listPlayer(Player other) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addPotionEffect(final PotionEffect pe) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addPotionEffects(final Collection<PotionEffect> clctn) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasPotionEffect(final PotionEffectType pet) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PotionEffect getPotionEffect(final PotionEffectType type) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void removePotionEffect(final PotionEffectType pet) {
    }

    @Override
    public Collection<PotionEffect> getActivePotionEffects() {
        return Collections.emptyList();
    }

    @Override
    public boolean clearActivePotionEffects() {
        throw new UnsupportedOperationException();
    }

    @Override
    public EntityType getType() {
        return EntityType.PLAYER;
    }

    @Override
    public @NotNull SoundCategory getSoundCategory() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Sound getSwimSound() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Sound getSwimSplashSound() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Sound getSwimHighSpeedSplashSound() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> void playEffect(final Location lctn, final Effect effect, final T t) {
    }

    @Override
    public boolean breakBlock(Block block) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean setWindowProperty(final Property prprt, final int i) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getEnchantmentSeed() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setEnchantmentSeed(int seed) {
        throw new UnsupportedOperationException();
    }

    @Override
    public InventoryView getOpenInventory() {
        throw new UnsupportedOperationException();
    }

    @Override
    public InventoryView openInventory(final Inventory invntr) {
        throw new UnsupportedOperationException();
    }

    @Override
    public InventoryView openWorkbench(final Location lctn, final boolean bln) {
        throw new UnsupportedOperationException();
    }

    @Override
    public InventoryView openEnchanting(final Location lctn, final boolean bln) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void openInventory(final InventoryView iv) {
    }

    @Override
    public InventoryView openMerchant(final Merchant merchant, final boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable InventoryView openAnvil(@Nullable Location location, boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable InventoryView openCartographyTable(@Nullable Location location, boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable InventoryView openGrindstone(@Nullable Location location, boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable InventoryView openLoom(@Nullable Location location, boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable InventoryView openSmithingTable(@Nullable Location location, boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable InventoryView openStonecutter(@Nullable Location location, boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void closeInventory(InventoryCloseEvent.Reason reason) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ItemStack getItemOnCursor() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setItemOnCursor(final ItemStack is) {
    }

    @Override
    public boolean hasCooldown(final Material material) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getCooldown(final Material material) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setHurtDirection(float hurtDirection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void swingHand(@NotNull EquipmentSlot equipmentSlot, @NotNull SwingAnimation swingAnimation) {
        throw new UnsupportedOperationException();
    }


    @Override
    public void knockback(double strength, double directionX, double directionZ) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void broadcastSlotBreak(@NotNull EquipmentSlot slot) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void broadcastSlotBreak(@NotNull EquipmentSlot slot, @NotNull Collection<Player> players) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull ItemStack damageItemStack(@NotNull ItemStack stack, int amount) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void damageItemStack(@NotNull EquipmentSlot slot, int amount) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getBodyYaw() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setBodyYaw(float bodyYaw) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean canUseEquipmentSlot(@NotNull EquipmentSlot slot) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull CombatTracker getCombatTracker() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setWaypointStyle(@org.jetbrains.annotations.Nullable Key key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setWaypointColor(@org.jetbrains.annotations.Nullable Color color) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Key getWaypointStyle() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable Color getWaypointColor() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isDeeplySleeping() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasCooldown(ItemStack item) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getCooldown(ItemStack item) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setCooldown(ItemStack item, int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getCooldown(Key cooldownGroup) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setCooldown(Key cooldownGroup, int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setMetadata(final String string, final MetadataValue mv) {
    }

    @Override
    public List<MetadataValue> getMetadata(final String string) {
        return Collections.emptyList();
    }

    @Override
    public boolean hasMetadata(final String string) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void removeMetadata(final String string, final Plugin plugin) {
    }

    @Override
    public boolean isConversing() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void acceptConversationInput(final String string) {
    }

    @Override
    public boolean beginConversation(final Conversation c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void abandonConversation(final Conversation c) {
    }

    @Override
    public void sendMessage(final String[] strings) {
    }

    @Override
    public void sendMessage(@org.jetbrains.annotations.Nullable UUID uuid, @NotNull String s) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendMessage(@org.jetbrains.annotations.Nullable UUID uuid, @NotNull String... strings) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isBlocking() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isHandRaised() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isJumping() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setJumping(boolean jumping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playPickupItemAnimation(@NotNull Item item, int quantity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getHurtDirection() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void abandonConversation(final Conversation arg0, final ConversationAbandonedEvent arg1) {
    }

    @Override
    public boolean isFlying() {
        return isFlying;
    }

    @Override
    public void setFlying(final boolean arg0) {
        isFlying = arg0;
    }

    @Override
    public int getExpToLevel() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Entity releaseLeftShoulderEntity() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Entity releaseRightShoulderEntity() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAttackCooldown() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int discoverRecipes(Collection<NamespacedKey> recipes) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int undiscoverRecipes(Collection<NamespacedKey> recipes) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasDiscoveredRecipe(NamespacedKey recipe) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<NamespacedKey> getDiscoveredRecipes() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entity getShoulderEntityLeft() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setShoulderEntityLeft(final Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entity getShoulderEntityRight() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setShoulderEntityRight(final Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasLineOfSight(final Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasLineOfSight(@NotNull Location location) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isValid() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getFlySpeed() {
        return 0.1f;
    }

    @Override
    public void setFlySpeed(final float value) throws IllegalArgumentException {
    }

    @Override
    public float getWalkSpeed() {
        return 0.2f;
    }

    @Override
    public void setWalkSpeed(final float value) throws IllegalArgumentException {
    }

    @Override
    public Inventory getEnderChest() {
        throw new UnsupportedOperationException();
    }

    @Override
    public MainHand getMainHand() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void giveExpLevels(final int i) {
    }

    @Override
    public EntityEquipment getEquipment() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getCanPickupItems() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setCanPickupItems(final boolean bln) {
    }

    @Override
    public Location getLocation(final Location lctn) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setResourcePack(String url, byte @Nullable [] hash, @Nullable String prompt, boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setResourcePack(UUID id, String url, byte @Nullable [] hash, @Nullable String prompt, boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setResourcePack(UUID uuid, String url, byte @Nullable [] hash, @Nullable Component prompt, boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PlayerResourcePackStatusEvent.@Nullable Status getResourcePackStatus() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addResourcePack(UUID id, String url, byte @Nullable [] hash, @Nullable String prompt, boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void removeResourcePack(UUID id) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void removeResourcePacks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void resetMaxHealth() {
    }

    @Override
    public @org.jetbrains.annotations.Nullable Component customName() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void customName(@org.jetbrains.annotations.Nullable Component component) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getCustomName() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setCustomName(final String string) {
    }

    @Override
    public boolean isCustomNameVisible() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setVisibleByDefault(boolean b) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isVisibleByDefault() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Set<Player> getTrackedBy() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isTrackedBy(@NotNull Player player) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setCustomNameVisible(final boolean bln) {
    }

    @Override
    public boolean isGlowing() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setGlowing(final boolean flag) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setInvulnerable(final boolean flag) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getInvulnerableTime() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setInvulnerableTime(@NonNegative int i) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isMarkedInvulnerable() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isInvulnerableTo(@NotNull DamageSource damageSource) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isSilent() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSilent(final boolean flag) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasGravity() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setGravity(final boolean gravity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getDefaultGravity() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getGravity() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAirDrag() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getPortalCooldown() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPortalCooldown(final int cooldown) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<String> getScoreboardTags() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addScoreboardTag(final String tag) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeScoreboardTag(final String tag) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PistonMoveReaction getPistonMoveReaction() {
        throw new UnsupportedOperationException();
    }

    @Override
    public WeatherType getPlayerWeather() {
        throw new UnsupportedOperationException(); // per player weather, null means default anyways
    }

    @Override
    public void setPlayerWeather(final WeatherType arg0) {
    }

    @Override
    public void resetPlayerWeather() {
    }

    @Override
    public boolean isOnGround() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isInWater() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Scoreboard getScoreboard() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setScoreboard(final Scoreboard scrbrd) throws IllegalArgumentException, IllegalStateException {
    }

    @Override
    public @Nullable WorldBorder getWorldBorder() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setWorldBorder(@Nullable WorldBorder border) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendHealthUpdate(double health, int foodLevel, float saturation) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendHealthUpdate() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playSound(final Location location, final Sound sound, final SoundCategory category, final float volume, final float pitch) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playSound(final Location location, final String sound, final SoundCategory category, final float volume, final float pitch) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playSound(Location location, Sound sound, SoundCategory category, float volume, float pitch, long seed) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playSound(Location location, String sound, SoundCategory category, float volume, float pitch, long seed) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playSound(Entity entity, Sound sound, SoundCategory category, float volume, float pitch) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playSound(Entity entity, String sound, SoundCategory category, float volume, float pitch) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playSound(Entity entity, Sound sound, SoundCategory category, float volume, float pitch, long seed) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playSound(Entity entity, String sound, SoundCategory category, float volume, float pitch, long seed) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void stopSound(final String sound, final SoundCategory category) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void stopSound(SoundCategory category) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void stopAllSounds() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isHealthScaled() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setHealthScaled(final boolean arg0) {
    }

    @Override
    public double getHealthScale() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setHealthScale(final double arg0) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isLeashed() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entity getLeashHolder() throws IllegalStateException {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean setLeashHolder(final Entity arg0) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isGliding() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setGliding(final boolean gliding) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isSwimming() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSwimming(boolean swimming) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isRiptiding() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setRiptiding(boolean riptiding) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAI(final boolean ai) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasAI() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void attack(@NotNull Entity target) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void swingMainHand() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void swingOffHand() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playHurtAnimation(float yaw) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isCollidable() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Set<UUID> getCollidableExemptions() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable <T> T getMemory(@NotNull MemoryKey<T> memoryKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> void setMemory(@NotNull MemoryKey<T> memoryKey, @Nullable T memoryValue) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getSoundVolume() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getSoundPitch() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable Sound getHurtSound() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable Sound getHurtSound(@NotNull DamageSource damageSource) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable Sound getDeathSound() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Sound getFallDamageSound(int fallHeight) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Sound getFallDamageSoundSmall() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Sound getFallDamageSoundBig() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Sound getDrinkingSound(@NotNull ItemStack itemStack) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Sound getEatingSound(@NotNull ItemStack itemStack) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean canBreatheUnderwater() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull EntityCategory getCategory() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getSidewaysMovement() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getUpwardsMovement() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getForwardsMovement() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void startUsingItem(@NotNull EquipmentSlot hand) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void completeUsingActiveItem() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull ItemStack getActiveItem() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clearActiveItem() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getActiveItemRemainingTime() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setActiveItemRemainingTime(@Range(from = 0L, to = 2147483647L) int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasActiveItem() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getActiveItemUsedTime() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull EquipmentSlot getActiveItemHand() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setCollidable(final boolean collidable) {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T extends Projectile> T launchProjectile(Class<? extends T> aClass, @Nullable Vector vector, @Nullable Consumer<? super T> consumer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendSignChange(Location loc, @Nullable String @Nullable [] lines, DyeColor color, boolean hasGlowingText) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendBlockUpdate(Location loc, TileState tileState) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendPotionEffectChange(LivingEntity entity, PotionEffect effect) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendPotionEffectChangeRemove(LivingEntity entity, PotionEffectType type) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getLastLogin() {
        return base.getLastLogin();
    }

    @Override
    public long getLastSeen() {
        return base.getLastSeen();
    }

    @Override
    public @Nullable Location getRespawnLocation(boolean loadLocationAndValidate) {
        return base.getRespawnLocation(loadLocationAndValidate);
    }

    @Override
    public @UnmodifiableView @NonNull Iterable<? extends BossBar> activeBossBars() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Component displayName() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void displayName(@Nullable Component displayName) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = base.getName();
        if (this.name == null) {
            this.name = name;
        }
    }

    @Override
    public UUID getUniqueId() {
        return base.getUniqueId();
    }

    @Override
    public boolean isOp() {
        return base.isOp();
    }

    @Override
    public void setOp(final boolean value) {
        base.setOp(value);
    }

    @Override
    public boolean isOnline() {
        return base.isOnline();
    }

    @Override
    public boolean isConnected() {
        return base.isConnected();
    }

    @Override
    public boolean isBanned() {
        if (base.getName() == null && getName() != null) {
            return server.getBanList(BanList.Type.NAME).isBanned(getName());
        }
        return base.isBanned();
    }

    @Override
    public @Nullable <E extends BanEntry<? super PlayerProfile>> E ban(@Nullable String reason, @Nullable Date expires, @Nullable String source) {
        return base.ban(reason, expires, source);
    }

    @Override
    public @Nullable <E extends BanEntry<? super PlayerProfile>> E ban(@Nullable String reason, @Nullable Instant expires, @Nullable String source) {
        return base.ban(reason, expires, source);
    }

    @Override
    public @Nullable <E extends BanEntry<? super PlayerProfile>> E ban(@Nullable String reason, @Nullable Duration duration, @Nullable String source) {
        return base.ban(reason, duration, source);
    }

    @Override
    public boolean isWhitelisted() {
        return base.isWhitelisted();
    }

    @Override
    public void setWhitelisted(final boolean value) {
        base.setWhitelisted(value);
    }

    @Override
    public Player getPlayer() {
        return base.getPlayer();
    }

    @Override
    public long getFirstPlayed() {
        return base.getFirstPlayed();
    }

    @Override
    public long getLastPlayed() {
        return base.getLastPlayed();
    }

    @Override
    public boolean hasPlayedBefore() {
        return base.hasPlayedBefore();
    }

    @Override
    public Map<String, Object> serialize() {
        return base.serialize();
    }

    @Override
    public Entity getSpectatorTarget() {
        return requireOnlinePlayer().getSpectatorTarget();
    }

    @Override
    public void setSpectatorTarget(final Entity entity) {
        requireOnlinePlayer().setSpectatorTarget(entity);
    }

    @Override
    public void resetTitle() {
        requireOnlinePlayer().resetTitle();
    }

    @Override
    public <T> void spawnParticle(Particle particle, double v, double v1, double v2, int i, double v3, double v4, double v5, double v6, double v7, double v8, @Nullable T t, boolean b, Particle.RandomizationType randomizationType) {
        requireOnlinePlayer().spawnParticle(particle, v, v1, v2, i, v3, v4, v5, v6, v7, v8, t, b, randomizationType);
    }

    @Override
    public AdvancementProgress getAdvancementProgress(final Advancement advancement) {
        return requireOnlinePlayer().getAdvancementProgress(advancement);
    }

    @Override
    public int getClientViewDistance() {
        return requireOnlinePlayer().getClientViewDistance();
    }

    @Override
    public Locale locale() {
        return requireOnlinePlayer().locale();
    }

    @Override
    public int getPing() {
        return requireOnlinePlayer().getPing();
    }

    @Override
    public String getLocale() {
        return requireOnlinePlayer().getLocale();
    }

    @Override
    public boolean getAffectsSpawning() {
        return requireOnlinePlayer().getAffectsSpawning();
    }

    @Override
    public void setAffectsSpawning(boolean affects) {
        requireOnlinePlayer().setAffectsSpawning(affects);
    }

    @Override
    public int getViewDistance() {
        return requireOnlinePlayer().getViewDistance();
    }

    @Override
    public void setViewDistance(int viewDistance) {
        requireOnlinePlayer().setViewDistance(viewDistance);
    }

    @Override
    public int getSimulationDistance() {
        return requireOnlinePlayer().getSimulationDistance();
    }

    @Override
    public void setSimulationDistance(int simulationDistance) {
        requireOnlinePlayer().setSimulationDistance(simulationDistance);
    }

    @Override
    public int getSendViewDistance() {
        return requireOnlinePlayer().getSendViewDistance();
    }

    @Override
    public void setSendViewDistance(int viewDistance) {
        requireOnlinePlayer().setSendViewDistance(viewDistance);
    }

    @Override
    public void updateCommands() {
        requireOnlinePlayer().updateCommands();
    }

    @Override
    public void openBook(ItemStack book) {
        requireOnlinePlayer().openBook(book);
    }

    @Override
    public void openSign(Sign sign, Side side) {
        requireOnlinePlayer().openSign(sign, side);
    }

    @Override
    public boolean dropItem(boolean dropAll) {
        return requireOnlinePlayer().dropItem(dropAll);
    }

    @Override
    public @Nullable Item dropItem(int slot, int amount, boolean throwRandomly, @Nullable Consumer<Item> entityOperation) {
        return requireOnlinePlayer().dropItem(slot, amount, throwRandomly, entityOperation);
    }

    @Override
    public @Nullable Item dropItem(EquipmentSlot slot, int amount, boolean throwRandomly, @Nullable Consumer<Item> entityOperation) {
        return requireOnlinePlayer().dropItem(slot, amount, throwRandomly, entityOperation);
    }

    @Override
    public @Nullable Item dropItem(ItemStack itemStack, boolean throwRandomly, @Nullable Consumer<Item> entityOperation) {
        return requireOnlinePlayer().dropItem(itemStack, throwRandomly, entityOperation);
    }

    @Override
    public void openVirtualSign(Position block, Side side) {
        requireOnlinePlayer().openVirtualSign(block, side);
    }

    @Override
    public void showDemoScreen() {
        requireOnlinePlayer().showDemoScreen();
    }

    @Override
    public boolean isAllowingServerListings() {
        return requireOnlinePlayer().isAllowingServerListings();
    }

    @Override
    public PlayerProfile getPlayerProfile() {
        return base.getPlayerProfile();
    }

    @Override
    public void setPlayerProfile(PlayerProfile profile) {
        requireOnlinePlayer().setPlayerProfile(profile);

    }

    @Override
    public float getCooldownPeriod() {
        return requireOnlinePlayer().getCooldownPeriod();
    }

    @Override
    public float getCooledAttackStrength(float adjustTicks) {
        return requireOnlinePlayer().getCooledAttackStrength(adjustTicks);
    }

    @Override
    public void resetCooldown() {
        requireOnlinePlayer().resetCooldown();
    }

    @Override
    public <T> T getClientOption(ClientOption<T> option) {
        return requireOnlinePlayer().getClientOption(option);
    }

    @Override
    public void sendOpLevel(byte level) {
        requireOnlinePlayer().sendOpLevel(level);
    }

    @Override
    public void addAdditionalChatCompletions(Collection<String> completions) {
        requireOnlinePlayer().addAdditionalChatCompletions(completions);
    }

    @Override
    public void removeAdditionalChatCompletions(Collection<String> completions) {
        requireOnlinePlayer().removeAdditionalChatCompletions(completions);
    }

    @Override
    public @Nullable String getClientBrandName() {
        return requireOnlinePlayer().getClientBrandName();
    }

    @Override
    public void setRotation(float yaw, float pitch) {
        requireOnlinePlayer().setRotation(yaw, pitch);
    }

    @Override
    public void setRotation(Angle yaw, Angle pitch) {
        requireOnlinePlayer().setRotation(yaw, pitch);
    }

    @Override
    public boolean teleport(@NotNull Location location, @NotNull TeleportCause cause, @NotNull TeleportFlag @NotNull ... teleportFlags) {
        return requireOnlinePlayer().teleport(location, cause, teleportFlags);
    }

    @Override
    public void lookAt(double x, double y, double z, @NotNull LookAnchor entityAnchor) {
        requireOnlinePlayer().lookAt(x, y, z, entityAnchor);
    }

    @Override
    public void lookAt(Entity entity, LookAnchor playerAnchor, LookAnchor entityAnchor) {
        requireOnlinePlayer().lookAt(entity, playerAnchor, entityAnchor);
    }

    @Override
    public void showElderGuardian(boolean silent) {
        requireOnlinePlayer().showElderGuardian(silent);
    }

    @Override
    public int getWardenWarningCooldown() {
        return requireOnlinePlayer().getWardenWarningCooldown();
    }

    @Override
    public void setWardenWarningCooldown(int cooldown) {
        requireOnlinePlayer().setWardenWarningCooldown(cooldown);
    }

    @Override
    public int getWardenTimeSinceLastWarning() {
        return requireOnlinePlayer().getWardenTimeSinceLastWarning();
    }

    @Override
    public void setWardenTimeSinceLastWarning(int time) {
        requireOnlinePlayer().setWardenTimeSinceLastWarning(time);
    }

    @Override
    public int getWardenWarningLevel() {
        return requireOnlinePlayer().getWardenWarningLevel();
    }

    @Override
    public void setWardenWarningLevel(int warningLevel) {
        requireOnlinePlayer().setWardenWarningLevel(warningLevel);
    }

    @Override
    public void increaseWardenWarningLevel() {
        requireOnlinePlayer().increaseWardenWarningLevel();
    }

    @Override
    public Duration getIdleDuration() {
        return requireOnlinePlayer().getIdleDuration();
    }

    @Override
    public void resetIdleDuration() {
        requireOnlinePlayer().resetIdleDuration();
    }

    @Override
    public @Unmodifiable Set<Long> getSentChunkKeys() {
        return requireOnlinePlayer().getSentChunkKeys();
    }

    @Override
    public @Unmodifiable Set<Chunk> getSentChunks() {
        return requireOnlinePlayer().getSentChunks();
    }

    @Override
    public boolean isChunkSent(long chunkKey) {
        return requireOnlinePlayer().isChunkSent(chunkKey);
    }

    @Override
    public Spigot spigot() {
        return requireOnlinePlayer().spigot();
    }

    @Override
    public @NotNull Component name() {
        return requireOnlinePlayer().name();
    }

    @Override
    public @NotNull Component teamDisplayName() {
        return requireOnlinePlayer().teamDisplayName();
    }

    @Override
    public @org.jetbrains.annotations.Nullable Location getOrigin() {
        return requireOnlinePlayer().getOrigin();
    }

    @Override
    public boolean fromMobSpawner() {
        return requireOnlinePlayer().fromMobSpawner();
    }

    @Override
    public CreatureSpawnEvent.@org.jetbrains.annotations.Nullable SpawnReason getEntitySpawnReason() {
        return requireOnlinePlayer().getEntitySpawnReason();
    }

    @Override
    public boolean isUnderWater() {
        return requireOnlinePlayer().isUnderWater();
    }

    @Override
    public boolean isInRain() {
        return requireOnlinePlayer().isInRain();
    }

    @Override
    public boolean isInLava() {
        return requireOnlinePlayer().isInLava();
    }

    @Override
    public boolean isTicking() {
        return requireOnlinePlayer().isTicking();
    }

    @Override
    public @NotNull Set<Player> getTrackedPlayers() {
        return requireOnlinePlayer().getTrackedPlayers();
    }

    @Override
    public boolean spawnAt(@NotNull Location location, CreatureSpawnEvent.@NotNull SpawnReason spawnReason) {
        return requireOnlinePlayer().spawnAt(location, spawnReason);
    }

    @Override
    public boolean isInPowderedSnow() {
        return requireOnlinePlayer().isInPowderedSnow();
    }

    @Override
    public double getX() {
        return location.getX();
    }

    @Override
    public double getY() {
        return location.getY();
    }

    @Override
    public double getZ() {
        return location.getZ();
    }

    @Override
    public float getPitch() {
        return location.getPitch();
    }

    @Override
    public float getYaw() {
        return location.getYaw();
    }

    @Override
    public boolean collidesAt(@NotNull Location location) {
        return requireOnlinePlayer().collidesAt(location);
    }

    @Override
    public boolean wouldCollideUsing(@NotNull BoundingBox boundingBox) {
        return requireOnlinePlayer().wouldCollideUsing(boundingBox);
    }

    @Override
    public @NotNull EntityScheduler getScheduler() {
        return requireOnlinePlayer().getScheduler();
    }

    @Override
    public @NotNull String getScoreboardEntryName() {
        return requireOnlinePlayer().getScoreboardEntryName();
    }

    @Override
    public void broadcastHurtAnimation(@NotNull Collection<Player> collection) {
        requireOnlinePlayer().broadcastHurtAnimation(collection);
    }

    @Override
    public boolean isAlliedTo(@NotNull Entity entity) {
        return requireOnlinePlayer().isAlliedTo(entity);
    }

    @Override
    public @NotNull @UnmodifiableView Map<Key, Predicate<Entity>> getAdditionalAlliedRules() {
        return requireOnlinePlayer().getAdditionalAlliedRules();
    }

    @Override
    public void addAdditionalAlliedRule(@NotNull Key key, @NotNull Predicate<Entity> predicate) {
        requireOnlinePlayer().addAdditionalAlliedRule(key, predicate);
    }

    @Override
    public void removeAdditionalAlliedRule(@NotNull Key key) {
        requireOnlinePlayer().removeAdditionalAlliedRule(key);
    }

    @Override
    public void removeAdditionalAlliedRule(@NotNull Namespaced namespaced) {
        requireOnlinePlayer().removeAdditionalAlliedRule(namespaced);
    }

    @Override
    public void sendEntityEffect(EntityEffect effect, Entity target) {
        requireOnlinePlayer().sendEntityEffect(effect, target);
    }

    @Override
    public PlayerGiveResult give(Collection<ItemStack> items, boolean dropIfFull) {
        return requireOnlinePlayer().give(items, dropIfFull);
    }

    @Override
    public int getDeathScreenScore() {
        return requireOnlinePlayer().getDeathScreenScore();
    }

    @Override
    public void setDeathScreenScore(int score) {
        requireOnlinePlayer().setDeathScreenScore(score);
    }

    @Override
    public PlayerGameConnection getConnection() {
        return requireOnlinePlayer().getConnection();
    }

    @Override
    public void unsetFixedPose() {
        requireOnlinePlayer().unsetFixedPose();
    }

    @Override
    public PlayerPostEffects postEffects() {
        return requireOnlinePlayer().postEffects();
    }


    @Override
    public void sendTitle(final String title, final String subtitle) {
        requireOnlinePlayer().sendTitle(title, subtitle);
    }

    @Override
    public void sendTitle(final String title, final String subtitle, final int fadeIn, final int stay, final int fadeOut) {
        requireOnlinePlayer().sendTitle(title, subtitle, fadeIn, stay, fadeOut);
    }

    @Override
    public AttributeInstance getAttribute(final Attribute attribute) {
        return requireOnlinePlayer().getAttribute(attribute);
    }

    @Override
    public void registerAttribute(@NotNull Attribute attribute) {
        requireOnlinePlayer().registerAttribute(attribute);
    }

    @Override
    public TriState getFrictionState() {
        return requireOnlinePlayer().getFrictionState();
    }

    @Override
    public void setFrictionState(TriState triState) {
        requireOnlinePlayer().setFrictionState(triState);
    }

    @Override
    public @Nullable <T> T getData(DataComponentType.Valued<T> valued) {
        return requireOnlinePlayer().getData(valued);
    }

    @Override
    public @Nullable <T> T getDataOrDefault(DataComponentType.Valued<? extends T> valued, @Nullable T t) {
        return requireOnlinePlayer().getDataOrDefault(valued, t);
    }

    @Override
    public boolean hasData(DataComponentType dataComponentType) {
        return requireOnlinePlayer().hasData(dataComponentType);
    }

    @Override
    public net.kyori.adventure.sound.Sound.Source soundSource() {
        return requireOnlinePlayer().soundSource();
    }
}
