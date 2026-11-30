package net.razetka.scguns_oregunized.common.entity.mobs.ai;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs.AbstractOrderEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs.AbstractOregunizedGunnerEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs.AbstractUnionEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.centurion.CenturionEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.tirone.TironeEntity;
import top.ribs.scguns.Config;
import top.ribs.scguns.common.FireMode;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.entity.ai.AIGunEvent;
import top.ribs.scguns.entity.ai.AIType;
import top.ribs.scguns.init.ModEffects;
import top.ribs.scguns.init.ModSounds;
import top.ribs.scguns.item.GunItem;

import java.util.Comparator;
import java.util.List;

import static top.ribs.scguns.event.GunEventBus.ejectCasing;

/**
 * Author: Atoba Azul, Albatroz Feroz
 */
public class NewGunAttackGoal<T extends AbstractOregunizedGunnerEntity> extends Goal  {
    // Using the AbstractOregunizedGunnerEntity instead of PathfinderEntity
    // To access isReloading state

    protected final T shooter;
    protected final double speedModifier;
    protected int seeTime;
    protected int cantSeeTime;
    protected int attackTime;
    protected final float attackRadiusSqr;
    protected double idealRange;
    protected double minRange;

    protected float accuracyModifier = 1.0F;
    protected int difficulty;

    protected int lookingAtTeammateTime = 0;

    protected int strafingTime = -1;
    protected boolean shouldStrafe = false;
    protected float strafeSidewaysAmount = 0.0F;
    protected float strafeBackwardsAmount = 0.0F;
    protected boolean shouldStrafeBackwards = false;

    protected int aimingStabilityTimer = 0;
    protected static int minAimTime = 5;

    protected int burstIntervalTimer = 0;
    protected int remainingBursts = 0;
    protected int burstResetTimer = 0;
    protected int burstCount = 3;

    protected int reloadTick = 0;
    protected boolean isReloading = false;

    protected boolean isPanicked = false;
    protected int panicTimer = 0;
    protected int searchTimer = 0;

    protected AIType aiType;

    //protected Vec3 lastKnownPosition;

    protected int burstTimer = 1;


    protected int engagementDelay;

    protected static final float ROTATION_SPEED = 15.0F;
    private int shot_count = 1;
    private int melee_timer = 0;
    private float burstMultiplier = 1;
    private float burstDelayMultiplier = 1;



