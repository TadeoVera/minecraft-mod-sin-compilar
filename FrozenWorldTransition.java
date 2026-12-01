package com.santy.colgantes.util;

import com.santy.colgantes.ColgantesMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Sends a deterministic, expanding winter-corruption wave out from each
 * player's position when night begins. The wave covers a filled disk rather
 * than randomly sampling isolated columns. Original block states are retained
 * and restored gradually at dawn.
 */
@Mod.EventBusSubscriber(modid = ColgantesMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FrozenWorldTransition {
    private static final int NIGHT_START = 13_000;
    private static final int NIGHT_END = 23_000;

    // A 192-block-wide affected area around each player's nightfall position.
    private static final int MAX_RADIUS = 96;
    private static final int COLUMNS_PER_PLAYER_PER_TICK = 24;
    private static final int RESTORE_BLOCKS_PER_TICK = 2_500;

    private static final List<ColumnOffset> WAVE_OFFSETS = buildWaveOffsets();
    private static final Map<ServerLevel, Map<UUID, WaveState>> PLAYER_WAVES = new HashMap<>();
    private static final Map<ServerLevel, Set<Long>> PROCESSED_COLUMNS = new HashMap<>();
    private static final Map<ServerLevel, Map<BlockPos, BlockChange>> CHANGED_BLOCKS = new HashMap<>();
    private static final Map<ServerLevel, ArrayDeque<BlockPos>> RESTORE_QUEUES = new HashMap<>();

    private FrozenWorldTransition() { }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) continue;

            long time = Math.floorMod(level.getDayTime(), 24_000L);
            boolean night = time >= NIGHT_START && time < NIGHT_END;
            if (!night) {
                PLAYER_WAVES.remove(level);
                PROCESSED_COLUMNS.remove(level);
                restoreChangedBlocks(level);
                continue;
            }

            Map<UUID, WaveState> waves = PLAYER_WAVES.computeIfAbsent(level, ignored -> new HashMap<>());
            Set<UUID> online = new HashSet<>();
            Set<Long> processed = PROCESSED_COLUMNS.computeIfAbsent(level, ignored -> new HashSet<>());

            for (ServerPlayer player : level.players()) {
                if (!player.isAlive() || player.isSpectator()) continue;

                UUID id = player.getUUID();
                online.add(id);
                // Re-anchor the wave whenever the player enters another chunk. This retries
                // columns that were outside the loaded area before and keeps the
                // corruption spreading as the group explores.
                int playerChunkX = player.blockPosition().getX() >> 4;
                int playerChunkZ = player.blockPosition().getZ() >> 4;
                WaveState wave = waves.computeIfAbsent(id,
                        ignored -> new WaveState(player.blockPosition().getX(), player.blockPosition().getZ()));
                if ((wave.originX >> 4) != playerChunkX || (wave.originZ >> 4) != playerChunkZ) {
                    wave.originX = player.blockPosition().getX();
                    wave.originZ = player.blockPosition().getZ();
                    wave.cursor = 0;
                }

                int processedThisTick = 0;
                while (processedThisTick < COLUMNS_PER_PLAYER_PER_TICK
                        && wave.cursor < WAVE_OFFSETS.size()) {
                    ColumnOffset offset = WAVE_OFFSETS.get(wave.cursor++);
                    int x = wave.originX + offset.x();
                    int z = wave.originZ + offset.z();
                    BlockPos chunkProbe = new BlockPos(x, level.getMinBuildHeight(), z);
                    if (!level.hasChunkAt(chunkProbe)) continue;

                    long columnKey = (((long) x) << 32) ^ (z & 0xffffffffL);
                    if (!processed.add(columnKey)) continue;
                    freezeColumn(level, x, z);
                    processedThisTick++;
                }
            }
            waves.keySet().removeIf(id -> !online.contains(id));
        }
    }

    /** Builds every column in the disk, ordered from the center outwards. */
    private static List<ColumnOffset> buildWaveOffsets() {
        List<ColumnOffset> offsets = new ArrayList<>((int) (Math.PI * MAX_RADIUS * MAX_RADIUS));
        int radiusSquared = MAX_RADIUS * MAX_RADIUS;
        for (int x = -MAX_RADIUS; x <= MAX_RADIUS; x++) {
            for (int z = -MAX_RADIUS; z <= MAX_RADIUS; z++) {
                int distanceSquared = x * x + z * z;
                if (distanceSquared > radiusSquared) continue;
                offsets.add(new ColumnOffset(x, z, distanceSquared, Math.atan2(z, x)));
            }
        }
        offsets.sort(Comparator.comparingInt(ColumnOffset::distanceSquared)
                .thenComparingDouble(ColumnOffset::angle));
        return List.copyOf(offsets);
    }

    private static void freezeColumn(ServerLevel level, int x, int z) {
        // Ignore leaves in the heightmap so the transformation reaches the actual ground under trees.
        int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        while (surfaceY > level.getMinBuildHeight() + 1
                && isTreeBlock(level.getBlockState(new BlockPos(x, surfaceY - 1, z)))) {
            surfaceY--;
        }
        if (surfaceY <= level.getMinBuildHeight()) return;

        // Scan the complete vertical column, not only the terrain surface.
        // This reaches house walls/roofs, underground rooms, trunks and foliage.
        // Block entities (chests, furnaces, machines, etc.) are deliberately preserved.
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = level.getMinBuildHeight() + 1; y < level.getMaxBuildHeight(); y++) {
            cursor.set(x, y, z);
            BlockState original = level.getBlockState(cursor);
            if (original.isAir() || original.hasBlockEntity()) continue;

            if (isLowVegetation(original)) {
                setTracked(level, cursor, original, Blocks.AIR.defaultBlockState());
                continue;
            }

            BlockState frozen = frozenVariant(original);
            if (frozen != null && !frozen.equals(original)) {
                setTracked(level, cursor, original, frozen);
            }
        }

        // Continuous snow cover: every exposed, suitable column gets a visible layer.
        BlockPos ground = new BlockPos(x, surfaceY - 1, z);
        BlockState groundState = level.getBlockState(ground);
        BlockPos above = ground.above();
        BlockState aboveState = level.getBlockState(above);
        if (aboveState.isAir() && !groundState.hasBlockEntity()
                && groundState.isFaceSturdy(level, ground, Direction.UP)) {
            if (groundState.is(Blocks.GRASS_BLOCK)) {
                // Snowy grass has a snow-covered block texture instead of scattered white spots.
                BlockState snowyGrass = groundState.setValue(SnowyDirtBlock.SNOWY, true);
                if (!snowyGrass.equals(groundState)) setTracked(level, ground, groundState, snowyGrass);
            } else if (!groundState.is(Blocks.SNOW_BLOCK)) {
                BlockState snow = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 4);
                if (snow.canSurvive(level, above)) {
                    setTracked(level, above, aboveState, snow);
                }
            }
        }
    }

    private static boolean isLowVegetation(BlockState state) {
        return state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN)
                || state.is(BlockTags.FLOWERS);
    }

    private static boolean isTreeBlock(BlockState state) {
        return isOverworldLog(state) || isOverworldLeaves(state);
    }

    private static BlockState frozenVariant(BlockState state) {
        if (state.is(Blocks.GRASS_BLOCK)) {
            return state.setValue(SnowyDirtBlock.SNOWY, true);
        }
        if (state.is(Blocks.DIRT)) return Blocks.COARSE_DIRT.defaultBlockState();
        if (state.is(Blocks.COARSE_DIRT) || state.is(Blocks.ROOTED_DIRT)) {
            return Blocks.PODZOL.defaultBlockState();
        }
        if (state.is(Blocks.STONE) || state.is(Blocks.GRANITE)) return Blocks.DEEPSLATE.defaultBlockState();
        if (state.is(Blocks.ANDESITE) || state.is(Blocks.DIORITE)) return Blocks.TUFF.defaultBlockState();
        if (state.is(Blocks.COBBLESTONE)) return Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        if (state.is(Blocks.MOSSY_COBBLESTONE)) return Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
        if (state.is(Blocks.GRAVEL)) return Blocks.SOUL_SOIL.defaultBlockState();
        if (state.is(Blocks.SAND)) return Blocks.SOUL_SAND.defaultBlockState();
        if (state.is(Blocks.RED_SAND)) return Blocks.SOUL_SOIL.defaultBlockState();
        // Common building materials: transform houses and ruins too, while
        // protecting inventories and block-entity machinery.
        if (state.is(Blocks.OAK_PLANKS) || state.is(Blocks.SPRUCE_PLANKS)
                || state.is(Blocks.BIRCH_PLANKS) || state.is(Blocks.JUNGLE_PLANKS)
                || state.is(Blocks.ACACIA_PLANKS) || state.is(Blocks.DARK_OAK_PLANKS)
                || state.is(Blocks.MANGROVE_PLANKS) || state.is(Blocks.CHERRY_PLANKS)
                || state.is(Blocks.BAMBOO_PLANKS)) return Blocks.DARK_OAK_PLANKS.defaultBlockState();
        if (state.is(Blocks.BRICKS) || state.is(Blocks.STONE_BRICKS)
                || state.is(Blocks.MOSSY_STONE_BRICKS)) return Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        if (state.is(Blocks.SANDSTONE) || state.is(Blocks.RED_SANDSTONE)) return Blocks.BLACKSTONE.defaultBlockState();
        if (state.is(Blocks.GLASS) || state.is(Blocks.WHITE_STAINED_GLASS)
                || state.is(Blocks.LIGHT_GRAY_STAINED_GLASS)) return Blocks.TINTED_GLASS.defaultBlockState();
        if (state.is(Blocks.WATER) && state.getFluidState().isSource()) return Blocks.ICE.defaultBlockState();

        if (isOverworldLog(state)) {
            return Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState()
                    .setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
        }
        if (isOverworldLeaves(state)) {
            return Blocks.SPRUCE_LEAVES.defaultBlockState()
                    .setValue(LeavesBlock.DISTANCE, state.getValue(LeavesBlock.DISTANCE))
                    .setValue(LeavesBlock.PERSISTENT, true);
        }
        return null;
    }

    private static boolean isOverworldLog(BlockState state) {
        return state.is(Blocks.OAK_LOG) || state.is(Blocks.SPRUCE_LOG) || state.is(Blocks.BIRCH_LOG)
                || state.is(Blocks.JUNGLE_LOG) || state.is(Blocks.ACACIA_LOG) || state.is(Blocks.DARK_OAK_LOG)
                || state.is(Blocks.MANGROVE_LOG);
    }

    private static boolean isOverworldLeaves(BlockState state) {
        return state.is(Blocks.OAK_LEAVES) || state.is(Blocks.SPRUCE_LEAVES) || state.is(Blocks.BIRCH_LEAVES)
                || state.is(Blocks.JUNGLE_LEAVES) || state.is(Blocks.ACACIA_LEAVES) || state.is(Blocks.DARK_OAK_LEAVES)
                || state.is(Blocks.MANGROVE_LEAVES) || state.is(Blocks.AZALEA_LEAVES)
                || state.is(Blocks.FLOWERING_AZALEA_LEAVES);
    }

    private static void setTracked(ServerLevel level, BlockPos pos, BlockState original, BlockState replacement) {
        Map<BlockPos, BlockChange> changes = CHANGED_BLOCKS.computeIfAbsent(level, ignored -> new HashMap<>());
        if (changes.containsKey(pos)) return;
        changes.put(pos.immutable(), new BlockChange(original, replacement));
        level.setBlock(pos, replacement, 3);
    }

    /** Restores a bounded number of blocks per tick to avoid a large dawn-time server hitch. */
    private static void restoreChangedBlocks(ServerLevel level) {
        Map<BlockPos, BlockChange> changes = CHANGED_BLOCKS.get(level);
        if (changes == null || changes.isEmpty()) {
            CHANGED_BLOCKS.remove(level);
            RESTORE_QUEUES.remove(level);
            return;
        }

        ArrayDeque<BlockPos> queue = RESTORE_QUEUES.computeIfAbsent(level,
                ignored -> new ArrayDeque<>(changes.keySet()));
        int budget = Math.min(RESTORE_BLOCKS_PER_TICK, queue.size());
        for (int i = 0; i < budget; i++) {
            BlockPos pos = queue.removeFirst();
            BlockChange change = changes.get(pos);
            if (change == null) continue;
            if (!level.hasChunkAt(pos)) {
                queue.addLast(pos);
                continue;
            }
            // Respect player edits made while the world was frozen.
            if (level.getBlockState(pos).equals(change.replacement())) {
                level.setBlock(pos, change.original(), 3);
            }
            changes.remove(pos);
        }

        if (changes.isEmpty()) {
            CHANGED_BLOCKS.remove(level);
            RESTORE_QUEUES.remove(level);
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        for (ServerLevel level : event.getServer().getAllLevels()) {
            Map<BlockPos, BlockChange> changes = CHANGED_BLOCKS.get(level);
            if (changes == null) continue;
            Iterator<Map.Entry<BlockPos, BlockChange>> iterator = changes.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<BlockPos, BlockChange> entry = iterator.next();
                BlockPos pos = entry.getKey();
                if (!level.hasChunkAt(pos)) level.getChunkAt(pos);
                BlockChange change = entry.getValue();
                if (level.getBlockState(pos).equals(change.replacement())) {
                    level.setBlock(pos, change.original(), 3);
                }
                iterator.remove();
            }
        }
        PLAYER_WAVES.clear();
        PROCESSED_COLUMNS.clear();
        CHANGED_BLOCKS.clear();
        RESTORE_QUEUES.clear();
    }

    private record ColumnOffset(int x, int z, int distanceSquared, double angle) { }
    private record BlockChange(BlockState original, BlockState replacement) { }

    private static final class WaveState {
        private int originX;
        private int originZ;
        private int cursor;

        private WaveState(int originX, int originZ) {
            this.originX = originX;
            this.originZ = originZ;
        }
    }
}
