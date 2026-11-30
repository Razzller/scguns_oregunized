package net.razetka.scguns_oregunized.common.entity.mobs.bomber;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.init.ModTags;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.ribs.scguns.entity.projectile.MicroJetEntity;
import top.ribs.scguns.init.ModEntities;
import top.ribs.scguns.init.ModItems;
import top.ribs.scguns.init.ModSounds;
import top.ribs.scguns.item.GunItem;

import java.util.EnumSet;
import java.util.List;

import static net.razetka.scguns_oregunized.init.ModTags.Entities.STELLAR_ORDER_HOSTILE_TO;

public class BomberEntity extends FlyingMob implements Enemy {
    private static final EntityDataAccessor<Boolean> DATA_IS_PHASING = SynchedEntityData.defineId(BomberEntity.class, EntityDataSerializers.BOOLEAN);

    private static final UniformInt ALERT_INTERVAL = TimeUtil.rangeOfSeconds(4, 6);
    private int ticksUntilNextAlert;

    private Vec3 initialTargetPosition = null;
    private int phasingTimer = 0;

    public BomberEntity(EntityType<? extends FlyingMob> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.moveControl = new FlyingMoveControl(this, 20, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 20.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.1D)
                .add(Attributes.FLYING_SPEED, 0.7D)
                .add(Attributes.ARMOR, 6F)
                .add(Attributes.ARMOR_TOUGHNESS, 0f)
                .add(Attributes.ATTACK_DAMAGE, 6F)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0F)
                .add(Attributes.FOLLOW_RANGE, 72D);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(5, new RandomFloatAroundGoal(this));
        this.goalSelector.addGoal(7, new BomberLookGoal(this));
        this.goalSelector.addGoal(7, new BomberAttackGoal(this));
        this.goalSelector.addGoal(8, new BomberFaceAndBackAwayFromTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false,
                player -> !((Player) player).isCreative() && !player.isSpectator()));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class , false, (entity) -> entity.getType().is(STELLAR_ORDER_HOSTILE_TO)));
    }

    public boolean isPhasing() {
        return this.entityData.get(DATA_IS_PHASING);
    }

    public void setPhasing(boolean phasing) {
        this.entityData.set(DATA_IS_PHASING, phasing);
        this.noPhysics = phasing;
    }


    protected PathNavigation createNavigation(Level pLevel) {
        FlyingPathNavigation flyingpathnavigation = new FlyingPathNavigation(this, pLevel);
        flyingpathnavigation.setCanOpenDoors(false);
        flyingpathnavigation.setCanFloat(true);
        flyingpathnavigation.setCanPassDoors(true);
        return flyingpathnavigation;
    }

    @Override
    public boolean shouldDespawnInPeaceful() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        if (pSource.getEntity() != null && pSource.getEntity() == this) pAmount *= 0.25f; // Decrease self damage by 75%

        return super.hurt(pSource, pAmount);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.getTarget() != null) {
            this.maybeAlertOthers();
        }

        if (!this.level().isClientSide()) {
            if (this.isPhasing()) {
                if (this.getTarget() != null) {
                    this.setPhasing(false);
                    this.initialTargetPosition = null;
                } else {
                    handlePhasing();
                }
            }
        }
    }

    private void maybeAlertOthers() {
        if (this.ticksUntilNextAlert > 0) {
            --this.ticksUntilNextAlert;
        } else {
            if (this.getSensing().hasLineOfSight(this.getTarget())) {
                this.alertOthers();
            }

            this.ticksUntilNextAlert = ALERT_INTERVAL.sample(this.random);
        }
    }

    private void alertOthers() {
        double d0 = this.getAttributeValue(Attributes.FOLLOW_RANGE);
        AABB alertArea = AABB.unitCubeFromLowerCorner(this.position()).inflate(d0, 10.0D, d0);
        this.level().getEntitiesOfClass(Mob.class, alertArea, EntitySelector.NO_SPECTATORS)
                .stream()
                .filter(entity -> entity.getType().is(ModTags.Entities.STELLAR_ORDER_MOBS))
                .filter(entity -> entity.getTarget() == null)
                .filter(entity -> !entity.isAlliedTo(this.getTarget()))
                .forEach(entity -> entity.setTarget(this.getTarget()));
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && target.getType().is(ModTags.Entities.STELLAR_ORDER_MOBS)) {
            return;
        }

        if (this.getTarget() == null && target != null) {
            this.ticksUntilNextAlert = this.random.nextInt(20);
        }
        super.setTarget(target);
    }



    @Override
    public boolean canAttack(LivingEntity pTarget) {
        if (pTarget.getType().is(ModTags.Entities.STELLAR_ORDER_MOBS)) {
            return false;
        }
        return super.canAttack(pTarget);
    }

    private void handlePhasing() {
        if (this.initialTargetPosition == null) {
            this.setPhasing(false);
            return;
        }
        double distanceToTarget = this.position().distanceTo(this.initialTargetPosition);
        this.phasingTimer--;

        if (distanceToTarget < 3.0 || this.phasingTimer <= 0) {
            this.setPhasing(false);
            this.initialTargetPosition = null;
        } else {
            Vec3 direction = this.initialTargetPosition.subtract(this.position()).normalize();
            this.setDeltaMovement(direction.scale(0.3));

            float targetYaw = (float) (Math.atan2(direction.z, direction.x) * (180.0 / Math.PI) - 90.0);
            this.setYRot(targetYaw);
            this.yBodyRot = targetYaw;
            this.yHeadRot = targetYaw;
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource pSource) {
        if (pSource.is(DamageTypes.FALL)) return true;
        return super.isInvulnerableTo(pSource);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_IS_PHASING, false);
    }

    static class BomberLookGoal extends Goal {
        private final BomberEntity bomber;

        public BomberLookGoal(BomberEntity bomber) {
            this.bomber = bomber;
            this.setFlags(EnumSet.of(Flag.LOOK));
        }

        public boolean canUse() {
            return true;
        }

        public boolean requiresUpdateEveryTick() {
            return true;
        }

        public void tick() {
            if (this.bomber.getTarget() == null) {
                Vec3 vec3 = this.bomber.getDeltaMovement();
                this.bomber.setYRot(-((float) Mth.atan2(vec3.x, vec3.z)) * (180F / (float) Math.PI));
                this.bomber.yBodyRot = this.bomber.getYRot();
            } else {
                LivingEntity livingentity = this.bomber.getTarget();
                double d0 = 64.0D;
                if (livingentity.distanceToSqr(this.bomber) < 4096.0D) {
                    double d1 = livingentity.getX() - this.bomber.getX();
                    double d2 = livingentity.getZ() - this.bomber.getZ();
                    this.bomber.setYRot(-((float) Mth.atan2(d1, d2)) * (180F / (float) Math.PI));
                    this.bomber.yBodyRot = this.bomber.getYRot();
                }
            }

        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return net.razetka.scguns_oregunized.init.ModSounds.BOMBER_IDLE.get();
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return net.razetka.scguns_oregunized.init.ModSounds.BOMBER_DEATH.get();
    }

    static class BomberMoveControl extends MoveControl {
        private final BomberEntity bomber;
        private final double minDistance;
        private final double maxDistance;
        private final double bufferZone;
        private final double maxSpeed;
        private final double backingSpeed;

        private Vec3 currentVelocity = Vec3.ZERO;
        private float currentYaw = 0;
        private float targetYaw = 0;

        public BomberMoveControl(BomberEntity bomber, double minDistance, double maxDistance, double bufferZone, double maxSpeed, double backingSpeed) {
            super(bomber);
            this.bomber = bomber;
            this.minDistance = minDistance;
            this.maxDistance = maxDistance;
            this.bufferZone = bufferZone;
            this.maxSpeed = maxSpeed;
            this.backingSpeed = backingSpeed;
            this.currentYaw = bomber.getYRot();
        }

        @Override
        public void tick() {
            if (this.bomber.isPhasing()) {
                return;
            }

            LivingEntity target = this.bomber.getTarget();
            Vec3 desiredVelocity = Vec3.ZERO;

            AABB repulsionBox = this.bomber.getBoundingBox().inflate(2.0);
            List<BomberEntity> nearbyCarriers = this.bomber.level().getEntitiesOfClass(BomberEntity.class, repulsionBox, e -> e != this.bomber);
            Vec3 repulsionVector = Vec3.ZERO;
            for (BomberEntity other : nearbyCarriers) {
                Vec3 toOther = this.bomber.position().subtract(other.position());
                double distance = toOther.length();
                if (distance < 2.0 && distance > 0) {
                    repulsionVector = repulsionVector.add(toOther.normalize().scale(0.5 / distance));
                }
            }

            if (target != null) {
                Vec3 targetPos = target.position();
                Vec3 ourPos = this.bomber.position();
                Vec3 directionToTarget = targetPos.subtract(ourPos);
                double distance = directionToTarget.length();

                if (distance < minDistance) {
                    desiredVelocity = directionToTarget.normalize().reverse().scale(backingSpeed);

                } else if (distance > maxDistance + bufferZone) {
                    desiredVelocity = directionToTarget.normalize().scale(maxSpeed);
                } else if (distance < minDistance - bufferZone) {
                    desiredVelocity = directionToTarget.normalize().reverse().scale(backingSpeed);
                }

                desiredVelocity = desiredVelocity.add(repulsionVector.scale(0.3));
            } else {
                handleIdleMovement();
                return;
            }

            double acceleration = 0.15;
            double deceleration = 0.88;

            currentVelocity = currentVelocity.scale(deceleration);
            Vec3 accelerationVec = desiredVelocity.subtract(currentVelocity).scale(acceleration);
            currentVelocity = currentVelocity.add(accelerationVec);

            double currentSpeed = currentVelocity.length();
            if (currentSpeed > maxSpeed) {
                currentVelocity = currentVelocity.normalize().scale(maxSpeed);
            }

            this.bomber.setDeltaMovement(currentVelocity);

            double dx = target.getX() - this.bomber.getX();
            double dz = target.getZ() - this.bomber.getZ();
            targetYaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI) - 90.0);

            float yawDifference = Mth.wrapDegrees(targetYaw - currentYaw);
            float maxTurnSpeed = 9.0f;
            float turnAmount = Mth.clamp(yawDifference, -maxTurnSpeed, maxTurnSpeed);

            currentYaw = Mth.wrapDegrees(currentYaw + turnAmount);

            this.bomber.setYRot(currentYaw);
            this.bomber.yBodyRot = currentYaw;
            this.bomber.yHeadRot = currentYaw;
        }


        private void handleIdleMovement() {
            if (this.operation == Operation.MOVE_TO) {
                Vec3 direction = new Vec3(this.wantedX - this.bomber.getX(), this.wantedY - this.bomber.getY(), this.wantedZ - this.bomber.getZ());
                double distance = direction.length();
                if (distance < 1.0) {
                    this.operation = Operation.WAIT;
                    currentVelocity = currentVelocity.scale(0.85);
                    this.bomber.setDeltaMovement(currentVelocity);
                } else {
                    Vec3 desiredVelocity = direction.normalize().scale(Math.min(maxSpeed * 0.7, distance * 0.2));

                    currentVelocity = currentVelocity.scale(0.88).add(desiredVelocity.subtract(currentVelocity).scale(0.15));
                    this.bomber.setDeltaMovement(currentVelocity);

                    if (currentVelocity.lengthSqr() > 0.001) {
                        targetYaw = (float) (Math.atan2(currentVelocity.z, currentVelocity.x) * (180.0 / Math.PI) - 90.0);
                        float yawDifference = Mth.wrapDegrees(targetYaw - currentYaw);
                        currentYaw = Mth.wrapDegrees(currentYaw + Mth.clamp(yawDifference, -9.0f, 9.0f));

                        this.bomber.setYRot(currentYaw);
                        this.bomber.yBodyRot = currentYaw;
                        this.bomber.yHeadRot = currentYaw;
                    }
                }
            }
        }
    }

    static class RandomFloatAroundGoal extends Goal {
        private final BomberEntity bomber;

        public RandomFloatAroundGoal(BomberEntity bomber) {
            this.bomber = bomber;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }


        public boolean canUse() {
            MoveControl movecontrol = this.bomber.getMoveControl();
            if (movecontrol.hasWanted()) return false;

            double d0 = movecontrol.getWantedX() - this.bomber.getX();
            double d1 = movecontrol.getWantedY() - this.bomber.getY();
            double d2 = movecontrol.getWantedZ() - this.bomber.getZ();
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            return d3 < 1.0D || d3 > 3600.0D;
        }


        public boolean canContinueToUse() {
            return false;
        }


        public void start() {
            RandomSource randomsource = this.bomber.getRandom();
            double x = this.bomber.getX() + (double)((randomsource.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double y = this.bomber.getY() + (double)((randomsource.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double z = this.bomber.getZ() + (double)((randomsource.nextFloat() * 2.0F - 1.0F) * 16.0F);

            double relativeWantedY = bomber.getY() - y;

            if (getDistanceToGround(x, y, z) > 8) {
                y = bomber.getY() - (getDistanceToGround(x, y, z) - 8.0D);
           }
           //else if (getDistanceToGround(x, y, z) < 2) {
//                relativeWantedY = Math.abs(relativeWantedY);
//                y = bomber.getY() + relativeWantedY;
//            }

            //this.bomber.getMoveControl().setWantedPosition(x, y, z, 2.0D);
            this.bomber.getNavigation().moveTo(x, y, z, 2.0D);
        }

        public double getDistanceToGround(double x, double y, double z) {
            Vec3 startVec = new Vec3(x, y, z);
            Vec3 endVec = new Vec3(startVec.x, startVec.y - 50, startVec.z);
            BlockHitResult hitResult = bomber.level().clip(new ClipContext(
                    startVec, endVec,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.ANY,
                    bomber
            ));

            return y - hitResult.getBlockPos().getY();
        }
    }

    static class RandombFloatAroundGoal extends Goal {
        private final BomberEntity bomber;

        public RandombFloatAroundGoal(BomberEntity bomber) {
            this.bomber = bomber;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return !this.bomber.isPhasing();
        }

        @Override
        public void start() {
            this.setNewWanderTarget();
        }

        private void setNewWanderTarget() {
            double x = this.bomber.getX() + (this.bomber.getRandom().nextDouble() * 12 - 6);
            double y = this.bomber.getY() + (this.bomber.getRandom().nextDouble() * 12 - 6);
            double z = this.bomber.getZ() + (this.bomber.getRandom().nextDouble() * 12 - 6);
            if (getDistanceToGround(x, y, z) > 8) {
                double relativeWantedY = bomber.getY() - y;
                y = y - (Math.abs(relativeWantedY) / 2);
            } else if (getDistanceToGround(x, y, z) < 2) {
                y = Math.abs(y);
            }
            this.bomber.getMoveControl().setWantedPosition(x, y, z, 1.0);
        }

        public double getDistanceToGround(double x, double y, double z) {
            Vec3 startVec = new Vec3(x, y, z);
            Vec3 endVec = new Vec3(startVec.x, startVec.y - 20, startVec.z);
            BlockHitResult hitResult = bomber.level().clip(new ClipContext(
                    startVec, endVec,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.ANY,
                    bomber
            ));

            return bomber.getBlockY() - hitResult.getBlockPos().getY();
        }
    }




    private static class BomberFaceAndBackAwayFromTargetGoal extends Goal {
        private final BomberEntity bomber;
        private float currentYaw;

        public BomberFaceAndBackAwayFromTargetGoal(BomberEntity bomber) {
            this.bomber = bomber;
            this.currentYaw = bomber.getYRot();
            this.setFlags(EnumSet.of(Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return !this.bomber.isPhasing() && this.bomber.getTarget() != null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = this.bomber.getTarget();
            if (target != null) {
                Vec3 targetPos = new Vec3(target.getX(), target.getY(), target.getZ());
                Vec3 ourPos = new Vec3(this.bomber.getX(), this.bomber.getY(), this.bomber.getZ());
                Vec3 vectorToTarget = targetPos.subtract(ourPos).normalize();
                float targetYaw = -((float) Math.atan2(vectorToTarget.x, vectorToTarget.z)) * (180F / (float) Math.PI);
                targetYaw = Mth.wrapDegrees(targetYaw);

                float yawDiff = Mth.wrapDegrees(targetYaw - currentYaw);
                float turnSpeed = 4.0f;
                currentYaw = Mth.wrapDegrees(currentYaw + Mth.clamp(yawDiff, -turnSpeed, turnSpeed));

                this.bomber.yHeadRot = currentYaw;
            }
        }
    }

    private static class BomberAttackGoal extends Goal {
        private final static float MAX_RANGE = 24f;
        private final BomberEntity bomber;
        private int cooldown = 20;
        private LivingEntity target;

        public BomberAttackGoal(BomberEntity bomber) {
            this.bomber = bomber;
        }

        @Override
        public boolean canUse() {
            if (bomber.getTarget() == null) return false;
            else target = bomber.getTarget();
            if (!target.isAlive()) return false;
            if (target instanceof Player player && (player.isCreative() || player.isSpectator())) return false;

            return bomber.hasLineOfSight(target);
        }

        @Override
        public boolean canContinueToUse() {
            if (bomber.getTarget() == null) return false;
            else target = bomber.getTarget();
            if (!target.isAlive()) return false;
            if (target instanceof Player player && (player.isCreative() || player.isSpectator())) return false;

            return true;
        }

        @Override
        public void start() {
            fireProjectile();

        }

        @Override
        public void tick() {
            boolean canSee = bomber.hasLineOfSight(target);
            boolean isInRange = bomber.distanceTo(target) < MAX_RANGE;
            --cooldown;

            if (canSee && isInRange) {
                bomber.lookAt(target, 30, 30);
                if (cooldown <= 0) {
                    fireProjectile();
                    cooldown = (int) (Math.random() * 30 + 20);
                }
            }
            else {
                bomber.getMoveControl().setWantedPosition(target.getX(), target.getEyeY(), target.getZ(), 2.0f);
            }
        }

        private void fireProjectile() {
            double turretOffsetBack = -0.4;
            double spawnHeight = bomber.getY() + bomber.getBbHeight();
            double spawnX = bomber.getX() - Math.sin(Math.toRadians(bomber.getYRot())) * turretOffsetBack;
            double spawnZ = bomber.getZ() + Math.cos(Math.toRadians(bomber.getYRot())) * turretOffsetBack;
            GunItem gun = ModItems.MK43_RIFLE.get();
            MicroJetEntity microjet = new MicroJetEntity(ModEntities.MICROJET.get(), bomber.level(), bomber, gun.getDefaultInstance(), gun, gun.getGun());
            microjet.setPos(spawnX, spawnHeight, spawnZ);
            double dx = target.getX() - spawnX;
            double dy = target.getEyeY() - spawnHeight + 0.1;
            double dz = target.getZ() - spawnZ;
            double speed = 2;

            Vec3 vec3 = (new Vec3(dx, dy, dz)).normalize().scale(speed);
            microjet.setDeltaMovement(vec3);
            double d0 = vec3.horizontalDistance();
            microjet.setYRot((float)(Mth.atan2(vec3.x, vec3.z) * (double)(180F / (float)Math.PI)));
            microjet.setXRot((float)(Mth.atan2(vec3.y, d0) * (double)(180F / (float)Math.PI)));
            microjet.yRotO = microjet.getYRot();
            microjet.xRotO = microjet.getXRot();

            bomber.level().addFreshEntity(microjet);
            bomber.level().playSound(null, bomber.getX(), bomber.getY(), bomber.getZ(), ModSounds.GYROJET_FIRE.get(), SoundSource.HOSTILE, 2.0F, 1.0F);
        }
    }
}