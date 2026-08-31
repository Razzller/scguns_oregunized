package net.razetka.scguns_oregunized.common.entity.mobs.zGoals;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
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
import net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs.AbstractOregunizedGunnerEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.centurion.CenturionEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.tirone.TironeEntity;
import net.razetka.scguns_oregunized.init.ModTags;
import top.ribs.scguns.Config;
import top.ribs.scguns.common.FireMode;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.entity.ai.AIGunEvent;
import top.ribs.scguns.entity.ai.AIType;
import top.ribs.scguns.init.ModEffects;
import top.ribs.scguns.init.ModSounds;
import top.ribs.scguns.item.GunItem;

import java.util.List;

import static top.ribs.scguns.event.GunEventBus.ejectCasing;

/**
 * Author: Atoba Azul, Albatroz Feroz
 */
public class NewGunAttackGoal<T extends PathfinderMob> extends Goal  {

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
    private boolean strafingClockwise;
    private boolean strafingBackwards;
    protected boolean shouldStrafeBackwards = false;
    protected float strafeAmount = 0.0F;
    protected float strafeBackwardsAmount = 0.0F;

    protected int aimingStabilityTimer = 0;
    protected static final int MIN_AIM_TIME = 10;

    protected int burstIntervalTimer = 0;
    protected int remainingBursts = 0;
    protected int burstResetTimer = 0;

    protected int reloadTick = 0;
    protected boolean isReloading = false;

    protected boolean isPanicked = false;
    protected int panicTimer = 0;

    protected AIType aiType;

    protected Vec3 lastKnownPosition;

    protected int burstAmount;
    protected int burstTimer = 1;

    protected int overshootTicks = 0;

    protected int engagementDelay;

    protected static final float ROTATION_SPEED = 15.0F;
    private int shot_count = 1;
    private boolean canMelee = false;
    private int melee_timer = 0;

    private float burstMultiplier = 1;
    private float burstDelayMultiplier = 1;



    public NewGunAttackGoal(T shooter, ItemStack gunStack, float speedModifier, AIType aiType, int difficulty, float burstMultiplier, float burstDelayMultiplier) {
        this.shooter = shooter;
        this.speedModifier = speedModifier;
        this.attackTime = -1;
        this.aiType = aiType;
        this.burstMultiplier = burstMultiplier;
        this.burstDelayMultiplier = burstDelayMultiplier;
        shooter.addTag("AI_" + aiType.name());


        if (gunStack.getItem() instanceof GunItem gunItem) {
            Gun gun = gunItem.getModifiedGun(gunStack);
            this.idealRange = gun.getIdealAttackRange() * 4;
            this.minRange = gun.getMinAttackRange() * 2;
            if (gun.getGeneral().getWeaponType() == Gun.WeaponType.sniper) minRange = 12.0f;
        } else {
            this.idealRange = 15.0;
            this.minRange = 8.0;
        }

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

        burstDelayMultiplier *= getBurstDelayMultiplier(shooter.level().getDifficulty());
        float configBurstMultiplier = Config.COMMON.gameplay.mobBurstDelayMultiplier.get().floatValue();
        this.burstTimer = Math.max(1, (int)((10 - (difficulty * 4)) * burstDelayMultiplier * configBurstMultiplier));
    }

    private int additionalAttackTime(Difficulty difficulty) {
        return switch(difficulty) {
            case PEACEFUL -> 6;
            case EASY -> 3;
            case NORMAL -> 0;
            case HARD -> -3;
        };
    }

    private float getBurstDelayMultiplier(Difficulty difficulty) {
        return switch(difficulty) {
            case PEACEFUL -> 2.0F;
            case EASY -> 1.0F;
            case NORMAL -> 0.5F;
            case HARD -> 0.25F;
        };
    }

    private int getOvershootTime() {
        return switch(aiType) {
            case TACTICAL -> 15;
            case SMART -> 0;
            case DEFAULT -> 20;
            case RECKLESS -> 30;
            case COWARD -> 40;
        };
    }

