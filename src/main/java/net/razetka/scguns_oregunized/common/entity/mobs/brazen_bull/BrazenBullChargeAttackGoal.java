package net.razetka.scguns_oregunized.common.entity.mobs.brazen_bull;

import galena.oreganized.index.OEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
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

        this.mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);

        if (this.chargeTicks > 0) {
            this.chargeTicks--;

            if (mob.enraged) {
                float radius = 3f;
                IncendiaryGrenadeRing.spawnFlameParticles(mob.level(), mob.getPosition(0), radius, 1f, mob.getRandom());
                IncendiaryGrenadeRing.applyEffects(mob.level(), mob.getPosition(0), radius);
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
            double knockbackStrength = 2.0f;
            double dx = this.target.getX() - this.mob.getX();
            double dz = this.target.getZ() - this.mob.getZ();
            double distance = Math.sqrt(dx * dx + dz * dz);

            if (distance > 0) {
                this.target.setDeltaMovement(
                        this.target.getDeltaMovement().add(
                                (dx / distance) * knockbackStrength,
                                0.2,
                                (dz / distance) * knockbackStrength
                        )
                );
            }
            this.mob.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 1.0F);
        }
        this.chargeTicks = 0;
    }
}
