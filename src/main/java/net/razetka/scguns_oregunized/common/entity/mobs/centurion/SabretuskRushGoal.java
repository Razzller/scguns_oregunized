package net.razetka.scguns_oregunized.common.entity.mobs.centurion;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

public class SabretuskRushGoal extends Goal {
    CenturionEntity centurion;
    final double speedModifier;


    public SabretuskRushGoal(CenturionEntity centurion, float speedModifier) {
        this.centurion = centurion;
        this.speedModifier = speedModifier;
    }

    @Override
    public boolean canUse() {
        return centurion.getTarget() != null && centurion.hasShot;
    }

    @Override
    public void tick() {
        LivingEntity target = centurion.getTarget();
        if (centurion.tickCount % 5  == 0) {
            centurion.getNavigation().moveTo(target, speedModifier);
            if (!centurion.isSprinting()) centurion.setSprinting(true);


            if (target.distanceToSqr(this.centurion) < 3.0 * 3.0) {
                this.centurion.getLookControl().setLookAt(target);
                target.hurt(this.centurion.damageSources().mobAttack(this.centurion), (float) this.centurion.getAttributeBaseValue(Attributes.ATTACK_DAMAGE));

                double pX = centurion.getX() - target.getX();
                double pZ = centurion.getZ() - target.getZ();
                target.knockback(this.centurion.getAttributeBaseValue(Attributes.ATTACK_KNOCKBACK) * 0.5f, pX, pZ);
                centurion.hasShot = false;

                Vec3 awayVector = centurion.position().subtract(target.position()).normalize();
                Vec3 retreatPos = centurion.position().add(awayVector.scale(2.0));

                this.centurion.getNavigation().moveTo(retreatPos.x, retreatPos.y, retreatPos.z, this.speedModifier * 1.3f);
            }
        }
    }
}
