package net.razetka.scguns_oregunized.common.entity.mobs.brazen_bull;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.ScGunsOregunized;
import net.razetka.scguns_oregunized.common.entity.ThrowingClubEntity;
import top.ribs.scguns.entity.throwable.GrenadeEntity;
import top.ribs.scguns.entity.throwable.ThrowableGrenadeEntity;
import top.ribs.scguns.init.ModSounds;

public class BrazenBullGrenadeAttackGoal extends Goal {
    private final BrazenBullEntity brazenBull;
    private LivingEntity target;
    private int maxDistance;
    private int preFireCooldown;
    private int cooldown;
    private Level level;

    public BrazenBullGrenadeAttackGoal(BrazenBullEntity brazenBull) {
        this.brazenBull = brazenBull;
        this.maxDistance = 16;
        this.cooldown = (int) (Math.random() * 100 + 150);
        this.level = brazenBull.level();
    }

    @Override
    public boolean canUse() {
        target = brazenBull.getTarget();
        if (target != null && this.cooldown > 0) cooldown--;
        return  brazenBull.getTarget() != null &&
                !brazenBull.isCharging() &&
                this.cooldown <= 0 &&
                brazenBull.hasLineOfSight(target) &&
                brazenBull.distanceToSqr(target.getX(), target.getEyeY(), target.getZ()) < maxDistance * maxDistance;
    }

    @Override
    public boolean canContinueToUse() {
        return preFireCooldown > 0 &&
                brazenBull.getTarget() != null;
    }

    @Override
    public void start() {
        preFireCooldown = 10;
        level.playSound(null, brazenBull.getX(), brazenBull.getY(), brazenBull.getZ(), ModSounds.ITEM_GRENADE_PIN.get(), SoundSource.HOSTILE, 2.0F, 1.0F);
    }

    @Override
    public void tick() {
        if (preFireCooldown > 0) preFireCooldown--;
    }

    @Override
    public void stop() {
        if (!level.isClientSide()) {
            Vec3 startPos = brazenBull.position().add(0, brazenBull.getEyeHeight(), 0);
            double dx = target.getX() - startPos.x;
            double dy = target.getEyeY() - startPos.y;
            double dz = target.getZ() - startPos.z;
            double distance = Math.sqrt(dx*dx + dy*dy + dz*dz);

            if (distance < 4.0) {
                return;
            }

            double timeToTarget = Math.sqrt(distance / 6.0);
            double velocityXZ = distance / timeToTarget;
            double velocityY = (dy + 0.5 * 9.81 * timeToTarget * timeToTarget * 0.08) / timeToTarget;

            double motionX = (dx / distance) * velocityXZ * 0.08;
            double motionY = velocityY * 0.08;
            double motionZ = (dz / distance) * velocityXZ * 0.08;

            ThrowableGrenadeEntity grenade = new ThrowableGrenadeEntity(level, brazenBull, 30);
            grenade.setPos(
                    startPos.x + (dx / distance) * 1.5,
                    startPos.y,
                    startPos.z + (dz / distance) * 1.5
            );
            grenade.setDeltaMovement(motionX, motionY, motionZ);
            level.playSound(null, brazenBull.getX(), brazenBull.getY(), brazenBull.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.HOSTILE, 1.5F, 1.0F);
            level.addFreshEntity(grenade);
            cooldown = brazenBull.isEnraged() ? ((int) (Math.random() * 80 + 50)) : ((int) (Math.random() * 100 + 150));
        }
    }
}
