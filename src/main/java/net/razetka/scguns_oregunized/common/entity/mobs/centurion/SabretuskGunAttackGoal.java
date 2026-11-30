package net.razetka.scguns_oregunized.common.entity.mobs.centurion;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.init.ModTags;
import top.ribs.scguns.Config;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.entity.ai.AIGunEvent;
import top.ribs.scguns.entity.ai.AIType;
import top.ribs.scguns.init.ModEffects;
import top.ribs.scguns.item.GunItem;

import java.util.List;

import static top.ribs.scguns.event.GunEventBus.ejectCasing;

/**
 * Author: Atoba Azul, Albatroz Feroz
 */
public class SabretuskGunAttackGoal<T extends CenturionEntity> extends Goal  {

    protected final T shooter;
    protected final double speedModifier;
    protected int seeTime;
    protected int attackTime;
    protected final float attackRadiusSqr;
    protected double idealRange;
    protected double minRange;

    protected float accuracyModifier = 1.0F;

    protected int strafingTime = -1;
    protected boolean shouldStrafe = false;
    protected float strafeSidewaysAmount = 0.0F;
    protected float strafeBackwardsAmount = 0.0F;
    protected boolean shouldStrafeBackwards = false;
    protected boolean shouldStrafeSideways = false;

    protected int aimingStabilityTimer = 0;
    protected static final int MIN_AIM_TIME = 10;

    protected boolean isPanicked = false;
    protected int panicTimer = 0;

    protected AIType aiType;

    protected Vec3 lastKnownPosition;

    protected int burstAmount;
    protected int burstTimer = 1;


    protected static final float ROTATION_SPEED = 15.0F;
    private int melee_timer = 0;



    public SabretuskGunAttackGoal(T shooter, float speedModifier, AIType aiType, int difficulty) {
        this.shooter = shooter;
        this.speedModifier = speedModifier;
        this.attackTime = -1;
        this.aiType = aiType;
        shooter.addTag("AI_" + aiType.name());


        this.idealRange = 10.0;
        this.minRange = 3.0;


        this.attackRadiusSqr = (float) (this.idealRange * this.idealRange);

        if (this.shooter.getTarget() != null) {
            this.lastKnownPosition = this.shooter.getTarget().position();
        }

        float baseAccuracy = switch(aiType) {
            case TACTICAL -> 2.5F;
            case SMART -> 2.2F;
            case DEFAULT -> 2.0F;
            case RECKLESS -> 1.5F;
            case COWARD -> 1.5F;
        };




        float difficultyBonus = 0.75F + ((difficulty - 1) * 0.3F);
        this.accuracyModifier = baseAccuracy * difficultyBonus;
        this.accuracyModifier -= countNearbyGunners(shooter.level(), shooter.getEyePosition()) / 5f;
        if (shooter.hasEffect(MobEffects.CONFUSION)) accuracyModifier /= 2;

        this.burstAmount = 10 + (difficulty / 2);
    }

    private int additionalAttackTime(Difficulty difficulty) {
        return switch(difficulty) {
            case PEACEFUL -> 6;
            case EASY -> 3;
            case NORMAL -> 0;
            case HARD -> -3;
        };
    }



    @Override
    public boolean canUse() {
        if (shooter.getTarget() != null && shooter.getTarget() instanceof Player player && player.isCreative() && player.isSpectator()) return false;
        return this.shooter.getTarget() != null && this.isHoldingGun() && !this.shooter.getTarget().isDeadOrDying() && !this.shooter.hasShot;
    }

    protected boolean isHoldingGun() {
        return this.shooter.isHolding((itemStack) -> itemStack.getItem() instanceof GunItem);
    }

    @Override
    public void start() {
        super.start();
        this.shooter.setAggressive(true);
    }

