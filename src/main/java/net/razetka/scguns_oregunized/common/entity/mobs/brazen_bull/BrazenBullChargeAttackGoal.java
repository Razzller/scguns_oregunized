package net.razetka.scguns_oregunized.common.entity.mobs.brazen_bull;

import galena.oreganized.index.OEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.common.IncendiaryGrenadeRing;

import java.util.EnumSet;

public class BrazenBullChargeAttackGoal extends Goal {
    private final BrazenBullEntity mob;
    private final double speedModifier;
    private final double chargeRange;
    private final int chargeCooldown;
    private int cooldownTicks;
    private int chargeTicks;
    private LivingEntity target;
    private boolean isCharging;

    public BrazenBullChargeAttackGoal(BrazenBullEntity mob, double speedModifier, double chargeRange, int chargeCooldown) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.chargeRange = chargeRange;
        this.chargeCooldown = chargeCooldown;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.cooldownTicks > 0) {
            this.cooldownTicks--;
            return false;
        }

        this.target = this.mob.getTarget();
        if (this.target == null) {
            return false;
        }

        double distanceToTarget = this.mob.distanceToSqr(this.target);
        return distanceToTarget <= this.chargeRange * this.chargeRange && distanceToTarget > 4.0;
    }

    @Override
    public boolean canContinueToUse() {
        return this.target != null && this.target.isAlive() && this.chargeTicks > 0;
    }

    @Override
    public void start() {
        this.isCharging = true;
        this.chargeTicks = 20;
        this.mob.setCharging(true);
        this.mob.level().broadcastEntityEvent(this.mob, (byte) 4);
    }

    @Override
    public void tick() {
        if (this.target == null) {
            return;
        }

        spawnSprintParticle();

        this.mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);

        if (this.chargeTicks > 0) {
            this.chargeTicks--;

            if (mob.isEnraged() && !mob.hasEffect(MobEffects.CONFUSION)) {  // Cannot create fire inside Choke Bombs
                IncendiaryGrenadeRing.spawnFlameParticles(mob.level(), mob.getPosition(0), 3f, 1f, mob.getRandom());
                IncendiaryGrenadeRing.applyEffects(mob.level(), mob.getPosition(0), 3f);
            }

            // Calculate charge direction
            double dx = this.target.getX() - this.mob.getX();
            double dy = this.target.getY() - this.mob.getY();
            double dz = this.target.getZ() - this.mob.getZ();
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

            if (distance > 0.1) {
                // Normalize and apply speed
                dx = (dx / distance) * this.speedModifier;
                dz = (dz / distance) * this.speedModifier;

                // Set movement
                this.mob.setDeltaMovement(dx, this.mob.getDeltaMovement().y, dz);

                // Check if we hit the target during charge
                if (this.mob.distanceToSqr(this.target) <= 2.0) {
                    this.performChargeAttack();
                }
            }
        }
    }

    @Override
    public void stop() {
        this.isCharging = false;
        this.mob.setCharging(false);
        this.cooldownTicks = this.chargeCooldown;
        this.target = null;
        this.chargeTicks = 0;
    }

    private void performChargeAttack() {
        if (this.target != null) {
            float chargeDamage = (float) this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
            this.target.hurt(this.mob.damageSources().mobAttack(this.mob), chargeDamage);
            this.target.addEffect(new MobEffectInstance(OEffects.STUNNING.get(), 100, 0, true, true));

            // Knockback
            double pX = target.getX() - mob.getX();
            double pZ = target.getZ() - mob.getZ();
            target.knockback(2.5f, pX, pZ);

            this.mob.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 1.0F);
        }
        this.chargeTicks = 0;
    }

    protected void spawnSprintParticle() {
        BlockPos blockpos = mob.getOnPosLegacy();
        BlockState blockstate = mob.level().getBlockState(blockpos);
        if(!blockstate.addRunningEffects(mob.level(), blockpos, mob))
            if (blockstate.getRenderShape() != RenderShape.INVISIBLE) {
                Vec3 vec3 = mob.getDeltaMovement();
                BlockPos blockpos1 = mob.blockPosition();
                double d0 = mob.getX() + (mob.getRandom().nextDouble() - 0.5D) * (double)mob.getDimensions(Pose.STANDING).width;
                double d1 = mob.getZ() + (mob.getRandom().nextDouble() - 0.5D) * (double)mob.getDimensions(Pose.STANDING).width;
                if (blockpos1.getX() != blockpos.getX()) {
                    d0 = Mth.clamp(d0, (double)blockpos.getX(), (double)blockpos.getX() + 1.0D);
                }

                if (blockpos1.getZ() != blockpos.getZ()) {
                    d1 = Mth.clamp(d1, (double)blockpos.getZ(), (double)blockpos.getZ() + 1.0D);
                }

                mob.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockstate).setPos(blockpos), d0, mob.getY() + 0.1D, d1, vec3.x * -4.0D, 1.5D, vec3.z * -4.0D);
            }

    }
}