    public NewGunAttackGoal(T shooter, ItemStack gunStack, float speedModifier, AIType aiType, int difficulty, float burstMultiplier, float burstDelayMultiplier) {
        this.shooter = shooter;
        this.speedModifier = speedModifier;
        this.attackTime = -1;
        this.aiType = aiType;
        this.difficulty = difficulty;
        this.burstMultiplier = burstMultiplier;
        this.burstDelayMultiplier = burstDelayMultiplier;
        shooter.addTag("AI_" + aiType.name());


        if (gunStack.getItem() instanceof GunItem gunItem) {
            Gun gun = gunItem.getModifiedGun(gunStack);
            this.idealRange = gun.getIdealAttackRange() * 3;
            this.minRange = gun.getMinAttackRange() * 3;
            if (gun.getGeneral().getWeaponType() == Gun.WeaponType.sniper) minRange = 12.0f;
            if (gun.getGeneral().getWeaponType() == Gun.WeaponType.sniper) minAimTime = 15;
        } else {
            this.idealRange = 15.0;
            this.minRange = 8.0;
        }

        this.attackRadiusSqr = (float) (this.idealRange * this.idealRange);

        if (this.shooter.getTarget() != null) {
            this.shooter.setLastTargetKnownPos(this.shooter.position());
        }

        float baseAccuracy = switch(aiType) {
            case TACTICAL -> 2.5F;
            case SMART -> 2.2F;
            case DEFAULT -> 2.0F;
            case RECKLESS, COWARD -> 1.5F;
        };





        float difficultyBonus = 0.75F + ((difficulty - 1) * 0.3F);
        this.accuracyModifier = baseAccuracy * difficultyBonus;

        burstDelayMultiplier *= getBurstDelayMultiplier(shooter.level().getDifficulty());

        if (aiType == AIType.SMART) this.burstDelayMultiplier *= 0.75f; // Shorter but more frequent bursts when Smart
        if (aiType == AIType.SMART) this.burstMultiplier *= 0.75f;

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

    private float getStrafeDistanceMultiplier(AIType aiType) {
        return switch(aiType) {
            case DEFAULT -> 2.0F;
            case TACTICAL, SMART -> 2.5F;
            case RECKLESS -> 1.0F;
            case COWARD -> 3.5f;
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

    private int getEngagementDelay() {
        return switch(aiType) {
            case TACTICAL -> 15;
            case SMART -> 40;
            case DEFAULT -> 20;
            case RECKLESS -> 0;
            case COWARD -> 60;
        };
    }

    @Override
    public boolean canUse() {
        if (shooter.getTarget() != null && shooter.getTarget() instanceof Player player && player.isCreative() && player.isSpectator()) return false;
        return this.shooter.getTarget() != null &&
                this.shooter.getSensing().hasLineOfSight(this.shooter.getTarget()) &&
                this.isHoldingGun();
    }

    @Override
    public boolean canContinueToUse() {
        if (shooter.getTarget() != null && shooter.getTarget() instanceof Player player && player.isCreative() && player.isSpectator()) return false;
        return this.shooter.getTarget() != null &&
                this.isHoldingGun() &&
                !this.shooter.getTarget().isDeadOrDying();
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
        this.cantSeeTime = 0;
        this.attackTime = -1;
        this.shooter.stopUsingItem();
        this.reloadTick = 0;
        this.isReloading = false;
        this.strafingTime = -1;
        this.shouldStrafe = false;
        this.aimingStabilityTimer = 0;
        shooter.setReloading(false);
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

        if (target != null && heldItem.getItem() instanceof GunItem gunItem) {
            Gun gun = gunItem.getModifiedGun(heldItem);

            double distanceToTarget = this.shooter.distanceToSqr(target.getX(), target.getY(), target.getZ());
            boolean canSeeTarget = this.shooter.getSensing().hasLineOfSight(target);
            boolean sawTargetPreviously = this.seeTime > 0;

            Vec3 startVector = shooter.getEyePosition(1.0F);
            Vec3 lookVec = shooter.getLookAngle();
            Vec3 endVector = startVector.add(lookVec.scale(this.idealRange));
            AABB boundingBox = new AABB(startVector, endVector);

            LivingEntity hitResult = shooter.level().getEntitiesOfClass(LivingEntity.class, boundingBox, entity -> entity != shooter && entity.isAlive()).stream().min(Comparator.comparingDouble(shooter::distanceToSqr)).orElse(null);
            if ((shooter instanceof AbstractUnionEntity && hitResult instanceof AbstractUnionEntity) ||
                    (shooter instanceof AbstractOrderEntity && hitResult instanceof AbstractOrderEntity)) {
                lookingAtTeammateTime += 1;
                if (lookingAtTeammateTime > 20) { // Change position after 3s to prevent mobs from idling for too long
                    this.shooter.getMoveControl().strafe(-1.0F, this.shooter.getRandom().nextBoolean() ? 0.75F : -0.75F);
                }
            }
            else {
                lookingAtTeammateTime = 0;
            }


            if (canSeeTarget != sawTargetPreviously) {
                this.seeTime = 0;
            }
            else {
                ++cantSeeTime;
            }

            if (this.isReloading) {
                ++this.seeTime;
            } else if (canSeeTarget) {
                this.shooter.setLastTargetKnownPos(this.shooter.getTarget().position());
                ++this.seeTime;
                cantSeeTime = 0;
            } else {
                if (this.shooter.getLastTargetKnownPos() != null) {
                    Vec3 flankingPosition;
                    do {
                        flankingPosition = findFlankingPosition(this.shooter.getLastTargetKnownPos(), target);
                        if (flankingPosition != null) {
                            this.shooter.getNavigation().moveTo(flankingPosition.x, flankingPosition.y, flankingPosition.z, this.speedModifier);
                        }
                    } while (flankingPosition != null && shooter.distanceToSqr(flankingPosition) < 2);

                }

                --this.seeTime;
            }

            if (this.aiType == AIType.COWARD &&
                    (this.shooter.getHealth() < (this.shooter.getMaxHealth() / 3) || this.shooter.invulnerableTime != 0)) {
                this.isPanicked = true;
                this.panicTimer = 30;
            }

            // PANIC
            if (this.isPanicked) {
                if (this.shooter.tickCount % 10 == 0) {
                    Vec3 vec3 = DefaultRandomPos.getPos(this.shooter, 5, 4);
                    if (vec3 != null) {
                        this.shooter.getNavigation().moveTo(vec3.x, vec3.y, vec3.z, this.speedModifier);
                        this.shooter.setSprinting(true);
                    }
                }
                --this.panicTimer;
                if (this.panicTimer <= 0) {
                    this.isPanicked = false;
                    this.shooter.setSprinting(false);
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
                    shooter.setReloading(true);
                    this.reloadTick = gun.getReloads().getReloadTimer();
                    if (shooter instanceof TironeEntity && hasNearbyCenturions(shooter.level(), shooter.getEyePosition())) this.reloadTick = (int) (gun.getReloads().getReloadTimer() * 0.7f);

                    this.shooter.level().playSound(null, this.shooter.getX(), this.shooter.getY(), this.shooter.getZ(),
                            ModSounds.ITEM_PISTOL_RELOAD.get(), SoundSource.HOSTILE, 1.0F, 1F);
                } else if (this.reloadTick == 0) {
                    heldItem.getTag().putInt("AmmoCount", gun.getReloads().getMaxAmmo());
                    this.shooter.level().playSound(null, this.shooter.getX(), this.shooter.getY(), this.shooter.getZ(),
                            ModSounds.ITEM_PISTOL_COCK.get(), SoundSource.HOSTILE, 1.0F, 1F);
                    this.isReloading = false;
                    shooter.setReloading(false);
                } else {
                    this.shooter.getNavigation().stop();
                    --this.reloadTick;
                }
                return;
            }

            if (this.shooter.level().random.nextFloat() < 0.1 && this.aiType != AIType.RECKLESS) {
                if (this.shooter.getLastTargetKnownPos() != null) {
                    Vec3 flankingPosition = findFlankingPosition(this.shooter.getLastTargetKnownPos(), target);

                    if (flankingPosition != null) {
                        this.shooter.getNavigation().moveTo(flankingPosition.x, flankingPosition.y, flankingPosition.z, this.speedModifier);
                    }
                }
            }

            boolean inRange = distanceToTarget <= this.attackRadiusSqr;
            boolean tooClose = distanceToTarget < (this.minRange * this.minRange);
            boolean isMovingFast = this.shooter.getDeltaMovement().horizontalDistanceSqr() > 0.01;
            boolean isNavigating = !this.shooter.getNavigation().isDone();

            if ((!inRange || !canSeeTarget) && cantSeeTime > getEngagementDelay()) {
                if (this.shooter.tickCount % 20 == 0 || this.shooter.getNavigation().isDone()) {
                    if (this.shooter.getLastTargetKnownPos() != null) {

                        Vec3 flankingPosition = findFlankingPosition(this.shooter.getLastTargetKnownPos(), target);
                        if (flankingPosition != null) {
                            if (this.aiType == AIType.RECKLESS) {
                                this.shooter.getNavigation().moveTo(flankingPosition.x, flankingPosition.y, flankingPosition.z, this.speedModifier * 1.4);
                            } else {
                                this.shooter.getNavigation().moveTo(flankingPosition.x, flankingPosition.y, flankingPosition.z, this.speedModifier * 1.2);
                            }
                        }
                    }
                }
                this.shouldStrafe = false;
                this.strafingTime = -1;
                this.aimingStabilityTimer = 0;

                // RETREAT
            } else if (tooClose && this.aiType != AIType.RECKLESS) {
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

                if (this.aiType != AIType.RECKLESS) {
                    if (this.strafingTime < 0) {
                        if (this.shooter.getRandom().nextFloat() < 0.25F + (0.2 * difficulty)) {
                            this.shouldStrafe = true;
                            this.strafingTime = 60 + this.shooter.getRandom().nextInt(40);
                            this.strafeSidewaysAmount = this.shooter.getRandom().nextBoolean() ? 0.65F : -0.65F;
                        }
                        else {
                            this.shouldStrafe = false;
                            this.strafingTime = 40 + this.shooter.getRandom().nextInt(20);
                        }
                    }

                    this.shouldStrafeBackwards = (distanceToTarget < (minRange * minRange * getStrafeDistanceMultiplier(aiType)));
                    this.shooter.getMoveControl().strafe(this.shouldStrafeBackwards ? -1.0F : 0.0F, 0.0F);

                    if (this.strafingTime > 0 && shouldStrafe && canSeeTarget) {
                        this.shooter.getMoveControl().strafe(0.0F, this.strafeSidewaysAmount);
                    }
                }
            }

            if (canSeeTarget && !isMovingFast) {
                updateSmoothRotation(target);
                if (this.aimingStabilityTimer < minAimTime) {
                    this.aimingStabilityTimer++;
                }
            } else if (canSeeTarget && this.aiType == AIType.SMART && isNavigating) {
                this.aimingStabilityTimer = 0;
            } else {
                this.aimingStabilityTimer = 0;
            }

            boolean isStableAndAimed = this.aimingStabilityTimer >= minAimTime;

            if (this.aiType == AIType.RECKLESS && !tooClose && !isNavigating) {
                this.shooter.getNavigation().moveTo(target, this.speedModifier);
            }
            --this.attackTime;


            // MELEE
            if (target.distanceToSqr(this.shooter) < 3.0 * 3.0 && this.melee_timer <= 0 && canSeeTarget) {
                this.shooter.getLookControl().setLookAt(target);
                target.hurt(this.shooter.damageSources().mobAttack(this.shooter), (float) this.shooter.getAttributeBaseValue(Attributes.ATTACK_DAMAGE));

                double pX = shooter.getX() - target.getX();
                double pZ = shooter.getZ() - target.getZ();
                target.knockback(this.shooter.getAttributeBaseValue(Attributes.ATTACK_KNOCKBACK) * 0.5f, pX, pZ);
                this.melee_timer = 20;
                this.attackTime = this.attackTime + 15;
            }



            else if (lookingAtTeammateTime <= 0 && this.seeTime >= 10 ) {
                if (this.shooter.getMainHandItem().getTag().getInt("AmmoCount") > 0) {
                    if (this.attackTime <= 0) {
                        shoot(target, gun);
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
        if (this.shooter.hasEffect(ModEffects.BLINDED.get())) return;
        if (this.shooter instanceof CenturionEntity centurion && centurion.preparingClub) return;

        float accuracy = this.accuracyModifier;
        if (shooter.hasEffect(MobEffects.CONFUSION)) accuracy /= 3;
        if (gun.getGeneral().getWeaponType() == Gun.WeaponType.sniper) accuracy *= 2;
        accuracy -= countNearbyGunners(shooter.level(), shooter.getEyePosition()) / 4f; // -0.25 accuracy per nearby gunner

        ItemStack heldItem = this.shooter.getMainHandItem();
        AIGunEvent.performGunAttack(this.shooter, target, heldItem, gun, accuracy);

        int baseRate = gun.getGeneral().getRate() + 1;
        int ammoCount = gun.getReloads().getMaxAmmo();
        float configMultiplier = Config.COMMON.gameplay.mobFireRateMultiplier.get().floatValue();

        this.attackTime = (int)(baseRate * configMultiplier);
        int additionalBurstDelayMutliplier = (countNearbyGunners(this.shooter.level(), shooter.getEyePosition()) * 6) - 6;

        if (gun.getGeneral().getFireMode() == FireMode.AUTOMATIC) {
            if (this.shot_count >= Math.max(1, burstCount)) {
                this.burstCount = (int) Math.floor((double) ammoCount / 5 * burstMultiplier + Math.random() * 5 - 2);
                this.attackTime = (int) ((this.attackTime + Math.random() * 20 + 10 + additionalBurstDelayMutliplier) * burstDelayMultiplier);
                if (shooter instanceof TironeEntity && hasNearbyCenturions(shooter.level(), shooter.getEyePosition())) this.attackTime *= 0.5f;
                this.shot_count = 0;
            }
        }
        else if (gun.getGeneral().getFireMode() == FireMode.BURST) {
            if (this.shot_count >= (double) gun.getGeneral().getBurstAmount()) {
                this.attackTime = (int) (this.attackTime + gun.getGeneral().getBurstCooldown() + 5 + additionalBurstDelayMutliplier * burstDelayMultiplier);
                if (shooter instanceof TironeEntity && hasNearbyCenturions(shooter.level(), shooter.getEyePosition())) this.attackTime *= 0.5f;
                this.shot_count = 0;
            }
        }
        else {
            attackTime = (int) ((this.attackTime + Math.random() * 8 + 4 + additionalAttackTime(target.level().getDifficulty()) + additionalBurstDelayMutliplier) * burstDelayMultiplier);
            if (shooter instanceof TironeEntity && hasNearbyCenturions(shooter.level(), shooter.getEyePosition())) this.attackTime *= 0.5f;
            if (gun.getGeneral().getWeaponType() == Gun.WeaponType.sniper) attackTime *= 2;
            this.shot_count = 0;
        }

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


    // Flanking
    private Vec3 findFlankingPosition(Vec3 lastKnownPosition, LivingEntity target) {
        Vec3 randomOffset = new Vec3(
                target.getRandom().nextFloat() - 0.5,
                0,
                target.getRandom().nextFloat() - 0.5
        ).scale(10);

        Vec3 vec3 = lastKnownPosition.add(randomOffset);
        if (target.level().getBlockState(BlockPos.containing(vec3)).isAir()) {
            return vec3;
        }
        return null;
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
