package net.razetka.scguns_oregunized.common.entity.mobs.firebug;

import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import top.ribs.scguns.entity.projectile.FireRoundEntity;
import top.ribs.scguns.init.ModEntities;
import top.ribs.scguns.init.ModItems;
import top.ribs.scguns.init.ModSounds;
import top.ribs.scguns.item.GunItem;

public class FirebugFlamethrowerAttackGoal extends Goal {
    private final FirebugEntity firebug;
    private LivingEntity target;
    private Level level;
    private int cooldown;
    private int maxDistance;
    private int inBetweenBurstsCD;
    private int burstsCD;
    private int burstAmount;

    public FirebugFlamethrowerAttackGoal(FirebugEntity incinerator) {
        this.firebug = incinerator;
        this.level = incinerator.level();
        this.maxDistance = 9;
        this.cooldown = 1;
        this.inBetweenBurstsCD = 3;
        this.burstsCD = 20;
        this.burstAmount = 3;
    }

    @Override
    public boolean canUse() {
        this.target = firebug.getTarget();
        if (this.cooldown > 0) cooldown--;
        return  target != null &&
                cooldown == 0 &&
                firebug.hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        this.target = firebug.getTarget();
        if (this.cooldown > 0) cooldown--;
        return  target != null &&
                cooldown == 0;
    }

    @Override
    public void stop() {
        if (firebug.isSprinting()) firebug.setSprinting(false);
    }

    @Override
    public void tick() {
        if (!level.isClientSide()) {
            double distance = firebug.distanceToSqr(target);
            boolean lineOfSight = firebug.hasLineOfSight(target);
            if (distance > maxDistance * maxDistance || !lineOfSight) {
                firebug.getNavigation().moveTo(target, 1.0f);
                if (!firebug.isSprinting()) firebug.setSprinting(true);
            }
            else {
                firebug.getNavigation().moveTo(target,  0.75f);
                firebug.getLookControl().setLookAt(this.target);
                if (firebug.isSprinting()) firebug.setSprinting(false);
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
        } else if (!firebug.hasEffect(MobEffects.CONFUSION))  { // Cannot fire inside Choke Bombs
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
        double turretOffsetBack = -0.4;
        double spawnHeight = firebug.getY() + firebug.getBbHeight();
        double spawnX = firebug.getX() - Math.sin(Math.toRadians(firebug.getYRot())) * turretOffsetBack;
        double spawnZ = firebug.getZ() + Math.cos(Math.toRadians(firebug.getYRot())) * turretOffsetBack;
        GunItem gun = ModItems.SPITFIRE.get();
        FireRoundEntity fireround = new FireRoundEntity(ModEntities.FIRE_ROUND_PROJECTILE.get(), firebug.level(), firebug, gun.getDefaultInstance(), gun, gun.getGun());
        fireround.setPos(spawnX, spawnHeight, spawnZ);
        double dx = target.getX() - spawnX;
        double dy = target.getEyeY() - spawnHeight + 0.25;
        double dz = target.getZ() - spawnZ;
        double speed = 1.5;

        Vec3 vec3 = (new Vec3(dx, dy, dz)).normalize().scale(speed);
        fireround.setDeltaMovement(vec3);
        double d0 = vec3.horizontalDistance();
        fireround.setYRot((float)(Mth.atan2(vec3.x, vec3.z) * (double)(180F / (float)Math.PI)));
        fireround.setXRot((float)(Mth.atan2(vec3.y, d0) * (double)(180F / (float)Math.PI)));
        fireround.yRotO = fireround.getYRot();
        fireround.xRotO = fireround.getXRot();

        firebug.level().addFreshEntity(fireround);
        level.playSound(null, firebug.getX(), firebug.getY(), firebug.getZ(), ModSounds.FLAMETHROWER_FIRE_2.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
    }
}
