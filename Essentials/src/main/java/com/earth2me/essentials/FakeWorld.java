package com.earth2me.essentials;

import io.papermc.paper.block.fluid.FluidData;
import io.papermc.paper.entity.poi.PoiSearchResult;
import io.papermc.paper.entity.poi.PoiType;
import io.papermc.paper.math.Position;
import io.papermc.paper.raytracing.PositionedRayTraceConfigurationBuilder;
import io.papermc.paper.world.MoonPhase;
import io.papermc.paper.world.WorldClock;
import io.papermc.paper.world.chunk.ChunkGenerationState;
import org.bukkit.*;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.boss.DragonBattle;
import org.bukkit.entity.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.structure.GeneratedStructure;
import org.bukkit.generator.structure.Structure;
import org.bukkit.inventory.ItemStack;
import org.bukkit.material.MaterialData;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.*;
import org.bukkit.util.Vector;
import org.checkerframework.checker.index.qual.Positive;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class FakeWorld implements World {
    private final String name;
    private final Environment env;
    private final UUID uid;

    public FakeWorld(final String string, final Environment environment) {
        this.name = string;
        this.env = environment;
        this.uid = UUID.randomUUID();
    }

    @Override
    public boolean isVoidDamageEnabled() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setVoidDamageEnabled(boolean enabled) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public float getVoidDamageAmount() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setVoidDamageAmount(float voidDamageAmount) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public double getVoidDamageMinBuildHeightOffset() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setVoidDamageMinBuildHeightOffset(double minBuildHeightOffset) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getEntityCount() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getTileEntityCount() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getTickableTileEntityCount() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getChunkCount() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getPlayerCount() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("UnstableApiUsage")
    public boolean hasStructureAt(@NotNull Position position, @NotNull Structure structure) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull Block getBlockAt(int x, int y, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull Block getBlockAt(@NonNull Location location) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getHighestBlockYAt(int x, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getHighestBlockYAt(@NonNull Location location) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getHighestBlockYAt(int x, int z, @NotNull HeightMap heightMap) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getHighestBlockYAt(@NotNull Location location, @NotNull HeightMap heightMap) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull <T extends Entity> T addEntity(@NonNull T entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull MoonPhase getMoonPhase() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull NamespacedKey getKey() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean lineOfSightExists(@NotNull Location from, @NotNull Location to) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean hasCollisionsIn(@NotNull BoundingBox boundingBox) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull Chunk getChunkAt(int x, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Chunk getChunkAt(int x, int z, boolean generate) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull Chunk getChunkAt(@NonNull Block block) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isChunkLoaded(@NonNull Chunk chunk) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Chunk @NonNull [] getLoadedChunks() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void loadChunk(@NonNull Chunk chunk) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isChunkLoaded(int x, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isChunkGenerated(int x, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull ChunkGenerationState getChunkGenerationState(int i, int i1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull CompletableFuture<@NotNull ChunkGenerationState> getChunkGenerationStateAsync(int i, int i1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isChunkInUse(int x, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean loadChunk(int x, int z, boolean generate) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean unloadChunk(int x, int z, boolean save) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean unloadChunkRequest(int x, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean refreshChunk(int x, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Collection<Player> getPlayersSeeingChunk(@NotNull Chunk chunk) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Collection<Player> getPlayersSeeingChunk(int x, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isChunkForceLoaded(int x, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setChunkForceLoaded(int x, int z, boolean forced) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Collection<Chunk> getForceLoadedChunks() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean addPluginChunkTicket(int x, int z, @NotNull Plugin plugin) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean removePluginChunkTicket(int x, int z, @NotNull Plugin plugin) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void removePluginChunkTickets(@NotNull Plugin plugin) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Collection<Plugin> getPluginChunkTickets(int x, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Map<Plugin, Collection<Chunk>> getPluginChunkTickets() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Collection<Chunk> getIntersectingChunks(@NotNull BoundingBox box) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Item dropItem(@NotNull Location location, @NotNull ItemStack item, @Nullable Consumer<? super Item> function) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Item dropItemNaturally(@NotNull Location location, @NotNull ItemStack item, @Nullable Consumer<? super Item> function) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull <T extends AbstractArrow> T spawnArrow(@NotNull Location location, @NotNull Vector direction, float speed, float spread, @NotNull Class<T> clazz) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean generateTree(@NonNull Location location, @NonNull TreeType type) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean generateTree(@NonNull Location loc, @NonNull TreeType type, @NonNull BlockChangeDelegate delegate) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Biome getBiome(int x, int y, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Biome getComputedBiome(int x, int y, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setBiome(int x, int y, int z, @NotNull Biome biome) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BlockState getBlockState(int x, int y, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull FluidData getFluidData(int x, int y, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BlockData getBlockData(int x, int y, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Material getType(int x, int y, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setBlockData(int x, int y, int z, @NotNull BlockData blockData) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean generateTree(@NotNull Location location, @NotNull Random random, @NotNull TreeType type) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean generateTree(@NotNull Location location, @NotNull Random random, @NotNull TreeType type, @Nullable Consumer<? super BlockState> stateConsumer) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean generateTree(@NotNull Location location, @NotNull Random random, @NotNull TreeType type, @Nullable Predicate<? super BlockState> statePredicate) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Entity spawnEntity(@NotNull Location loc, @NotNull EntityType type, boolean randomizeData) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull LightningStrike strikeLightning(@NonNull Location loc) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull LightningStrike strikeLightningEffect(@NonNull Location loc) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable Location findLightningRod(@NotNull Location location) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable Location findLightningTarget(@NotNull Location location) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull List<Entity> getEntities() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull List<LivingEntity> getLivingEntities() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @SafeVarargs
    @Override
    public final @NonNull <T extends Entity> Collection<T> getEntitiesByClass(Class<T>... classes) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull <T extends Entity> Collection<T> getEntitiesByClass(@NonNull Class<T> cls) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull Collection<Entity> getEntitiesByClasses(Class<?>... classes) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull <T extends Entity> T createEntity(@NotNull Location location, @NotNull Class<T> clazz) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void getChunkAtAsync(int x, int z, boolean gen, boolean urgent, @NotNull Consumer<? super Chunk> cb) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void getChunksAtAsync(int minX, int minZ, int maxX, int maxZ, boolean urgent, @NotNull Runnable cb) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull List<Player> getPlayers() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable Entity getEntity(@NotNull UUID uuid) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Collection<Entity> getNearbyEntities(@NotNull Location location, double x, double y, double z, @Nullable Predicate<? super Entity> filter) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Collection<Entity> getNearbyEntities(@NotNull BoundingBox boundingBox, @Nullable Predicate<? super Entity> filter) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("UnstableApiUsage")
    public @Nullable RayTraceResult rayTraceEntities(@NotNull Position start, @NotNull Vector direction, double maxDistance, double raySize, @Nullable Predicate<? super Entity> filter) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("UnstableApiUsage")
    public @Nullable RayTraceResult rayTraceBlocks(@NotNull Position start, @NotNull Vector direction, double maxDistance, @NotNull FluidCollisionMode fluidCollisionMode, boolean ignorePassableBlocks, @Nullable Predicate<? super Block> canCollide) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("UnstableApiUsage")
    public @Nullable RayTraceResult rayTrace(@NotNull Position start, @NotNull Vector direction, double maxDistance, @NotNull FluidCollisionMode fluidCollisionMode, boolean ignorePassableBlocks, double raySize, @Nullable Predicate<? super Entity> filter, @Nullable Predicate<? super Block> canCollide) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable RayTraceResult rayTrace(@NotNull Consumer<PositionedRayTraceConfigurationBuilder> builderConsumer) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull String getName() {
        return name;
    }

    @Override
    public @NonNull UUID getUID() {
        return uid;
    }

    @Override
    public @NonNull Location getSpawnLocation() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean setSpawnLocation(@NonNull Location location) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean setSpawnLocation(int x, int y, int z, float yaw) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public long getTime() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setTime(long time) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public long getFullTime() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setFullTime(long time) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable WorldClock getDefaultClock() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getFullTime(@NotNull WorldClock worldClock) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setFullTime(@NotNull WorldClock worldClock, long l) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isClockPaused(@NotNull WorldClock worldClock) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setClockPaused(@NotNull WorldClock worldClock, boolean b) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getClockRate(@NotNull WorldClock worldClock) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setClockRate(@NotNull WorldClock worldClock, float v) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isDayTime() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public long getGameTime() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean hasStorm() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setStorm(boolean hasStorm) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getWeatherDuration() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setWeatherDuration(int duration) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isThundering() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setThundering(boolean thundering) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getThunderDuration() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setThunderDuration(int duration) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isClearWeather() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setClearWeatherDuration(int duration) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getClearWeatherDuration() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean createExplosion(double x, double y, double z, float power, boolean setFire, boolean breakBlocks, @Nullable Entity source) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean createExplosion(@Nullable Entity source, @NotNull Location loc, float power, boolean setFire, boolean breakBlocks, boolean excludeSourceFromDamage) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean createExplosion(@NotNull Location loc, float power, boolean setFire, boolean breakBlocks, @Nullable Entity source) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull Environment getEnvironment() {
        return env;
    }

    @Override
    public long getSeed() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getMinHeight() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean getPVP() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setPVP(boolean pvp) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ChunkGenerator getGenerator() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable BiomeProvider getBiomeProvider() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void save(boolean flush) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull List<BlockPopulator> getPopulators() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull <T extends LivingEntity> T spawn(@NotNull Location location, @NotNull Class<T> clazz, CreatureSpawnEvent.@NotNull SpawnReason spawnReason, boolean randomizeData, @Nullable Consumer<? super T> function) throws IllegalArgumentException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("removal")
    public @NotNull FallingBlock spawnFallingBlock(@NotNull Location location, @NotNull MaterialData data) throws IllegalArgumentException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull FallingBlock spawnFallingBlock(@NotNull Location location, @NotNull BlockData data) throws IllegalArgumentException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("removal")
    public @NotNull FallingBlock spawnFallingBlock(@NotNull Location location, @NotNull Material material, byte data) throws IllegalArgumentException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull <T extends Entity> T spawn(@NotNull Location location, @NotNull Class<T> clazz, @Nullable Consumer<? super T> function, CreatureSpawnEvent.@NotNull SpawnReason reason) throws IllegalArgumentException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull <T extends Entity> T spawn(@NotNull Location location, @NotNull Class<T> clazz, boolean randomizeData, @Nullable Consumer<? super T> function) throws IllegalArgumentException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void playEffect(@NonNull Location location, @NonNull Effect effect, int data, int radius) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public <T> void playEffect(@NonNull Location location, @NonNull Effect effect, T data, int radius) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull ChunkSnapshot getEmptyChunkSnapshot(int x, int z, boolean includeBiome, boolean includeBiomeTempRain) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setAllowMonsterSpawning(boolean allowMonsters) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("removal")
    public void setSpawnFlags(boolean allowMonsters, boolean allowAnimals) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("removal")
    public boolean getAllowAnimals() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean getAllowMonsters() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setBiome(int x, int z, @NonNull Biome bio) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public double getTemperature(int x, int y, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public double getHumidity(int x, int y, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getLogicalHeight() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isNatural() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isBedWorks() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean hasSkyLight() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean hasCeiling() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isPiglinSafe() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isRespawnAnchorWorks() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean hasRaids() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isUltraWarm() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getMaxHeight() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BiomeProvider vanillaBiomeProvider() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getSeaLevel() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isAutoSave() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setAutoSave(boolean value) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setDifficulty(@NonNull Difficulty difficulty) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull Difficulty getDifficulty() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getViewDistance() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getSimulationDistance() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Path getWorldPath() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public WorldType getWorldType() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean canGenerateStructures() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean hasBonusChest() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isHardcore() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setHardcore(boolean hardcore) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public long getTicksPerSpawns(@NotNull SpawnCategory spawnCategory) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setTicksPerSpawns(@NotNull SpawnCategory spawnCategory, int ticksPerCategorySpawn) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getSpawnLimit(@NotNull SpawnCategory spawnCategory) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setSpawnLimit(@NotNull SpawnCategory spawnCategory, int limit) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void playSound(@NonNull Location location, @NonNull Sound sound, @NonNull SoundCategory category, float volume, float pitch) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void playSound(@NonNull Location location, @NonNull String sound, @NonNull SoundCategory category, float volume, float pitch) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void playSound(@NotNull Location location, @NotNull Sound sound, @NotNull SoundCategory category, float volume, float pitch, long seed) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void playSound(@NotNull Location location, @NotNull String sound, @NotNull SoundCategory category, float volume, float pitch, long seed) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void playSound(@NotNull Entity entity, @NotNull Sound sound, @NotNull SoundCategory category, float volume, float pitch) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void playSound(@NotNull Entity entity, @NotNull String sound, @NotNull SoundCategory category, float volume, float pitch) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void playSound(@NotNull Entity entity, @NotNull Sound sound, @NotNull SoundCategory category, float volume, float pitch, long seed) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void playSound(@NotNull Entity entity, @NotNull String sound, @NotNull SoundCategory category, float volume, float pitch, long seed) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String @NonNull [] getGameRules() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("removal")
    public @Nullable String getGameRuleValue(@Nullable String rule) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("removal")
    public boolean setGameRuleValue(@NotNull String rule, @NotNull String value) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isGameRule(@NonNull String rule) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull <T> T getGameRuleValue(@NotNull GameRule<T> rule) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public <T> boolean setGameRule(@NotNull GameRule<T> rule, @NonNull T newValue) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull WorldBorder getWorldBorder() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public <T> void spawnParticle(@NotNull Particle particle, @Nullable List<Player> list, @Nullable Player player, double v, double v1, double v2, int i, double v3, double v4, double v5, double v6, double v7, double v8, @org.jspecify.annotations.Nullable T t, boolean b, Particle.@NotNull RandomizationType randomizationType) {
        throw new UnsupportedOperationException();
    }

    @Override
    @SuppressWarnings("deprecation")
    public @Nullable Location locateNearestStructure(@NotNull Location origin, @NotNull StructureType structureType, int radius, boolean findUnexplored) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable StructureSearchResult locateNearestStructure(@NotNull Location origin, org.bukkit.generator.structure.@NotNull StructureType structureType, int radius, boolean findUnexplored) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable StructureSearchResult locateNearestStructure(@NotNull Location origin, @NotNull Structure structure, int radius, boolean findUnexplored) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable Location locateNearestPoi(@NotNull Location origin, @NotNull PoiType poiType, @Positive int radius, PoiType.@NotNull Occupancy occupancy) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull List<PoiSearchResult> locateAllPoiInRange(@NotNull Location origin, @NotNull Predicate<PoiType> poiTypePredicate, @Positive int radius, PoiType.@NotNull Occupancy occupancy) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public double getCoordinateScale() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isFixedTime() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Collection<Material> getInfiniburn() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void sendGameEvent(@Nullable Entity sourceEntity, @NotNull GameEvent gameEvent, @NotNull Vector position) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("removal")
    public @NotNull Spigot spigot() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable BiomeSearchResult locateNearestBiome(@NotNull Location origin, int radius, int horizontalInterval, int verticalInterval, @NotNull Biome... biomes) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable Raid locateNearestRaid(@NotNull Location location, int radius) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable Raid getRaid(int id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull List<Raid> getRaids() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable DragonBattle getEnderDragonBattle() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Set<FeatureFlag> getFeatureFlags() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setViewDistance(int viewDistance) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setSimulationDistance(int simulationDistance) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getSendViewDistance() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setSendViewDistance(int viewDistance) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Collection<GeneratedStructure> getStructures(int x, int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Collection<GeneratedStructure> getStructures(int x, int z, @NotNull Structure structure) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("deprecation")
    public void setMetadata(@NonNull String metadataKey, @NonNull MetadataValue newMetadataValue) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("deprecation")
    public @NonNull List<MetadataValue> getMetadata(@NonNull String metadataKey) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean hasMetadata(@NonNull String metadataKey) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void removeMetadata(@NonNull String metadataKey, @NonNull Plugin owningPlugin) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void sendPluginMessage(@NonNull Plugin source, @NonNull String channel, byte @NonNull [] message) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NonNull Set<String> getListeningPluginChannels() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull PersistentDataContainer getPersistentDataContainer() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
