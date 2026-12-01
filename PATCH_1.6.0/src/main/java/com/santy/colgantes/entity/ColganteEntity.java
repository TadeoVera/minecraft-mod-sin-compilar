package com.santy.colgantes.entity;

import com.santy.colgantes.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ColganteEntity extends Monster {
    private static final EntityDataAccessor<Optional<UUID>> ATTACHED_TO =
            SynchedEntityData.defineId(ColganteEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private long avoidPlayerUntil;
    private UUID avoidedPlayer;
    private long lastScreamTime;
    private boolean thrownToDeath;
    private int thrownTicks;
    private long nextOnPlayerScreamTick;

    public ColganteEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.FOLLOW_RANGE, 80.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.25D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ChaseAndLatchGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ATTACHED_TO, Optional.empty());
    }

    public boolean isLatched() {
        return this.entityData.get(ATTACHED_TO).isPresent();
    }

    public boolean isLatchedTo(UUID playerId) {
        return this.entityData.get(ATTACHED_TO).filter(playerId::equals).isPresent();
    }

    public void latchTo(ServerPlayer player) {
        this.entityData.set(ATTACHED_TO, Optional.of(player.getUUID()));
        this.thrownToDeath = false;
        this.thrownTicks = 0;
        this.setNoAi(true);
        this.noPhysics = true;
        this.getNavigation().stop();
        this.setTarget(null);
        this.setDeltaMovement(Vec3.ZERO);
        this.nextOnPlayerScreamTick = this.level().getGameTime() + 18L;
        this.level().playSound(null, player.blockPosition(), ModSounds.COLGANTE_LATCH.get(),
                SoundSource.HOSTILE, 1.35F, 0.82F + this.random.nextFloat() * 0.22F);
    }

    public void releaseFromPlayer(ServerPlayer player, long escapeTicks) {
        if (player == null || !isLatchedTo(player.getUUID())) return;
        this.entityData.set(ATTACHED_TO, Optional.empty());
        this.thrownToDeath = true;
        this.thrownTicks = 0;
        this.setNoAi(true);
        this.noPhysics = false;
        this.setNoGravity(false);
        this.avoidedPlayer = player.getUUID();
        this.avoidPlayerUntil = this.level().getGameTime() + escapeTicks;
        this.setTarget(null);
        this.getNavigation().stop();

        // Throw it away from the player's body. It will tumble briefly, then vanish on landing.
        Vec3 away = this.position().subtract(player.position()).multiply(1.0D, 0.0D, 1.0D);
        if (away.lengthSqr() < 0.01D) {
            away = player.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        }
        if (away.lengthSqr() < 0.01D) away = new Vec3(0.0D, 0.0D, 1.0D);
        away = away.normalize();
        this.setDeltaMovement(away.scale(0.34D).add(0.0D, 0.38D, 0.0D));
        this.hurtMarked = true;
        this.level().playSound(null, player.blockPosition(), ModSounds.COLGANTE_RELEASE.get(),
                SoundSource.HOSTILE, 1.45F, 0.86F + this.random.nextFloat() * 0.20F);
    }

    public static List<ColganteEntity> attachedTo(ServerPlayer player) {
        return player.serverLevel().getEntitiesOfClass(ColganteEntity.class,
                player.getBoundingBox().inflate(5.0D, 5.0D, 5.0D), entity -> entity.isLatchedTo(player.getUUID()));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;

        long dayTime = Math.floorMod(this.level().getDayTime(), 24000L);
        if (dayTime < 13000L || dayTime >= 23000L) {
            dissolve();
            return;
        }

        if (this.thrownToDeath) {
            this.thrownTicks++;
            if ((this.thrownTicks >= 5 && this.onGround()) || this.thrownTicks >= 42) {
                dieAfterThrow();
            }
            return;
        }

        if (this.isLatched()) {
            UUID playerId = this.entityData.get(ATTACHED_TO).orElse(null);
            if (playerId == null || !(this.level() instanceof ServerLevel serverLevel)) {
                this.entityData.set(ATTACHED_TO, Optional.empty());
                this.setNoAi(false);
                this.noPhysics = false;
                return;
            }
            ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(playerId);
            if (player == null || !player.isAlive() || player.serverLevel() != serverLevel) {
                this.entityData.set(ATTACHED_TO, Optional.empty());
                this.setNoAi(false);
                this.noPhysics = false;
                return;
            }
            updateAttachedPosition(player);
            long now = this.level().getGameTime();
            if (now >= this.nextOnPlayerScreamTick) {
                this.nextOnPlayerScreamTick = now + 52L + this.random.nextInt(34);
                this.level().playSound(null, player.blockPosition(), ModSounds.COLGANTE_ON_PLAYER.get(),
                        SoundSource.HOSTILE, 1.05F + this.random.nextFloat() * 0.25F,
                        0.82F + this.random.nextFloat() * 0.24F);
            }
            return;
        }
    }

    private void updateAttachedPosition(ServerPlayer player) {
        List<ColganteEntity> group = attachedTo(player);
        group.sort(Comparator.comparingInt(ColganteEntity::getId));
        int slot = group.indexOf(this);
        if (slot < 0) slot = 0;
        slot = Math.min(slot, 5);

        float yaw = player.getYRot() * Mth.DEG_TO_RAD;
        double rightX = Mth.cos(yaw);
        double rightZ = Mth.sin(yaw);
        double backX = Mth.sin(yaw);
        double backZ = -Mth.cos(yaw);
        double side = 0.0D;
        double back = 0.0D;
        double height = 1.0D;
        switch (slot) {
            case 0 -> { side = 0.57D; height = 1.05D; }
            case 1 -> { side = -0.57D; height = 1.05D; }
            case 2 -> { side = 0.30D; height = 0.28D; }
            case 3 -> { side = -0.30D; height = 0.28D; }
            case 4 -> { back = 0.55D; height = 1.02D; }
            case 5 -> { height = 2.02D; }
        }
        this.setPos(player.getX() + rightX * side + backX * back,
                player.getY() + height, player.getZ() + rightZ * side + backZ * back);
        this.setYRot(player.getYRot());
        this.setXRot(0.0F);
        this.setDeltaMovement(Vec3.ZERO);
        this.hurtMarked = true;
    }


    private void dieAfterThrow() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.35D,
                    this.getZ(), 9, 0.25D, 0.22D, 0.25D, 0.018D);
            serverLevel.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.25D,
                    this.getZ(), 7, 0.18D, 0.12D, 0.18D, 0.025D);
            serverLevel.playSound(null, this.blockPosition(), ModSounds.COLGANTE_DEATH.get(),
                    SoundSource.HOSTILE, 0.85F, 0.86F + this.random.nextFloat() * 0.14F);
        }
        this.discard();
    }

    private void dissolve() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.0D,
                    this.getZ(), 16, 0.45D, 0.8D, 0.45D, 0.035D);
            serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.7D,
                    this.getZ(), 12, 0.35D, 0.5D, 0.35D, 0.02D);
        }
        this.entityData.set(ATTACHED_TO, Optional.empty());
        this.discard();
    }

    public boolean mayChase(Player player) {
        if (player == null || !player.isAlive() || player.isCreative() || player.isSpectator()) return false;
        if (this.avoidedPlayer != null && this.avoidedPlayer.equals(player.getUUID())
                && this.level().getGameTime() < this.avoidPlayerUntil) return false;
        return true;
    }

    public void screamAt(Player player) {
        long now = this.level().getGameTime();
        if (now - this.lastScreamTime < 100L) return;
        this.lastScreamTime = now;
        this.level().playSound(null, this.blockPosition(), ModSounds.COLGANTE_CHASE.get(),
                SoundSource.HOSTILE, 1.55F, 0.82F + this.random.nextFloat() * 0.24F);
    }



    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return this.isLatched() ? null : ModSounds.COLGANTE_AMBIENT.get();
    }

    @Override
    protected int getAmbientSoundInterval() {
        return 55 + this.random.nextInt(66);
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.COLGANTE_HURT.get();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return ModSounds.COLGANTE_DEATH.get();
    }

    @Override
    public boolean canBeLeashed(net.minecraft.world.entity.player.Player player) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.entityData.get(ATTACHED_TO).ifPresent(id -> tag.putUUID("AttachedTo", id));
        if (this.avoidedPlayer != null) tag.putUUID("AvoidedPlayer", this.avoidedPlayer);
        tag.putLong("AvoidPlayerUntil", this.avoidPlayerUntil);
        tag.putBoolean("ThrownToDeath", this.thrownToDeath);
        tag.putInt("ThrownTicks", this.thrownTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("AttachedTo")) {
            this.entityData.set(ATTACHED_TO, Optional.of(tag.getUUID("AttachedTo")));
            this.setNoAi(true);
            this.noPhysics = true;
        }
        if (tag.hasUUID("AvoidedPlayer")) this.avoidedPlayer = tag.getUUID("AvoidedPlayer");
        this.avoidPlayerUntil = tag.getLong("AvoidPlayerUntil");
        this.thrownToDeath = tag.getBoolean("ThrownToDeath");
        this.thrownTicks = tag.getInt("ThrownTicks");
        if (this.thrownToDeath) {
            this.setNoAi(true);
            this.noPhysics = false;
            this.setNoGravity(false);
        }
    }

    private static class ChaseAndLatchGoal extends Goal {
        private final ColganteEntity mob;
        private Player target;
        private long nextLeapTick;
        private int leapTicks;

        private ChaseAndLatchGoal(ColganteEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (mob.isLatched() || mob.isNoAi()) return false;
            Player nearest = mob.level().getNearestPlayer(mob, 64.0D);
            if (!(nearest instanceof ServerPlayer) || !mob.mayChase(nearest) || !mob.getSensing().hasLineOfSight(nearest)) return false;
            this.target = nearest;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return target != null && target.isAlive() && !mob.isLatched() && mob.mayChase(target)
                    && mob.getSensing().hasLineOfSight(target) && mob.distanceToSqr(target) < 72.0D * 72.0D;
        }

        @Override
        public void start() {
            mob.screamAt(target);
        }

        @Override
        public void tick() {
            if (target == null) return;
            if (leapTicks > 0) {
                leapTicks--;
                mob.getNavigation().stop();
                mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
                return;
            }
            mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (!mob.getSensing().hasLineOfSight(target)) {
                mob.getNavigation().stop();
                return;
            }
            int attached = attachedTo((ServerPlayer) target).size();
            if (attached >= 6) {
                mob.getNavigation().stop();
                return;
            }
            double distanceSqr = mob.distanceToSqr(target);
            if (distanceSqr <= 3.5D) {
                if (target instanceof ServerPlayer serverPlayer) {
                    mob.latchTo(serverPlayer);
                    mob.setTarget(null);
                    mob.getNavigation().stop();
                }
            } else if (distanceSqr >= 18.0D && distanceSqr <= 196.0D
                    && mob.onGround() && mob.level().getGameTime() >= nextLeapTick) {
                // Sudden forward pounce: the client model switches to its fully extended leap pose.
                Vec3 direction = new Vec3(target.getX() - mob.getX(), 0.0D,
                        target.getZ() - mob.getZ());
                if (direction.lengthSqr() > 0.001D) {
                    direction = direction.normalize();
                    mob.getNavigation().stop();
                    mob.setDeltaMovement(direction.scale(0.36D).add(0.0D, 0.43D, 0.0D));
                    mob.hurtMarked = true;
                    leapTicks = 9;
                    nextLeapTick = mob.level().getGameTime() + 100L;
                }
            } else {
                mob.getNavigation().moveTo(target, 1.28D);
            }
        }

        @Override
        public void stop() {
            target = null;
            mob.getNavigation().stop();
        }
    }
}