    @Override
    public void stop() {
        super.stop();
        this.shooter.setAggressive(false);
        this.seeTime = 0;
        this.attackTime = -1;
        this.shooter.stopUsingItem();
        this.strafingTime = -1;
        this.shouldStrafe = false;
        this.aimingStabilityTimer = 0;
        this.shooter.removeTag("AI_" + this.aiType.name());

    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.shooter.getTarget();
        ItemStack heldItem = this.shooter.getMainHandItem();
        this.melee_timer--;
        if (this.melee_timer == 0) {
            this.melee_timer = 0;
        }
        if (this.shooter.hasEffect(ModEffects.BLINDED.get()) || this.shooter.hasEffect(ModEffects.DEAFENED.get()))
            this.isPanicked = true;


        if (target != null && heldItem.getItem() instanceof GunItem gunItem) {
            Gun gun = gunItem.getModifiedGun(heldItem);

            double distanceToTarget = this.shooter.distanceToSqr(target.getX(), target.getY(), target.getZ());
            boolean canSeeTarget = this.shooter.getSensing().hasLineOfSight(target);
            boolean sawTargetPreviously = this.seeTime > 0;

            HitResult raycast = this.shooter.pick(this.idealRange, 0.0F, false);
            if (raycast.getType() == HitResult.Type.ENTITY) {
                EntityHitResult entityHit = (EntityHitResult) raycast;
                if ((shooter.getType().is(ModTags.Entities.WHITE_WOLF_MOBS) && entityHit.getEntity().getType().is(ModTags.Entities.WHITE_WOLF_MOBS)) ||
                        (shooter.getType().is(ModTags.Entities.STELLAR_ORDER_MOBS) && entityHit.getEntity().getType().is(ModTags.Entities.STELLAR_ORDER_MOBS))) {
                    canSeeTarget = false;
                }
                if ((shooter.getType().is(ModTags.Entities.WHITE_WOLF_MOBS) && entityHit.getEntity().getType().is(ModTags.Entities.WHITE_WOLF_MOBS))) {
                    canSeeTarget = false;
                }
            }

            if (canSeeTarget != sawTargetPreviously) {
                this.seeTime = 0;
            }

            if (canSeeTarget) {
                this.lastKnownPosition = new Vec3(target.getX(), target.getY(), target.getZ());
                ++this.seeTime;
            } else {
                --this.seeTime;
            }


            // PANIC
            if (this.isPanicked) {
                if (this.shooter.tickCount % 10 == 0) {
                    Vec3 vec3 = DefaultRandomPos.getPos(this.shooter, 5, 4);
                    if (vec3 != null) {
                        this.shooter.getNavigation().moveTo(vec3.x, vec3.y, vec3.z, this.speedModifier * 1.5);
                    }
                }
                this.panicTimer--;
                if (this.panicTimer <= 0) {
                    this.isPanicked = false;
                }
                return;
            }

            boolean inRange = distanceToTarget <= this.attackRadiusSqr;
            boolean tooClose = distanceToTarget < (this.minRange * this.minRange);
            boolean isMovingFast = this.shooter.getDeltaMovement().horizontalDistanceSqr() > 0.01;
            boolean isNavigating = !this.shooter.getNavigation().isDone();

            if (!inRange || !canSeeTarget) {
                if (this.shooter.tickCount % 20 == 0 || this.shooter.getNavigation().isDone()) {
                    this.shooter.getNavigation().moveTo(target, this.speedModifier);
                }
                this.shouldStrafe = false;
                this.strafingTime = -1;
                this.aimingStabilityTimer = 0;

            // RETREAT
            } else if (tooClose) {
                Vec3 awayVector = this.shooter.position().subtract(target.position()).normalize();
                Vec3 retreatPos = this.shooter.position().add(awayVector.scale(2.0));

                if (!shooter.isSprinting()) shooter.setSprinting(true);

                if (this.melee_timer > 0) {
                    this.shooter.getLookControl().setLookAt(target);
                    this.shooter.getNavigation().stop();
                } else {
                    this.shooter.getNavigation().moveTo(retreatPos.x, retreatPos.y, retreatPos.z, this.speedModifier);
                }

                this.shouldStrafe = false;
                this.strafingTime = -1;
                this.aimingStabilityTimer = 0;
            // STRAFE
            } else {
                if (shooter.isSprinting()) shooter.setSprinting(false);
                this.shooter.getNavigation().stop();


                this.shouldStrafeBackwards = (distanceToTarget < (minRange * minRange * 2f));
                if (this.strafingTime < 0) {
                    this.shouldStrafe = true;
                    this.shouldStrafeSideways = true;
                    this.strafingTime = 20 + this.shooter.getRandom().nextInt(20);
                    this.strafeSidewaysAmount = this.shooter.getRandom().nextBoolean() ? 0.5F : -0.5F;
                }

                if (this.strafingTime > 0) {
                    this.shooter.getMoveControl().strafe(this.shouldStrafeBackwards ? -1F : 1F, this.strafeSidewaysAmount);
                }
            }

            if (canSeeTarget && !isMovingFast) {
                updateSmoothRotation(target);
                if (this.aimingStabilityTimer < MIN_AIM_TIME) {
                    this.aimingStabilityTimer++;
                }
            } else if (canSeeTarget && this.aiType == AIType.SMART && isNavigating) {
                this.aimingStabilityTimer = 0;
            } else {
                this.aimingStabilityTimer = 0;
            }

            boolean isStableAndAimed = this.aimingStabilityTimer >= MIN_AIM_TIME;

            // MELEE
            if (target.distanceToSqr(this.shooter) < 3.0 * 3.0 && this.melee_timer <= 0 ) {
                this.shooter.getLookControl().setLookAt(target);
                target.hurt(this.shooter.damageSources().mobAttack(this.shooter), (float) this.shooter.getAttributeBaseValue(Attributes.ATTACK_DAMAGE));

                double pX = shooter.getX() - target.getX();
                double pZ = shooter.getZ() - target.getZ();
                target.knockback(this.shooter.getAttributeBaseValue(Attributes.ATTACK_KNOCKBACK) * 1.0f, pX, pZ);
                this.melee_timer = 20;
                this.attackTime = this.attackTime + 15;

                Vec3 awayVector = this.shooter.position().subtract(target.position()).normalize();
                Vec3 retreatPos = this.shooter.position().add(awayVector.scale(2.0));

                if (!shooter.isSprinting()) shooter.setSprinting(true);
                this.shooter.getNavigation().moveTo(retreatPos.x, retreatPos.y, retreatPos.z, this.speedModifier * 1.5f);

            }
            else if (canSeeTarget && this.seeTime >= 5 && isStableAndAimed && !this.shooter.hasShot) {
                if (--this.attackTime <= 0) {
                    if (!tooClose) {
                        shoot(target, gun);
                        this.shooter.hasShot = true;
                    }
                }
            }
        }
    }


