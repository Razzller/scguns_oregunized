package net.razetka.scguns_oregunized.common.entity.mobs.brazen_bull;


import net.minecraft.commands.arguments.EntityAnchorArgument;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.init.ModItems;
import net.razetka.scguns_oregunized.init.ModTags;
import top.ribs.scguns.Config;
import top.ribs.scguns.common.FireMode;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.entity.ai.AIGunEvent;
import top.ribs.scguns.entity.ai.AIType;
import top.ribs.scguns.init.ModEffects;
import top.ribs.scguns.init.ModSounds;


import static top.ribs.scguns.event.GunEventBus.ejectCasing;

// Heavily modified version of the NewGunAttackGoal
public class BrazenBullCannonAttackGoal<T extends BrazenBullEntity> extends Goal {

    protected final T shooter;
    protected final double speedModifier;
    protected int seeTime;
    protected int attackTime;
    protected final float attackRadiusSqr;
    protected double idealRange;
    protected double minRange;

    protected float accuracyModifier = 1.5F;


    protected int aimingStabilityTimer = 0;
    protected static final int MIN_AIM_TIME = 10;

    protected int reloadTick = 0;
    protected boolean isReloading = false;

    protected boolean isPanicked = false;
    protected int panicTimer = 0;

    protected AIType aiType;

    protected Vec3 lastKnownPosition;

    protected int burstAmount;
    protected int burstTimer = 1;

    protected int overshootTicks = 0;

    protected static final float ROTATION_SPEED = 15.0F;
    private int shot_count = 1;
    private boolean canMelee = false;
    private int melee_timer = 0;

    private float burstMultiplier = 1;
    private float burstDelayMultiplier = 1;

    private static final double TURN_SPEED = 0.15;

    private final int MAGAZINE_SIZE;

    private int currentAmmoClip;



