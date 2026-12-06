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
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.*;
import org.bukkit.map.MapView;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.persistence.PersistentDataContainer;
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

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class UUIDPlayer implements Player {
    private final UUID uuid;

    public UUIDPlayer(UUID uuid) {
        this.uuid = uuid;
    }

    @Override
    public @NonNull UUID getUniqueId() {
        return uuid;
    }

    @Override
    public boolean isOnline() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isConnected() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @UnmodifiableView @NonNull Iterable<? extends BossBar> activeBossBars() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NonNull Component displayName() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void displayName(@Nullable Component component) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NonNull String getName() {
        return uuid.toString();
    }

    @Override
    public @NonNull Server getServer() {
        return Bukkit.getServer();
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
    public @NonNull String getDisplayName() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setDisplayName(String name) {
        throw new UnsupportedOperationException();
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
    public @NonNull String getPlayerListName() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPlayerListName(String name) {
        throw new UnsupportedOperationException();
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
    public void setCompassTarget(Location loc) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NonNull Location getCompassTarget() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable SocketAddress getSocketAddress() {
        return null;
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
    public boolean isConversing() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void acceptConversationInput(String input) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean beginConversation(Conversation conversation) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void abandonConversation(Conversation conversation) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void abandonConversation(Conversation conversation, ConversationAbandonedEvent details) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendRawMessage(String message) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendRawMessage(@org.jetbrains.annotations.Nullable UUID sender, @NotNull String message) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void kickPlayer(String message) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void kick(@Nullable Component component, PlayerKickEvent.@NonNull Cause cause) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable <E extends BanEntry<? super PlayerProfile>> E ban(@Nullable String reason, @Nullable Date expires, @Nullable String source, boolean kickPlayer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable <E extends BanEntry<? super PlayerProfile>> E ban(@Nullable String reason, @Nullable Instant expires, @Nullable String source, boolean kickPlayer) {
        throw new UnsupportedOperationException();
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
    public void chat(String msg) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean performCommand(String command) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isSneaking() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSneaking(boolean sneak) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPose(@NotNull Pose pose, boolean fixed) {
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
    public @NotNull Entity copy(@NotNull Location to) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isSprinting() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSprinting(boolean sprinting) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void saveData() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void loadData() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSleepingIgnored(boolean isSleeping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isSleepingIgnored() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playNote(Location loc, Instrument instrument, Note note) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playSound(Location location, Sound sound, SoundCategory category, float volume, float pitch) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playSound(Location location, String sound, SoundCategory category, float volume, float pitch) {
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
    public void stopSound(String sound, @Nullable SoundCategory category) {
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
    public void playEffect(Location loc, Effect effect, int data) {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> void playEffect(Location loc, Effect effect, T data) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean breakBlock(Block block) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendBlockChange(Location loc, Material material, byte data) {
        throw new UnsupportedOperationException();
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
    public void sendMap(MapView map) {
        throw new UnsupportedOperationException();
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
    public void updateInventory() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable GameMode getPreviousGameMode() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void incrementStatistic(Statistic statistic) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void decrementStatistic(Statistic statistic) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void incrementStatistic(Statistic statistic, int amount) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void decrementStatistic(Statistic statistic, int amount) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setStatistic(Statistic statistic, int newValue) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getStatistic(Statistic statistic) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void incrementStatistic(Statistic statistic, Material material) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void decrementStatistic(Statistic statistic, Material material) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getStatistic(Statistic statistic, Material material) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void incrementStatistic(Statistic statistic, Material material, int amount) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void decrementStatistic(Statistic statistic, Material material, int amount) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setStatistic(Statistic statistic, Material material, int newValue) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void incrementStatistic(Statistic statistic, EntityType entityType) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void decrementStatistic(Statistic statistic, EntityType entityType) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getStatistic(Statistic statistic, EntityType entityType) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void incrementStatistic(Statistic statistic, EntityType entityType, int amount) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void decrementStatistic(Statistic statistic, EntityType entityType, int amount) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setStatistic(Statistic statistic, EntityType entityType, int newValue) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPlayerTime(long time, boolean relative) {
        throw new UnsupportedOperationException();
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
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPlayerWeather(WeatherType type) {
        throw new UnsupportedOperationException();
    }

    @Override
    public WeatherType getPlayerWeather() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void resetPlayerWeather() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void giveExp(int amount) {
        throw new UnsupportedOperationException();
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
    public void giveExpLevels(int amount) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getExp() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setExp(float exp) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getLevel() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setLevel(int level) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getTotalExperience() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setTotalExperience(int exp) {
        throw new UnsupportedOperationException();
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
    public void setExhaustion(float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getSaturation() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSaturation(float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getFoodLevel() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setFoodLevel(int value) {
        throw new UnsupportedOperationException();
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
        throw new UnsupportedOperationException();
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
    public boolean isBanned() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable <E extends BanEntry<? super PlayerProfile>> E ban(@Nullable String reason, @Nullable Date expires, @Nullable String source) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable <E extends BanEntry<? super PlayerProfile>> E ban(@Nullable String reason, @Nullable Instant expires, @Nullable String source) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable <E extends BanEntry<? super PlayerProfile>> E ban(@Nullable String reason, @Nullable Duration duration, @Nullable String source) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isWhitelisted() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setWhitelisted(boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Player getPlayer() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getFirstPlayed() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getLastPlayed() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasPlayedBefore() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getLastLogin() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getLastSeen() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Location getRespawnLocation(boolean loadLocationAndValidate) {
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
    public boolean getAllowFlight() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAllowFlight(boolean flight) {
        throw new UnsupportedOperationException();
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
    public void hidePlayer(Player player) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void showPlayer(Player player) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean canSee(Player player) {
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
    public boolean isFlying() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setFlying(boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setFlySpeed(float value) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setWalkSpeed(float value) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getFlySpeed() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getWalkSpeed() {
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
    public Scoreboard getScoreboard() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setScoreboard(Scoreboard scoreboard) throws IllegalArgumentException, IllegalStateException {
        throw new UnsupportedOperationException();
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
    public boolean isHealthScaled() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setHealthScaled(boolean scale) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setHealthScale(double scale) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getHealthScale() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entity getSpectatorTarget() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSpectatorTarget(Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendTitle(String title, String subtitle) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendTitle(@Nullable String title, @Nullable String subtitle, int fadeIn, int stay, int fadeOut) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void resetTitle() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> void spawnParticle(Particle particle, double x, double y, double z, int count, double offsetX, double offsetY, double offsetZ, double speedX, double speedY, double speedZ, @Nullable T data, boolean force, Particle.RandomizationType randomizationType) {
        throw new UnsupportedOperationException();
    }

    @Override
    public AdvancementProgress getAdvancementProgress(Advancement advancement) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getClientViewDistance() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Locale locale() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getPing() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getLocale() {
        return "";
    }

    @Override
    public boolean getAffectsSpawning() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAffectsSpawning(boolean affects) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getViewDistance() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setViewDistance(int viewDistance) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getSimulationDistance() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSimulationDistance(int simulationDistance) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getSendViewDistance() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSendViewDistance(int viewDistance) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void updateCommands() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void openBook(ItemStack book) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void openSign(Sign sign, Side side) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean dropItem(boolean dropAll) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Item dropItem(int slot, int amount, boolean throwRandomly, @Nullable Consumer<Item> entityOperation) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Item dropItem(EquipmentSlot slot, int amount, boolean throwRandomly, @Nullable Consumer<Item> entityOperation) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Item dropItem(ItemStack itemStack, boolean throwRandomly, @Nullable Consumer<Item> entityOperation) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void openVirtualSign(Position block, Side side) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void showDemoScreen() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isAllowingServerListings() {
        throw new UnsupportedOperationException();
    }

    @Override
    public PlayerProfile getPlayerProfile() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPlayerProfile(PlayerProfile profile) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getCooldownPeriod() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getCooledAttackStrength(float adjustTicks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void resetCooldown() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T getClientOption(ClientOption<T> option) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendOpLevel(byte level) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addAdditionalChatCompletions(Collection<String> completions) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void removeAdditionalChatCompletions(Collection<String> completions) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable String getClientBrandName() {
        return "";
    }

    @Override
    public void setRotation(float yaw, float pitch) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setRotation(Angle yaw, Angle pitch) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean teleport(@NotNull Location location, PlayerTeleportEvent.@NotNull TeleportCause cause, @NotNull TeleportFlag @NotNull ... teleportFlags) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void lookAt(double x, double y, double z, @NotNull LookAnchor entityAnchor) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void lookAt(Entity entity, LookAnchor playerAnchor, LookAnchor entityAnchor) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void showElderGuardian(boolean silent) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getWardenWarningCooldown() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setWardenWarningCooldown(int cooldown) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getWardenTimeSinceLastWarning() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setWardenTimeSinceLastWarning(int time) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getWardenWarningLevel() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setWardenWarningLevel(int warningLevel) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void increaseWardenWarningLevel() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Duration getIdleDuration() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void resetIdleDuration() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Unmodifiable Set<Long> getSentChunkKeys() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Unmodifiable Set<Chunk> getSentChunks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isChunkSent(long chunkKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Spigot spigot() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Component name() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Component teamDisplayName() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable Location getOrigin() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean fromMobSpawner() {
        throw new UnsupportedOperationException();
    }

    @Override
    public CreatureSpawnEvent.@org.jetbrains.annotations.Nullable SpawnReason getEntitySpawnReason() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isUnderWater() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isInRain() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isInLava() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isTicking() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Set<Player> getTrackedPlayers() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean spawnAt(@NotNull Location location, CreatureSpawnEvent.@NotNull SpawnReason reason) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isInPowderedSnow() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getX() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getY() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getZ() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getPitch() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getYaw() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean collidesAt(@NotNull Location location) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean wouldCollideUsing(@NotNull BoundingBox boundingBox) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull EntityScheduler getScheduler() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull String getScoreboardEntryName() {
        return "";
    }

    @Override
    public void broadcastHurtAnimation(@NotNull Collection<Player> players) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isAlliedTo(@NotNull Entity entity) {
        return false;
    }

    @Override
    public @NotNull @UnmodifiableView Map<Key, Predicate<Entity>> getAdditionalAlliedRules() {
        return Map.of();
    }

    @Override
    public void addAdditionalAlliedRule(@NotNull Key key, @NotNull Predicate<Entity> predicate) {

    }

    @Override
    public void removeAdditionalAlliedRule(@NotNull Key key) {

    }

    @Override
    public void removeAdditionalAlliedRule(@NotNull Namespaced namespaced) {

    }

    @Override
    public void sendEntityEffect(EntityEffect effect, Entity target) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PlayerGiveResult give(Collection<ItemStack> items, boolean dropIfFull) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getDeathScreenScore() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setDeathScreenScore(int score) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PlayerGameConnection getConnection() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void unsetFixedPose() {
        throw new UnsupportedOperationException();
    }

    @Override
    public PlayerPostEffects postEffects() {
        return null;
    }

    @Override
    public Map<String, Object> serialize() {
        throw new UnsupportedOperationException();
    }

    @Override
    public PlayerInventory getInventory() {
        throw new UnsupportedOperationException();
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
    public boolean setWindowProperty(InventoryView.Property prop, int value) {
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
    public InventoryView openInventory(Inventory inventory) {
        throw new UnsupportedOperationException();
    }

    @Override
    public InventoryView openWorkbench(Location location, boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public InventoryView openEnchanting(Location location, boolean force) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void openInventory(InventoryView inventory) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable InventoryView openMerchant(Merchant merchant, boolean force) {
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
    public ItemStack getItemInHand() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setItemInHand(ItemStack item) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ItemStack getItemOnCursor() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setItemOnCursor(ItemStack item) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasCooldown(Material material) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getCooldown(Material material) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setHurtDirection(float hurtDirection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void swingHand(@NotNull EquipmentSlot hand, @NotNull SwingAnimation swingAnimation) {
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
    public void setWaypointStyle(@Nullable Key key) {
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
    public boolean isSleeping() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isClimbing() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAI(boolean ai) {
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
    public void setCollidable(boolean collidable) {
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
    public int getSleepTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Location getPotentialRespawnLocation() {
        throw new UnsupportedOperationException();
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

    @Override
    public boolean canCriticalAttack(Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Location getBedLocation() {
        throw new UnsupportedOperationException();
    }

    @Override
    public GameMode getGameMode() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setGameMode(GameMode mode) {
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
    public @Nullable Entity getShoulderEntityLeft() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setShoulderEntityLeft(@Nullable Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Entity getShoulderEntityRight() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setShoulderEntityRight(@Nullable Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getEyeHeight() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getEyeHeight(boolean ignorePose) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Location getEyeLocation() {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<Block> getLineOfSight(Set<Material> transparent, int maxDistance) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Block getTargetBlock(Set<Material> transparent, int maxDistance) {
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
    public List<Block> getLastTwoTargetBlocks(Set<Material> transparent, int maxDistance) {
        throw new UnsupportedOperationException();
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
    public int getRemainingAir() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setRemainingAir(int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getMaximumAir() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setMaximumAir(int ticks) {
        throw new UnsupportedOperationException();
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
    public int getMaximumNoDamageTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setMaximumNoDamageTicks(int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getLastDamage() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setLastDamage(double damage) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getNoDamageTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setNoDamageTicks(int ticks) {
        throw new UnsupportedOperationException();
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
    public Player getKiller() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setKiller(@org.jetbrains.annotations.Nullable Player killer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addPotionEffect(PotionEffect effect) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addPotionEffects(Collection<PotionEffect> effects) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasPotionEffect(PotionEffectType type) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable PotionEffect getPotionEffect(@NotNull PotionEffectType type) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void removePotionEffect(PotionEffectType type) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<PotionEffect> getActivePotionEffects() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean clearActivePotionEffects() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasLineOfSight(Entity other) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasLineOfSight(@NotNull Location location) {
        throw new UnsupportedOperationException();
    }

    @Override
    public EntityEquipment getEquipment() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setCanPickupItems(boolean pickup) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getCanPickupItems() {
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
    public boolean setLeashHolder(Entity holder) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isGliding() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setGliding(boolean gliding) {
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
    public void damage(double amount) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void damage(double amount, Entity source) {
        throw new UnsupportedOperationException();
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
    public double getHealth() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setHealth(double health) {
        throw new UnsupportedOperationException();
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
    public double getMaxHealth() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setMaxHealth(double health) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void resetMaxHealth() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Location getLocation() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Location getLocation(Location loc) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setVelocity(Vector velocity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Vector getVelocity() {
        throw new UnsupportedOperationException();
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
    public boolean isOnGround() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isInWater() {
        throw new UnsupportedOperationException();
    }

    @Override
    public World getWorld() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean teleport(Location location) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean teleport(Location location, PlayerTeleportEvent.TeleportCause cause) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean teleport(Entity destination) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean teleport(Entity destination, PlayerTeleportEvent.TeleportCause cause) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull CompletableFuture<Boolean> teleportAsync(@NotNull Location loc, PlayerTeleportEvent.@NotNull TeleportCause cause, @NotNull TeleportFlag @NotNull ... teleportFlags) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<Entity> getNearbyEntities(double x, double y, double z) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getEntityId() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getFireTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getMaxFireTicks() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setFireTicks(int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setVisualFire(boolean fire) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setVisualFire(@NotNull TriState triState) {

    }

    @Override
    public boolean isVisualFire() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull TriState getVisualFire() {
        return null;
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
    public void remove() {
        throw new UnsupportedOperationException();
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
    public boolean isDead() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isValid() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendMessage(String message) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendMessage(String[] messages) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendMessage(@org.jetbrains.annotations.Nullable UUID sender, @NotNull String message) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendMessage(@org.jetbrains.annotations.Nullable UUID sender, @NotNull String... messages) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entity getPassenger() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean setPassenger(Entity passenger) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull List<Entity> getPassengers() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addPassenger(@NotNull Entity passenger) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removePassenger(@NotNull Entity passenger) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isEmpty() {
        throw new UnsupportedOperationException();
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
    public float getFallDistance() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setFallDistance(float distance) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setLastDamageCause(EntityDamageEvent event) {
        throw new UnsupportedOperationException();
    }

    @Override
    public EntityDamageEvent getLastDamageCause() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable ItemStack getWeapon() {
        return null;
    }

    @Override
    public int getTicksLived() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setTicksLived(int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void playEffect(EntityEffect type) {
        throw new UnsupportedOperationException();
    }

    @Override
    public EntityType getType() {
        throw new UnsupportedOperationException();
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
    public boolean isInsideVehicle() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean leaveVehicle() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entity getVehicle() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setCustomNameVisible(boolean flag) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isCustomNameVisible() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setVisibleByDefault(boolean visible) {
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
    public void setGlowing(boolean flag) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isGlowing() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setInvulnerable(boolean flag) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getInvulnerableTime() {
        return 0;
    }

    @Override
    public void setInvulnerableTime(@NonNegative int i) {

    }

    @Override
    public boolean isMarkedInvulnerable() {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(@NotNull DamageSource damageSource) {
        return false;
    }

    @Override
    public boolean isSilent() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSilent(boolean flag) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasGravity() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setGravity(boolean gravity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getDefaultGravity() {
        return 0;
    }

    @Override
    public double getGravity() {
        return 0;
    }

    @Override
    public float getAirDrag() {
        return 0;
    }

    @Override
    public int getPortalCooldown() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setPortalCooldown(int cooldown) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Set<String> getScoreboardTags() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addScoreboardTag(@NotNull String tag) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeScoreboardTag(@NotNull String tag) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull PistonMoveReaction getPistonMoveReaction() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull BlockFace getFacing() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Pose getPose() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable Component customName() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void customName(@org.jetbrains.annotations.Nullable Component customName) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getCustomName() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setCustomName(String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setMetadata(String metadataKey, MetadataValue newMetadataValue) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<MetadataValue> getMetadata(String metadataKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasMetadata(String metadataKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void removeMetadata(String metadataKey, Plugin owningPlugin) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isPermissionSet(String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isPermissionSet(Permission perm) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasPermission(String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasPermission(Permission perm) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin, String name, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin, String name, boolean value, int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin, int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void removeAttachment(PermissionAttachment attachment) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void recalculatePermissions() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<PermissionAttachmentInfo> getEffectivePermissions() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isOp() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setOp(boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendPluginMessage(Plugin source, String channel, byte[] message) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<String> getListeningPluginChannels() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T extends Projectile> T launchProjectile(Class<? extends T> projectile, @Nullable Vector velocity, @Nullable Consumer<? super T> function) {
        throw new UnsupportedOperationException();
    }

    @Override
    public TriState getFrictionState() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setFrictionState(TriState state) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @org.jetbrains.annotations.Nullable AttributeInstance getAttribute(@NotNull Attribute attribute) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void registerAttribute(@NotNull Attribute attribute) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable <T> T getData(DataComponentType.Valued<T> type) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable <T> T getDataOrDefault(DataComponentType.Valued<? extends T> type, @Nullable T fallback) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasData(DataComponentType type) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull PersistentDataContainer getPersistentDataContainer() {
        throw new UnsupportedOperationException();
    }

    @Override
    public net.kyori.adventure.sound.Sound.Source soundSource() {
        return null;
    }
}