    @Override
    public boolean canUse() {
        if (shooter.getTarget() != null && shooter.getTarget() instanceof Player player && player.isCreative() && player.isSpectator()) return false;
        return this.shooter.getTarget() != null && this.isHoldingGun() && !this.shooter.getTarget().isDeadOrDying();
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
        this.reloadTick = 0;
        this.isReloading = false;
        this.strafingTime = -1;
        this.shouldStrafe = false;
        this.aimingStabilityTimer = 0;
        if (shooter instanceof AbstractOregunizedGunnerEntity gunner) gunner.setReloading(false);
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
                    System.out.println("AYO BRO DON'T SHOOT");
                    canSeeTarget = false;
                }
                if ((shooter.getType().is(ModTags.Entities.WHITE_WOLF_MOBS) && entityHit.getEntity().getType().is(ModTags.Entities.WHITE_WOLF_MOBS))) {
                    System.out.println("FOR REAL FOR REAL DON'T");
                    canSeeTarget = false;
                }
            }

            if (canSeeTarget != sawTargetPreviously) {
                this.seeTime = 0;
            }

            if (this.isReloading) {
                ++this.seeTime;
            } else if (canSeeTarget) {
                this.lastKnownPosition = new Vec3(target.getX(), target.getY(), target.getZ());
                overshootTicks = getOvershootTime();
                ++this.seeTime;
            } else {
                if (this.aiType != AIType.RECKLESS) {
                    if (this.lastKnownPosition != null) {
                        Vec3 flankingPosition = findFlankingPosition(this.lastKnownPosition, target);
                        if (flankingPosition != null) {
                            this.shooter.getNavigation().moveTo(flankingPosition.x, flankingPosition.y, flankingPosition.z, this.speedModifier);
                        }
                    }
                }
                --this.seeTime;
                --overshootTicks;
            }

            if (this.aiType == AIType.COWARD &&
                    (this.shooter.getHealth() < (this.shooter.getMaxHealth() / 3) || this.shooter.invulnerableTime != 0)) {
                this.isPanicked = true;
                this.panicTimer = 20;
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

            // RELOADING
            if (heldItem.getTag().getInt("AmmoCount") <= 0) {
                if (!this.isReloading) {
                    if (this.aiType != AIType.RECKLESS) {
                        Vec3 coverLocation = findCoverLocation();
                        this.shooter.getNavigation().moveTo(coverLocation.x, coverLocation.y, coverLocation.z, this.speedModifier);
                    }
                    this.isReloading = true;
                    if (shooter instanceof AbstractOregunizedGunnerEntity gunner) gunner.setReloading(true);
                    this.reloadTick = gun.getReloads().getReloadTimer();
                    this.shooter.level().playSound(null, this.shooter.getX(), this.shooter.getY(), this.shooter.getZ(),
                            ModSounds.ITEM_PISTOL_RELOAD.get(), SoundSource.HOSTILE, 1.0F, 1F);
                } else if (this.reloadTick == 0) {
                    heldItem.getTag().putInt("AmmoCount", gun.getReloads().getMaxAmmo());
                    this.shooter.level().playSound(null, this.shooter.getX(), this.shooter.getY(), this.shooter.getZ(),
                            ModSounds.ITEM_PISTOL_COCK.get(), SoundSource.HOSTILE, 1.0F, 1F);
                    this.isReloading = false;
                    if (shooter instanceof AbstractOregunizedGunnerEntity gunner) gunner.setReloading(false);
                } else {
                    this.shooter.getNavigation().stop();
                    --this.reloadTick;
                }
                return;
            }

            if (this.shooter.level().random.nextFloat() < 0.1 && this.aiType != AIType.RECKLESS) {
                Vec3 flankingPosition = findFlankingPosition(this.lastKnownPosition, target);
                if (flankingPosition != null) {
                    this.shooter.getNavigation().moveTo(flankingPosition.x, flankingPosition.y, flankingPosition.z, this.speedModifier);
                }
            }

            boolean inRange = distanceToTarget <= this.attackRadiusSqr;
            boolean tooClose = distanceToTarget < (this.minRange * this.minRange);
            boolean isMovingFast = this.shooter.getDeltaMovement().horizontalDistanceSqr() > 0.01;
            boolean isNavigating = !this.shooter.getNavigation().isDone();

            if (!inRange || !canSeeTarget) {
                if (this.shooter.tickCount % 20 == 0 || this.shooter.getNavigation().isDone()) {
                    if (this.aiType == AIType.RECKLESS) {
                        this.shooter.getNavigation().moveTo(target, this.speedModifier);
                    }
                    else {
                        this.shooter.getNavigation().moveTo(target, this.speedModifier / 0.75);
                    }
                }
                if (this.aiType == AIType.RECKLESS && !tooClose && !isNavigating) {
                    this.shooter.getNavigation().moveTo(target, this.speedModifier * 0.5);
                }

                this.shouldStrafe = false;
                this.strafingTime = -1;
                this.aimingStabilityTimer = 0;
            } else if (tooClose && this.aiType != AIType.RECKLESS ) {
                Vec3 awayVector = this.shooter.position().subtract(target.position()).normalize();
                Vec3 retreatPos = this.shooter.position().add(awayVector.scale(2.0));

                if (this.melee_timer > 0) {
                    this.shooter.getLookControl().setLookAt(target);
                    this.shooter.getNavigation().stop();
                } else {
                    this.shooter.getNavigation().moveTo(retreatPos.x, retreatPos.y, retreatPos.z, this.speedModifier * 1.25);
                }

                this.shouldStrafe = false;
                this.strafingTime = -1;
                this.aimingStabilityTimer = 0;
            } else {
                if (this.aiType != AIType.RECKLESS) {
                    this.shooter.getNavigation().stop();
                    if (distanceToTarget <= this.idealRange && this.seeTime >= 20) {
                        this.shooter.getNavigation().stop();
                        ++this.strafingTime;
                    } else {
                        this.strafingTime = -1;
                    }

                    if (this.strafingTime >= 20) {
                        if ((double) this.shooter.getRandom().nextFloat() < 0.3D) {
                            this.strafingClockwise = !this.strafingClockwise;
                        }

                        this.strafingTime = 0;
                    }

                    if (this.strafingTime > -1) {
                        this.strafingBackwards = !(distanceToTarget > (minRange * 2f));

                        this.shooter.getMoveControl().strafe(this.strafingBackwards ? -0.5F : 0.5F, this.strafingClockwise ? 0.5F : -0.5F);
                    }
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
            boolean canShootWhileMoving = this.aiType == AIType.RECKLESS ||
                    (this.aiType != AIType.SMART && !isNavigating);
            boolean smartShouldShoot = this.aiType == AIType.SMART &&
                    !isNavigating &&
                    !isMovingFast &&
                    this.shooter.getNavigation().isDone();

            // MELEE
            if (target.distanceToSqr(this.shooter) < 3.0*3.0 && this.melee_timer <= 0 ) {
                this.shooter.getLookControl().setLookAt(target);
                target.hurt(this.shooter.damageSources().mobAttack(this.shooter), (float) this.shooter.getAttributeBaseValue(Attributes.ATTACK_DAMAGE));

                double pX = shooter.getX() - target.getX();
                double pZ = shooter.getZ() - target.getZ();
                target.knockback(this.shooter.getAttributeBaseValue(Attributes.ATTACK_KNOCKBACK) * 0.5f, pX, pZ);
                this.melee_timer = 20;
                this.attackTime = this.attackTime + 15;
            }
            else if ((canSeeTarget && this.seeTime >= 5 && isStableAndAimed)) {
                if (this.shooter.getMainHandItem().getTag().getInt("AmmoCount") > 0) {
                    if (--this.attackTime <= 0) {
                        if (!tooClose) {
                            shoot(target, gun);
                        }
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
        if (this.shooter.hasEffect(ModEffects.BLINDED.get())) {
            return;
        }

        ItemStack heldItem = this.shooter.getMainHandItem();
        AIGunEvent.performGunAttack(this.shooter, target, heldItem, gun, this.accuracyModifier);

        int baseRate = gun.getGeneral().getRate() + 1;
        int ammoCount = gun.getReloads().getMaxAmmo();
        float configMultiplier = Config.COMMON.gameplay.mobFireRateMultiplier.get().floatValue();

        this.attackTime = (int)(baseRate * configMultiplier);
        int additionalBurstDelayMutliplier = (countNearbyGunners(this.shooter.level(), shooter.getEyePosition()) * 6) - 6;

        if (gun.getGeneral().getFireMode() == FireMode.AUTOMATIC) {
            if (this.shot_count >= Math.floor((double) ammoCount / 5 * burstMultiplier + Math.random() * 6 - 2)) {
                this.attackTime = (int) (this.attackTime + Math.random() * 20 + 10 + additionalBurstDelayMutliplier);
                this.shot_count = 0;
            }
        }
        else if (gun.getGeneral().getFireMode() == FireMode.BURST) {
            if (this.shot_count >= (double) gun.getGeneral().getBurstAmount()) {
                this.attackTime = this.attackTime + gun.getGeneral().getBurstCooldown() + 5 + additionalBurstDelayMutliplier;
                if (shooter instanceof TironeEntity && hasNearbyCenturions(shooter.level(), shooter.getEyePosition())) this.attackTime *= 0.75f;
                this.shot_count = 0;
            }
        }
        else {
            attackTime = (int) (this.attackTime + Math.random() * 8 + 4 + additionalAttackTime(target.level().getDifficulty()) + additionalBurstDelayMutliplier);
            if (shooter instanceof TironeEntity && hasNearbyCenturions(shooter.level(), shooter.getEyePosition())) this.attackTime *= 0.75f;
            if (gun.getGeneral().getWeaponType() == Gun.WeaponType.sniper) attackTime *= 3;
            this.shot_count = 0;
        }

//        if (this.shooter instanceof AbstractGravekeeperGunnerEntity animatable) {
//            animatable.triggerAnim("Shoot", "shoot");
//        }

        this.shot_count++;


        consumeAmmo(heldItem);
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

    private void consumeAmmo(ItemStack itemStack) {
        itemStack.getTag().putInt("AmmoCount", itemStack.getTag().getInt("AmmoCount") - 1);
    }


    // Flanking behaviour,
    // Author: MigaMi
    private Vec3 findFlankingPosition(Vec3 lastKnownPosition, LivingEntity target) {
        Vec3 mobPos = this.shooter.position();

        if (lastKnownPosition == null) {
            return null;
        }

        Vec3 directionToTarget = lastKnownPosition.subtract(mobPos).normalize();

        for (int i = 0; i < 5; i++) {
            Vec3 offset = directionToTarget.cross(Vec3.atLowerCornerOf(Direction.UP.getNormal())).scale(3).add(randomOffset());
            Vec3 flankingPosition = mobPos.add(offset);

            if (this.shooter.level().getBlockState(BlockPos.containing(flankingPosition)).isAir() &&
                    this.shooter.getSensing().hasLineOfSight(target)) {
                return flankingPosition;
            }
        }
        return null;
    }


    private Vec3 randomOffset() {
        return new Vec3(
                this.shooter.getRandom().nextDouble() - 0.5,
                0,
                this.shooter.getRandom().nextDouble() - 0.5
        ).scale(2);
    }

    private Vec3 findCoverLocation() {
        Vec3 targetPos = new Vec3(this.shooter.getTarget().getX(), this.shooter.getTarget().getY(), this.shooter.getTarget().getZ());
        Vec3 mobPos = this.shooter.position();
        return mobPos.add(mobPos.subtract(targetPos).normalize().scale(3));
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

    private boolean hasNearbyCenturions(Level level, Vec3 pos) {
        float SEARCH_RADIUS = 32;
        if (level.isClientSide) return false;

        AABB searchArea = new AABB(
                pos.x - SEARCH_RADIUS, pos.y - 20, pos.z - SEARCH_RADIUS,
                pos.x + SEARCH_RADIUS, pos.y + 40, pos.z + SEARCH_RADIUS
        );

        List<CenturionEntity> centurions = level.getEntitiesOfClass(CenturionEntity.class, searchArea);

        return !centurions.isEmpty();
    }
}
