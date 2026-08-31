package net.razetka.scguns_oregunized.common.entity.mobs.zGoals;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class StrafeWhenLookedAtGoal extends Goal {
    protected final PathfinderMob entity;
    protected int strafeTime;

    public StrafeWhenLookedAtGoal(PathfinderMob entity) {
        this.entity = entity;
        this.strafeTime = 0;
    }
    @Override
    public boolean canUse() {
        if (this.entity.getRandom().nextInt(reducedTickDelay(10)) != 0) {
            if (entity.getTarget() != null) {
                LivingEntity target = entity.getTarget();

                return target instanceof Player player && isLookingAtMe(player);
            }
        }
            return false;
    }

    @Override
    public void start() {
        strafeTime = 15;
    }

    @Override
    public void tick() {
        if (strafeTime > 0) {
            strafeTime -= 1;
            float strafeDirection = this.entity.getRandom().nextBoolean() ? 1.0F : -1.0F;
            this.entity.getMoveControl().strafe(0.0F, strafeDirection);
        }
    }

    boolean isLookingAtMe(Player pPlayer) {
        Vec3 vec3 = pPlayer.getViewVector(1.0F).normalize();
        Vec3 vec31 = new Vec3(entity.getX() - pPlayer.getX(), entity.getEyeY() - pPlayer.getEyeY(), entity.getZ() - pPlayer.getZ());
        double d0 = vec31.length();
        vec31 = vec31.normalize();
        double d1 = vec3.dot(vec31);
        return d1 > 1.0D - 0.025D / d0 && pPlayer.hasLineOfSight(entity);

    }
}
