package com.santy.colgantes.util;

import com.santy.colgantes.entity.ColganteEntity;
import com.santy.colgantes.entity.PenitenteEntity;
import com.santy.colgantes.registry.ModEntities;
import com.santy.colgantes.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Collections;
import java.util.WeakHashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

public final class WorldEvents {
    private static long tickCounter = 0L;
    private static final int PACK_INTERVAL_TICKS = 720; // One new group about every 36 seconds.
    private static final int SMALL_MOB_LIMIT = 16;
    private static final double PENITENTE_EXCLUSION_RADIUS = 30.0D * 16.0D;
    private static final Map<UUID, Long> LAST_PACK_TICK = new HashMap<>();
    private static final java.util.Set<Mob> AI_INITIALIZED = Collections.newSetFromMap(new WeakHashMap<>());
    // Spawn zones are remembered until sunrise so an unloaded Penitente still counts toward the 30-chunk limit.
    private static final Map<ServerLevel, Map<UUID, BlockPos>> PENITENTE_SPAWN_ZONES = new HashMap<>();

    private WorldEvents() { }

    public static void onAttributeModification(EntityAttributeModificationEvent event) {
        // Vanilla farm/passive animals do not normally have melee damage.
        for (net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity> type
                : java.util.List.of(net.minecraft.world.entity.EntityType.COW,
                net.minecraft.world.entity.EntityType.MOOSHROOM,
                net.minecraft.world.entity.EntityType.PIG,
                net.minecraft.world.entity.EntityType.SHEEP,
                net.minecraft.world.entity.EntityType.CHICKEN,
                net.minecraft.world.entity.EntityType.RABBIT,
                net.minecraft.world.entity.EntityType.HORSE,
                net.minecraft.world.entity.EntityType.DONKEY,
                net.minecraft.world.entity.EntityType.MULE,
                net.minecraft.world.entity.EntityType.LLAMA,
                net.minecraft.world.entity.EntityType.TRADER_LLAMA,
                net.minecraft.world.entity.EntityType.CAMEL,
                net.minecraft.world.entity.EntityType.TURTLE,
                net.minecraft.world.entity.EntityType.SNIFFER)) {
            event.add(type, Attributes.ATTACK_DAMAGE, 3.0D);
        }
    }

