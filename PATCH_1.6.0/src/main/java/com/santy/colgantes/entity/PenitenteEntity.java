package com.santy.colgantes.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import com.santy.colgantes.registry.ModSounds;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class PenitenteEntity extends Monster {
    private long nextRoarTick;

    public PenitenteEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 240.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.315D)
                .add(Attributes.FOLLOW_RANGE, 128.0D)
                .add(Attributes.ATTACK_DAMAGE, 7.5D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.8D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.12D, true));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.55D));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        long time = Math.floorMod(this.level().getDayTime(), 24000L);
        if (time < 13000L || time >= 23000L) {
            dissolveAtDawn();
            return;
        }

        if (this.getTarget() != null && this.level().getGameTime() >= this.nextRoarTick) {
            this.nextRoarTick = this.level().getGameTime() + 180L;
            this.level().playSound(null, this.blockPosition(), ModSounds.PENITENTE_ROAR.get(),
                    net.minecraft.sounds.SoundSource.HOSTILE, 1.15F, 0.85F + this.random.nextFloat() * 0.08F);
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 55, 1));
            living.knockback(0.75D, this.getX() - living.getX(), this.getZ() - living.getZ());
            this.level().playSound(null, this.blockPosition(), ModSounds.PENITENTE_ATTACK.get(),
                    net.minecraft.sounds.SoundSource.HOSTILE, 1.3F, 0.78F + this.random.nextFloat() * 0.16F);
        }
        return hit;
    }

    private void dissolveAtDawn() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.8D,
                    this.getZ(), 28, 0.85D, 1.35D, 0.85D, 0.045D);
            serverLevel.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.0D,
                    this.getZ(), 10, 0.65D, 0.9D, 0.65D, 0.025D);
        }
        this.discard();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.PENITENTE_AMBIENT.get();
    }

    @Override
    protected int getAmbientSoundInterval() {
        return 105 + this.random.nextInt(96);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.PENITENTE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PENITENTE_DEATH.get();
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }
}
