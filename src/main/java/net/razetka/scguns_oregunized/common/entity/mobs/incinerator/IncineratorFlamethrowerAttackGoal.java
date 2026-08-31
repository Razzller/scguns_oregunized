package net.razetka.scguns_oregunized.common.entity.mobs.incinerator;

import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import top.ribs.scguns.entity.projectile.FireRoundEntity;
import top.ribs.scguns.init.ModEntities;
import top.ribs.scguns.init.ModItems;

public class IncineratorFlamethrowerAttackGoal extends Goal {
    private final IncineratorEntity incinerator;
    private LivingEntity target;
    private Level level;
    private int cooldown;
    private int maxDistance;
    private int preFireCD;
    private int inBetweenBurstsCD;
    private int burstsCD;
    private int burstAmount;
    private Vec3 spawnOffset;
    private Vec3 actualSpawnOffset;

    public IncineratorFlamethrowerAttackGoal(IncineratorEntity incinerator) {
        this.incinerator = incinerator;
        this.level = incinerator.level();
        this.maxDistance = 6;
        this.cooldown = 1;
        this.preFireCD = 0;
        this.inBetweenBurstsCD = 3;
        this.burstsCD = 20;
        this.burstAmount = 3;
        this.spawnOffset = new Vec3(0.0f, 0.875f, 1.125f).yRot(-this.incinerator.getYRot() * Mth.DEG_TO_RAD).add(this.incinerator.position());
    }

    @Override
    public boolean canUse() {
        this.target = incinerator.getTarget();
        if (this.cooldown > 0) cooldown--;
        return  target != null &&
                cooldown == 0;
    }



    @Override
    public void start() {
    }

    @Override
    public void tick() {
        if (!level.isClientSide()) {
            double distance = incinerator.distanceToSqr(target);
            boolean lineOfSight = incinerator.hasLineOfSight(target);
            if (distance > maxDistance * maxDistance || !lineOfSight) {
                incinerator.getNavigation().moveTo(target, 1.2);
            }
            else {
                incinerator.getNavigation().moveTo(target, 0.75);
                incinerator.getLookControl().setLookAt(this.target);
                if (burstsCD > 0) {
                    burstsCD--;
                } else {
                    startBurst();
                }
            }
        }
    }

    public void startBurst() {
        if (inBetweenBurstsCD > 0 && burstAmount > 0) {
            inBetweenBurstsCD--;
        }
        else {
            fireProjectile();
            inBetweenBurstsCD = 2;
            burstAmount--;
            if (burstAmount == 0) {
                burstsCD = (int) (Math.random() * 20 + 20);
                burstAmount = (int) (Math.random() * 4 + 3);
            }
        }
    }

    private void fireProjectile() {

        double zPosOffset = 0.4;
        FireRoundEntity fireRound = new FireRoundEntity(
                ModEntities.PROJECTILE.get(),
                level,
                incinerator,
                new ItemStack(ModItems.SPITFIRE.get()),
                ModItems.SPITFIRE.get(),
                ModItems.SPITFIRE.get().getGun());

        //double posX = incinerator.getX(); //- Math.sin(Math.toRadians(this.incinerator.getYRot()));
        //double posZ = incinerator.getZ(); //- Math.cos(Math.toRadians(this.getYRot())) * zPosOffset;
        double posX = incinerator.getX() - Math.cos(Math.toRadians(incinerator.getYRot())) * 0.05;
        double posZ = incinerator.getZ() - Math.sin(Math.toRadians(incinerator.getYRot()));
        fireRound.setPos(posX, incinerator.getY() + 0.75f, posZ);
        double dx = target.getX() - posX;
        double dy = target.getY() - incinerator.getY();
        double dz = target.getZ() - incinerator.getZ();

        fireRound.setDeltaMovement(
                dx * 2,
                dy * 2,
                dz * 2
        );
        level.addFreshEntity(fireRound);
        level.playSound(null, incinerator.getX(), incinerator.getY(), incinerator.getZ(), top.ribs.scguns.init.ModSounds.FLAMETHROWER_FIRE_2.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
    }
}