    /**
     * Night corruption: ordinary untamed animals keep their original entity,
     * inventory, breeding data and UUID, but gain hostile target/melee goals.
     * Tamed pets are deliberately excluded.
     */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Animal animal)
                || !(animal.level() instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD) return;

        long time = Math.floorMod(level.getDayTime(), 24000L);
        if (time < 13000L || time >= 23000L || !animal.isAlive()) return;
        if (animal instanceof TamableAnimal pet && pet.isTame()) return;

        Mob mob = animal;
        // Goal selectors are runtime-only; re-install them when an entity is
        // loaded again, even if its corruption marker was saved in NBT.
        if (AI_INITIALIZED.add(mob)) {
            animal.getPersistentData().putBoolean("colgantes_corrupted", true);
            mob.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(3.0D);
            mob.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(
                    Math.max(0.34D, Math.min(0.42D, mob.getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue() * 1.15D)));
            mob.targetSelector.addGoal(1, new HurtByTargetGoal(mob));
            mob.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(mob, Player.class, true));
            mob.goalSelector.addGoal(2, new MeleeAttackGoal(mob, 1.15D, true));
            mob.setTarget(level.getNearestPlayer(mob, 24.0D));
        }

        if (animal.tickCount % 12 == 0) {
            level.sendParticles(ParticleTypes.ASH, animal.getX(), animal.getY() + animal.getBbHeight() * 0.65D,
                    animal.getZ(), 2, 0.22D, 0.22D, 0.22D, 0.006D);
            if (animal.tickCount % 36 == 0) {
                level.sendParticles(ParticleTypes.SMOKE, animal.getX(), animal.getY() + 0.2D,
                        animal.getZ(), 3, 0.18D, 0.12D, 0.18D, 0.004D);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopping(net.minecraftforge.event.server.ServerStoppingEvent event) {
        PENITENTE_SPAWN_ZONES.clear();
        LAST_PACK_TICK.clear();
        AI_INITIALIZED.clear();
        tickCounter = 0L;
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_PACK_TICK.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onPenitenteDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof PenitenteEntity penitente)
                || !(penitente.level() instanceof ServerLevel level)) return;
        Map<UUID, BlockPos> zones = PENITENTE_SPAWN_ZONES.get(level);
        if (zones != null) {
            zones.remove(penitente.getUUID());
            if (zones.isEmpty()) PENITENTE_SPAWN_ZONES.remove(level);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (++tickCounter % 40L != 0L) return;

        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.dimension() != Level.OVERWORLD) continue;
            long time = Math.floorMod(level.getDayTime(), 24000L);
            if (time < 13000L || time >= 23000L) {
                PENITENTE_SPAWN_ZONES.remove(level);
                for (ServerPlayer player : level.players()) LAST_PACK_TICK.remove(player.getUUID());
                continue;
            }

            for (ServerPlayer player : level.players()) {
                if (!player.isAlive() || player.isSpectator() || player.isCreative()) continue;

                long now = level.getGameTime();
                long previousPack = LAST_PACK_TICK.getOrDefault(player.getUUID(), now - PACK_INTERVAL_TICKS);
                if (now - previousPack < PACK_INTERVAL_TICKS) continue;

                int nearbySmall = level.getEntitiesOfClass(ColganteEntity.class,
                        player.getBoundingBox().inflate(72.0D, 40.0D, 72.0D), entity -> true).size();
                if (nearbySmall >= SMALL_MOB_LIMIT) continue;

                LAST_PACK_TICK.put(player.getUUID(), now);
                int spawned = spawnColgantePack(player);
                // Each successful pack of 5-8 small creatures can call in one large stalker.
                if (spawned >= 5 && time >= 14200L
                        && hasNoPenitenteWithin(level, player.blockPosition())) {
                    trySpawnPenitenteNear(player);
                }
            }
        }
    }

    private static int spawnColgantePack(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos center = findSpawnPosition(player, 20, 36, 14);
        if (center == null) return 0;

        int wanted = 5 + level.getRandom().nextInt(4); // 5-8 per group.
        int spawned = 0;
        for (int i = 0; i < wanted; i++) {
            BlockPos pos = findPackMemberPosition(level, center);
            if (pos == null) continue;
            ColganteEntity entity = ModEntities.COLGANTE.get().create(level);
            if (entity == null) continue;
            entity.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                    level.getRandom().nextFloat() * 360.0F, 0.0F);
            net.minecraftforge.event.ForgeEventFactory.onFinalizeSpawn(entity, level,
                    level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null, null);
            if (level.addFreshEntity(entity)) spawned++;
        }
        if (spawned > 0) {
            level.playSound(null, center, ModSounds.COLGANTE_SPAWN.get(), SoundSource.HOSTILE,
                    1.0F, 0.86F + level.getRandom().nextFloat() * 0.22F);
        }
        return spawned;
    }

    private static BlockPos findPackMemberPosition(ServerLevel level, BlockPos center) {
        for (int attempt = 0; attempt < 28; attempt++) {
            int x = center.getX() + level.getRandom().nextInt(17) - 8;
            int z = center.getZ() + level.getRandom().nextInt(17) - 8;
            int y;
            if (level.canSeeSky(center)) {
                y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            } else {
                y = center.getY() + level.getRandom().nextInt(7) - 3;
            }
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getMaxLocalRawBrightness(pos) > 8) continue;
            if (isValidSpawn(level, pos)) return pos;
        }
        return null;
    }

    private static boolean hasNoPenitenteWithin(ServerLevel level, BlockPos center) {
        double radiusSqr = PENITENTE_EXCLUSION_RADIUS * PENITENTE_EXCLUSION_RADIUS;
        Map<UUID, BlockPos> zones = PENITENTE_SPAWN_ZONES.getOrDefault(level, Map.of());
        for (BlockPos previousSpawn : zones.values()) {
            double dx = previousSpawn.getX() - center.getX();
            double dz = previousSpawn.getZ() - center.getZ();
            if (dx * dx + dz * dz <= radiusSqr) return false;
        }

        AABB searchArea = new AABB(center).inflate(PENITENTE_EXCLUSION_RADIUS, 256.0D,
                PENITENTE_EXCLUSION_RADIUS);
        return level.getEntitiesOfClass(PenitenteEntity.class, searchArea, entity -> {
            double dx = entity.getX() - (center.getX() + 0.5D);
            double dz = entity.getZ() - (center.getZ() + 0.5D);
            return entity.isAlive() && dx * dx + dz * dz <= radiusSqr;
        }).isEmpty();
    }

    private static void trySpawnPenitenteNear(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos pos = findSpawnPosition(player, 38, 48, 18);
        if (pos == null) return;
        PenitenteEntity entity = ModEntities.PENITENTE.get().create(level);
        if (entity == null) return;
        entity.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        net.minecraftforge.event.ForgeEventFactory.onFinalizeSpawn(entity, level,
                level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null, null);
        if (level.addFreshEntity(entity)) {
            PENITENTE_SPAWN_ZONES.computeIfAbsent(level, ignored -> new HashMap<>()).put(entity.getUUID(), pos);
            level.playSound(null, pos, ModSounds.PENITENTE_SPAWN.get(), SoundSource.HOSTILE,
                    1.8F, 0.84F + level.getRandom().nextFloat() * 0.12F);
        }
    }

    private static BlockPos findSpawnPosition(ServerPlayer player, int minRadius, int maxRadius,
                                               int maxHeightDifference) {
        ServerLevel level = player.serverLevel();
        for (int attempt = 0; attempt < 24; attempt++) {
            double angle = level.getRandom().nextDouble() * Math.PI * 2.0D;
            int radius = minRadius + level.getRandom().nextInt(maxRadius - minRadius + 1);
            int x = player.blockPosition().getX() + (int) Math.round(Math.cos(angle) * radius);
            int z = player.blockPosition().getZ() + (int) Math.round(Math.sin(angle) * radius);
            int y;
            if (!level.canSeeSky(player.blockPosition()) || player.getY() < 58.0D) {
                y = player.blockPosition().getY()
                        + level.getRandom().nextInt(maxHeightDifference * 2 + 1) - maxHeightDifference;
            } else {
                y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (Math.abs(y - player.blockPosition().getY()) > maxHeightDifference) continue;
            }

            BlockPos pos = new BlockPos(x, y, z);
            double distanceSqr = pos.distSqr(player.blockPosition());
            if (distanceSqr < (double) minRadius * minRadius
                    || distanceSqr > (double) (maxRadius + 2) * (maxRadius + 2)) continue;
            if (level.getMaxLocalRawBrightness(pos) > 8) continue;
            if (isValidSpawn(level, pos)) return pos;
        }
        return null;
    }

    private static boolean isValidSpawn(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos) || !level.isLoaded(pos.above()) || !level.isLoaded(pos.below())) return false;
        BlockState feet = level.getBlockState(pos);
        BlockState head = level.getBlockState(pos.above());
        BlockState floor = level.getBlockState(pos.below());
        return feet.isAir() && head.isAir() && floor.isFaceSturdy(level, pos.below(), Direction.UP)
                && !level.getFluidState(pos).isSource() && !level.getFluidState(pos.above()).isSource();
    }
}