    private void updateSmoothRotation(LivingEntity target) {
        Vec3 targetPos = target.position().add(0, target.getEyeHeight() * 0.8, 0);
        Vec3 shooterPos = this.shooter.position().add(0, this.shooter.getEyeHeight(), 0);
        Vec3 toTarget = targetPos.subtract(shooterPos);

        double horizontalDist = Math.sqrt(toTarget.x * toTarget.x + toTarget.z * toTarget.z);
        float desiredYaw = (float)(Math.atan2(toTarget.z, toTarget.x) * (180.0 / Math.PI)) - 90.0F;
        float desiredPitch = (float)(-(Math.atan2(toTarget.y, horizontalDist) * (180.0 / Math.PI)));

        float yawDiff = desiredYaw - this.shooter.getYRot();
        while (yawDiff > 180.0F) yawDiff -= 360.0F;
        while (yawDiff < -180.0F) yawDiff += 360.0F;

        float newYaw = this.shooter.getYRot() + Math.max(-ROTATION_SPEED, Math.min(ROTATION_SPEED, yawDiff));
        float newPitch = this.shooter.getXRot() + Math.max(-ROTATION_SPEED, Math.min(ROTATION_SPEED, desiredPitch - this.shooter.getXRot()));

        this.shooter.setYRot(newYaw);
        this.shooter.setXRot(newPitch);
        this.shooter.setYHeadRot(newYaw);

        this.shooter.yBodyRot = newYaw;
        this.shooter.yBodyRotO = this.shooter.yBodyRot;
        this.shooter.yHeadRot = newYaw;
        this.shooter.yHeadRotO = this.shooter.yHeadRot;
    }

    private void shoot(LivingEntity target, Gun gun) {
        this.shooter.hasShot = true;

        if (this.shooter.hasEffect(ModEffects.BLINDED.get())) {
            return;
        }

        ItemStack heldItem = this.shooter.getMainHandItem();
        AIGunEvent.performGunAttack(this.shooter, target, heldItem, gun, this.accuracyModifier);

        int baseRate = gun.getGeneral().getRate() * 12;
        float configMultiplier = Config.COMMON.gameplay.mobFireRateMultiplier.get().floatValue();

        this.attackTime = (int)(baseRate * configMultiplier);
        int additionalBurstDelayMutliplier = (countNearbyGunners(this.shooter.level(), shooter.getEyePosition()) * 6) - 6;

        attackTime = (int) (this.attackTime + Math.random() * 8 + 4 + additionalAttackTime(target.level().getDifficulty()) + additionalBurstDelayMutliplier);


        if (this.shooter.getMainHandItem().getItem() instanceof GunItem) {
            ejectCasing(this.shooter.level(), this.shooter, false);
        }
        ResourceLocation fireSound = gun.getSounds().getFire();
        if(fireSound != null) {
            double posX = this.shooter.getX();
            double posY = this.shooter.getY() + this.shooter.getEyeHeight();
            double posZ = this.shooter.getZ();
            float volume = Config.COMMON.gameplay.mobGunfireVolume.get();
            float pitch = 0.9F + this.shooter.level().random.nextFloat() * 0.2F;
            this.shooter.level().playSound(null, posX, posY, posZ, SoundEvent.createVariableRangeEvent(fireSound), SoundSource.HOSTILE, volume - 0.5F, pitch);
        }
    }


    private int countNearbyGunners(Level level, Vec3 pos) {
        float SEARCH_RADIUS = 32;
        if (level.isClientSide) return 0;

        AABB searchArea = new AABB(
                pos.x - SEARCH_RADIUS, pos.y - 20, pos.z - SEARCH_RADIUS,
                pos.x + SEARCH_RADIUS, pos.y + 40, pos.z + SEARCH_RADIUS
        );

        List<LivingEntity> gunners = level.getEntitiesOfClass(LivingEntity.class, searchArea);
        gunners.removeIf(entity -> !(entity.getMainHandItem().getItem() instanceof GunItem));

        return gunners.size();
    }
}