    public BrazenBullCannonAttackGoal(T shooter, ItemStack gunStack, float speedModifier) {
        this.shooter = shooter;
        this.speedModifier = speedModifier;
        this.attackTime = -1;
        this.aiType = AIType.RECKLESS;
        shooter.addTag("AI_" + aiType.name());

        MAGAZINE_SIZE = ModItems.BRAZEN_BULL_CANNON.get().getGun().getReloads().getMaxAmmo();
        currentAmmoClip = MAGAZINE_SIZE;


        Gun gun = ModItems.BRAZEN_BULL_CANNON.get().getModifiedGun(gunStack);
        this.idealRange = gun.getIdealAttackRange() * 4;
        this.minRange = gun.getMinAttackRange() * 3;
        if (gun.getGeneral().getWeaponType() == Gun.WeaponType.sniper) minRange = 16.0f;

        this.attackRadiusSqr = (float) (this.idealRange * this.idealRange);

        if (this.shooter.getTarget() != null) {
            this.lastKnownPosition = this.shooter.getTarget().position();
        }





        this.accuracyModifier = 1.0f;
        if (shooter.hasEffect(MobEffects.CONFUSION)) accuracyModifier /= 2;

        this.burstAmount = 10;

        burstDelayMultiplier *= getBurstDelayMultiplier(shooter.level().getDifficulty());
        float configBurstMultiplier = Config.COMMON.gameplay.mobBurstDelayMultiplier.get().floatValue();
        this.burstTimer = (int) Math.max(1, (10 * burstDelayMultiplier * configBurstMultiplier));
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


    @Override
    public boolean canUse() {
        return this.shooter.getTarget() != null &&
                !shooter.isCharging() &&
                !this.shooter.getTarget().isDeadOrDying();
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
        if (this.shooter.hasEffect(ModEffects.BLINDED.get()) || this.shooter.hasEffect(ModEffects.DEAFENED.get()))
            this.isPanicked = true;

        Gun gun = ModItems.BRAZEN_BULL_CANNON.get().getModifiedGun(heldItem);

        double distanceToTarget = this.shooter.distanceToSqr(target.getX(), target.getY(), target.getZ());
        boolean canSeeTarget = this.shooter.getSensing().hasLineOfSight(target);
        boolean sawTargetPreviously = this.seeTime > 0;

        HitResult raycast = this.shooter.pick(this.idealRange, 0.0F, false);
        if (raycast.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHit = (EntityHitResult) raycast;
            if (entityHit.getEntity().getType().is(ModTags.Entities.WHITE_WOLF_MOBS)) {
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
            overshootTicks = 60;
            ++this.seeTime;
        } else {
            --this.seeTime;
            --overshootTicks;
        }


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

        if (currentAmmoClip <= 0) {
            if (!this.isReloading) {
                Vec3 coverLocation = findCoverLocation();
                this.shooter.getNavigation().moveTo(coverLocation.x, coverLocation.y, coverLocation.z, this.speedModifier);

                this.isReloading = true;
                this.reloadTick = gun.getReloads().getReloadTimer();
                this.shooter.level().playSound(null, this.shooter.getX(), this.shooter.getY(), this.shooter.getZ(),
                        ModSounds.HISS.get(), SoundSource.HOSTILE, 2.0F, 1F);
            } else if (this.reloadTick == 0) {
                currentAmmoClip = MAGAZINE_SIZE;
                this.shooter.level().playSound(null, this.shooter.getX(), this.shooter.getY(), this.shooter.getZ(),
                        ModSounds.RACK.get(), SoundSource.HOSTILE, 2.0F, 1F);
                this.isReloading = false;
            } else {
                this.shooter.getNavigation().stop();
                --this.reloadTick;
            }
            return;
        }

        boolean inRange = distanceToTarget <= this.attackRadiusSqr;
        boolean tooClose = distanceToTarget < (this.minRange * this.minRange) * 2;
        boolean isMovingFast = this.shooter.getDeltaMovement().horizontalDistanceSqr() > 0.01;
        boolean isNavigating = !this.shooter.getNavigation().isDone();

        if (inRange && canSeeTarget) {
            Vec3 toTarget = target.getEyePosition().subtract(shooter.position()).normalize();
            shooter.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
            //shooter.lookAt(EntityAnchorArgument.Anchor.EYES, shooter.getLookAngle().lerp(toTarget, TURN_SPEED).normalize());
            //shooter.getLookControl().setLookAt(shooter, 3f, 3f);
        }

        if (!inRange || !canSeeTarget && overshootTicks <= 0) {
            if (this.shooter.tickCount % 20 == 0 || this.shooter.getNavigation().isDone()) {
                this.shooter.getNavigation().moveTo(target, this.speedModifier * 1.2);
            }

            this.aimingStabilityTimer = 0;
        } else if (tooClose) {
            if (this.melee_timer > 0) {
                this.shooter.getLookControl().setLookAt(target);
                this.shooter.getNavigation().stop();
            }

            this.aimingStabilityTimer = 0;
        } else {
            this.shooter.getNavigation().stop();
        }

        if (canSeeTarget && !isMovingFast) {
            //updateSmoothRotation(target);
            if (this.aimingStabilityTimer < MIN_AIM_TIME) {
                this.aimingStabilityTimer++;
            }
        } else if (canSeeTarget && this.aiType == AIType.SMART && isNavigating) {
            this.aimingStabilityTimer = 0;
        } else {
            this.aimingStabilityTimer = 0;
        }

        boolean isStableAndAimed = this.aimingStabilityTimer >= MIN_AIM_TIME;

        if (!tooClose) {
            this.shooter.getNavigation().moveTo(target, this.speedModifier * 0.5);
        }

        if (target.distanceToSqr(this.shooter) < 3.0*3.0 && this.melee_timer <= 0 ) {
            this.shooter.getLookControl().setLookAt(target);
//            if (this.shooter instanceof AbstractGravekeeperGunnerEntity animatable) {
//                animatable.triggerAnim("Gun Melee", "gun_melee");
//            }
            target.hurt(this.shooter.damageSources().mobAttack(this.shooter), (float) this.shooter.getAttributeBaseValue(Attributes.ATTACK_DAMAGE));
            this.melee_timer = 20;
            this.attackTime = this.attackTime + 15;
        } else if ((canSeeTarget && this.seeTime >= 5 && isStableAndAimed) || overshootTicks > 0) {

            if (currentAmmoClip > 0) {
                if (--this.attackTime <= 0) {
                    if (!this.shooter.hasEffect(ModEffects.BLINDED.get())) {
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
        ItemStack heldItem = ModItems.BRAZEN_BULL_CANNON.get().getDefaultInstance();
        AIGunEvent.performGunAttack(this.shooter, target, heldItem, gun, this.accuracyModifier);

        int baseRate = gun.getGeneral().getRate() + 1;
        int ammoCount = gun.getReloads().getMaxAmmo();
        float configMultiplier = Config.COMMON.gameplay.mobFireRateMultiplier.get().floatValue();

        this.attackTime = (int)(baseRate * configMultiplier);

        if (this.shot_count >= Math.floor((double) ammoCount / 5 * burstMultiplier + Math.random() * 2 - 1)) {
            this.attackTime = (int) (this.attackTime + Math.random() * 10 + 15);
            this.shot_count = 0;
        }

//        if (this.shooter instanceof AbstractGravekeeperGunnerEntity animatable) {
//            animatable.triggerAnim("Shoot", "shoot");
//        }

        this.shot_count++;


        consumeAmmo(heldItem);
        ejectCasing(this.shooter.level(), this.shooter, false);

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
        --currentAmmoClip;
    }

    private Vec3 findCoverLocation() {
        Vec3 targetPos = new Vec3(this.shooter.getTarget().getX(), this.shooter.getTarget().getY(), this.shooter.getTarget().getZ());
        Vec3 mobPos = this.shooter.position();
        return mobPos.add(mobPos.subtract(targetPos).normalize().scale(3));
    }
}
