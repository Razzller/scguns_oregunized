package net.razetka.scguns_oregunized.common.entity.mobs.centurion;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.razetka.scguns_oregunized.common.entity.ThrowingClubEntity;
import net.razetka.scguns_oregunized.init.ModItems;

public class CenturionThrowingClubAttackGoal extends Goal {
    private final CenturionEntity centurion;
    private LivingEntity target;
    private int maxDistance;
    private int preFireCooldown;
    private int cooldown;
    private Level level;

    public CenturionThrowingClubAttackGoal(CenturionEntity centurion) {
        this.centurion = centurion;
        this.maxDistance = 12;
        this.cooldown = (int) (Math.random() * 100 + 150);
        this.level = centurion.level();
    }

    @Override
    public boolean canUse() {
        target = centurion.getTarget();
        if (target != null && this.cooldown > 0) cooldown--;

        return  centurion.getTarget() != null &&
                this.cooldown <= 0 &&
                centurion.hasLineOfSight(target) &&
                centurion.distanceToSqr(target.getX(), target.getEyeY(), target.getZ()) < maxDistance * maxDistance;
    }

    @Override
    public boolean canContinueToUse() {
        return preFireCooldown > 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        centurion.preparingClub = true;
        preFireCooldown = 20;
        centurion.setItemInHand(InteractionHand.OFF_HAND, ModItems.THROWING_CLUB.get().getDefaultInstance());
    }

    @Override
    public void tick() {
        if (preFireCooldown > 0) preFireCooldown--;
    }

    @Override
    public void stop() {
        centurion.preparingClub = false;
        if (!level.isClientSide()) {
            centurion.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            double dx = target.getX() - centurion.getX();
            double dy = target.getEyeY() - centurion.getEyeY();
            double dz = target.getZ() - centurion.getZ();
            double distance = Math.sqrt(dx*dx + dy*dy + dz*dz);
            ThrowingClubEntity throwingClub = new ThrowingClubEntity(level, centurion, false);
            throwingClub.shoot(
                    dx / distance,
                    dy / distance,
                    dz / distance,
                    2, 2.0f);
            level.playSound(null, centurion.getX(), centurion.getY(), centurion.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.HOSTILE, 1.5F, 1.0F);
            level.addFreshEntity(throwingClub);
            cooldown = (int) (Math.random() * 100 + 150);
        }
    }
}
