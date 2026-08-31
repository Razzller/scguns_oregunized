package net.razetka.scguns_oregunized.common.entity.mobs.gatekeeper;

import galena.oreganized.index.OEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import static net.razetka.scguns_oregunized.common.entity.LeadRoundProjectileEntity.spawnParticles;


public class GatekeeperCritAttackGoal extends Goal {
    private final Mob mob;
    private final Level level;
    private LivingEntity target;
    private int cooldown;
    private boolean attacked;
    private final float yd;
    private int maxJumpDistance;

    public GatekeeperCritAttackGoal(Mob mob, float pYd) {
        this.mob = mob;
        this.level = mob.level();
        this.cooldown = 100;
        this.yd = pYd;
        this.attacked = false;
        this.maxJumpDistance = 8;
    }

    @Override
    public boolean canUse() {
        this.target = mob.getTarget();
        if (attacked) {return false;}
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        } else {
            if (this.target != null && this.target.isAlive()) {
                double distance = this.mob.distanceToSqr(this.target);

                return  distance <= 36 &&
                        mob.onGround() &&
                        mob.hasLineOfSight(this.target);
            } else {
                return false;
            }
        }
    }

    @Override
    public boolean canContinueToUse() {
        return !this.mob.onGround() && !this.attacked;
    }

    @Override
    public void start() {
        Vec3 deltaMovement = this.mob.getDeltaMovement();
        double dx = this.target.getX() - this.mob.getX();
        double dy = this.target.getY() - this.mob.getY();
        double dz = this.target.getZ() - this.mob.getZ();
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        double verticalDistance = Math.sqrt(dy * dy);
        dx /= horizontalDistance;
        dz /= horizontalDistance;
        double horzDistanceRatio = Math.min(horizontalDistance / maxJumpDistance, 1.0F);
        double vertDistanceRatio = Math.min(verticalDistance / maxJumpDistance, 1.0F);
        double horizontalVelocity = 2 * (0.7 + horzDistanceRatio * 0.3);
        double verticalVelocity = 0.35 + vertDistanceRatio * 0.5;
        if (dy > (double)0.0F) {
            verticalVelocity += Math.min(dy * 0.3, 0.5F);
        }

        this.mob.setDeltaMovement(dx * horizontalVelocity, verticalVelocity, dz * horizontalVelocity);
        cooldown = 400;
    }

    @Override
    public void tick() {
        if (this.mob.distanceToSqr(this.target) <= (double)4.5F) {
            performAttack(target);
        }
    }

    public void performAttack(LivingEntity target) {
        attacked = true; // Prevent the Gatekeeper from dealing damage multiple times
        mob.swing(mob.getUsedItemHand());
        if (!level.isClientSide()) {
            float damage = (float) (this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.3);
            target.hurt(mob.damageSources().mobAttack(mob), damage);
            target.addEffect(new MobEffectInstance(OEffects.STUNNING.get(), 300, 0, true, true));
            float pitch = (0.8F + level.random.nextFloat() * 0.4F);

            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.2F, pitch);
            target.knockback(2, -Mth.sin(mob.getYRot() *  Mth.DEG_TO_RAD), -Mth.cos(mob.getYRot() * Mth.DEG_TO_RAD));
            spawnParticles(target, level);
        }
    }

    @Override
    public void stop() {
        attacked = false;
    }
}
