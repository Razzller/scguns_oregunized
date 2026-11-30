package net.razetka.scguns_oregunized.common.entity.mobs.shredder;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs.AbstractOrderEntity;
import net.razetka.scguns_oregunized.init.ModSounds;
import net.razetka.scguns_oregunized.init.ModTags;

import javax.annotation.Nullable;
import java.util.EnumSet;

import static net.razetka.scguns_oregunized.init.ModTags.Entities.STELLAR_ORDER_HOSTILE_TO;

public class ShredderEntity extends AbstractOrderEntity {
    static boolean isCharging = false;
    @Nullable Mob owner;
    int limitedLifeTime = 0;


    public ShredderEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.moveControl = new ShredderMoveControl(this);
    }

    public void move(MoverType pType, Vec3 pPos) {
        super.move(pType, pPos);
        this.checkInsideBlocks();
    }

    public void tick() {
        this.setNoGravity(true);
        if (!level().isClientSide() && this.tickCount % 60 == 0) {
            playSound(ModSounds.SHREDDER_LOOP.get(), 1.0f, 1.0f);

            if (limitedLifeTime != 0 && this.tickCount > limitedLifeTime) {
                this.kill();
            }
        }

        super.tick();
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(4, new ShredderChargeAttackGoal(this));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, owner, 8f, 2f));
        this.goalSelector.addGoal(8, new RandomMoveGoal(this));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
        this.targetSelector.addGoal(1, new CopyOwnerTargetGoal(this));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class , true, (entity) -> entity.getType().is(STELLAR_ORDER_HOSTILE_TO)));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 10.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ARMOR, 0F)
                .add(Attributes.ARMOR_TOUGHNESS, 0f)
                .add(Attributes.ATTACK_DAMAGE, 6F)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0F)
                .add(Attributes.FOLLOW_RANGE, 48F);
    }

    public static class ShredderChargeAttackGoal extends Goal {
        private final ShredderEntity shredder;
        private int cooldown;

        public ShredderChargeAttackGoal(ShredderEntity pShredder) {
            this.setFlags(EnumSet.of(Flag.MOVE));
            this.shredder = pShredder;
            cooldown = 0;
        }


        public boolean canUse() {
            LivingEntity target;
            --cooldown;
            if (shredder.getTarget() != null) {
                target = shredder.getTarget();
                if (target.isAlive() && shredder.random.nextInt(reducedTickDelay(7)) == 0) {
                    return cooldown <= 0;
                }
            }
            return false;
        }


        public boolean canContinueToUse() {
            return shredder.getMoveControl().hasWanted() && isCharging && shredder.getTarget() != null && shredder.getTarget().isAlive();
        }


        public void start() {
            LivingEntity livingentity = shredder.getTarget();
            if (livingentity != null) {
                Vec3 vec3 = livingentity.getEyePosition();
                shredder.moveControl.setWantedPosition(vec3.x, vec3.y, vec3.z, 1.0D);
            }

            isCharging = true;
        }


        public void stop() {
            isCharging = false;
            cooldown = 10;
        }

        public boolean requiresUpdateEveryTick() {
            return true;
        }


        public void tick() {
            LivingEntity livingentity = shredder.getTarget();
            if (livingentity != null) {
                if (shredder.getBoundingBox().intersects(livingentity.getBoundingBox())) {
                    shredder.doHurtTarget(livingentity);
                    isCharging = false;
                } else {
                    double d0 = shredder.distanceToSqr(livingentity);
                    Vec3 vec3 = livingentity.getEyePosition();
                    if (d0 < 9.0D) {
                        shredder.moveControl.setWantedPosition(vec3.x, vec3.y, vec3.z, 1.0D);
                    }
                    else {
                        shredder.moveControl.setWantedPosition(vec3.x, vec3.y, vec3.z, 0.5D);
                    }
                }
            }
        }
    }

    @Override
    public float getVoicePitch() {
        return 1.0f;
    }

    @Override
    public boolean canCollideWith(Entity pEntity) {
        return false;
    }

    public void setLimitedLifeTime(int duration) {
        limitedLifeTime = duration;
    }


    @Override
    public boolean isInvulnerableTo(DamageSource pSource) {
        if (pSource.is(DamageTypes.FALL)) return true;
        return super.isInvulnerableTo(pSource);
    }

    public double getDistanceToGround() {
        Vec3 startVec = this.getEyePosition();
        Vec3 endVec = new Vec3(startVec.x, startVec.y - 20, startVec.z);
        HitResult hitResult = this.level().clip(new ClipContext(
                startVec, endVec,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY,
                this
        ));
        return hitResult.distanceTo(this);
    }

    public static class ShredderMoveControl extends MoveControl {
        ShredderEntity shredder;
        public ShredderMoveControl(ShredderEntity shredder) {
            super(shredder);
            this.shredder = shredder;
        }

        public void tick() {
            if (this.operation == Operation.MOVE_TO) {
                Vec3 vec3 = new Vec3(this.wantedX - shredder.getX(), this.wantedY - shredder.getY(), this.wantedZ - shredder.getZ());
                double d0 = vec3.length();
                if (d0 < shredder.getBoundingBox().getSize()) {
                    this.operation = Operation.WAIT;
                    shredder.setDeltaMovement(shredder.getDeltaMovement().scale(0.5D));
                } else {
                    shredder.setDeltaMovement(shredder.getDeltaMovement().add(vec3.scale(1.35f * 0.05D / d0)));
                    if (shredder.getTarget() == null) {
                        Vec3 deltaMov = shredder.getDeltaMovement();
                        shredder.setYRot(-((float) Mth.atan2(deltaMov.x, deltaMov.z)) * (180F / (float) Math.PI));
                        shredder.yBodyRot = shredder.getYRot();
                    } else {
                        double d2 = shredder.getTarget().getX() - shredder.getX();
                        double d1 = shredder.getTarget().getZ() - shredder.getZ();
                        shredder.setYRot(-((float) Mth.atan2(d2, d1)) * (180F / (float) Math.PI));
                        shredder.yBodyRot = shredder.getYRot();
                    }
                }
            }
        }
    }

    static class FollowOwnerGoal extends Goal {
        private final ShredderEntity shredder;
        private final LivingEntity owner;
        private final float startDistance;
        private final float stopDistance;
        private int timeToRecalcPath;

        public FollowOwnerGoal(ShredderEntity shredder, LivingEntity owner, float pStartDistance, float pStopDistance) {
            this.shredder = shredder;
            this.owner = owner;
            this.startDistance = pStartDistance;
            this.stopDistance = pStopDistance;
        }


        @Override
        public boolean canUse() {
            if (owner == null || !owner.isAlive()) return false;

            return shredder.distanceTo(owner) > startDistance &&
                    !unableToMove();
        }

        @Override
        public boolean canContinueToUse() {
            if (shredder.navigation.isDone()) {
                return false;
            } else if (this.unableToMove()) {
                return false;
            } else {
                return !(shredder.distanceToSqr(this.owner) <= (double)(this.stopDistance * this.stopDistance));
            }
        }

        private boolean unableToMove() {
            return this.shredder.isPassenger() || this.shredder.isLeashed();
        }

        @Override
        public void start() {
            super.start();
            this.timeToRecalcPath = 0;
        }

        @Override
        public void tick() {
            if (--this.timeToRecalcPath <= 0) {
                this.timeToRecalcPath = this.adjustedTickDelay(10);
                Vec3 vec3 = owner.getEyePosition();
                shredder.moveControl.setWantedPosition(vec3.x, vec3.y, vec3.z, 1.0D);
            }
        }
    }

    private class CopyOwnerTargetGoal extends TargetGoal {
        private final TargetingConditions copyOwnerTargeting = TargetingConditions.forNonCombat().ignoreLineOfSight().ignoreInvisibilityTesting();

        public CopyOwnerTargetGoal(PathfinderMob pMob) {
            super(pMob, false);
        }


        public boolean canUse() {
            return owner != null && owner.getTarget() != null && this.canAttack(owner.getTarget(), this.copyOwnerTargeting);
        }


        public void start() {
            ShredderEntity.this.setTarget(ShredderEntity.this.owner.getTarget());
            super.start();
        }
    }

    public static class RandomMoveGoal extends Goal {
        private final ShredderEntity shredder;
        public RandomMoveGoal(ShredderEntity pShredder) {
            this.shredder = pShredder;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        public boolean canUse() {
            return !shredder.getMoveControl().hasWanted() && shredder.random.nextInt(10) == 0;
        }

        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void tick() {
            BlockPos currentPos = shredder.blockPosition();
            for(int i = 0; i < 3; ++i) {
                BlockPos blockpos = currentPos.offset(shredder.random.nextInt(15) - 7, shredder.random.nextInt(11) - 5, shredder.random.nextInt(15) - 7);
                double wantedX = blockpos.getX() + 0.5D;
                double wantedY = blockpos.getY() + 0.5D;
                double wantedZ = blockpos.getZ() + 0.5D;

                if (shredder.getDistanceToGround() > 5 && wantedY > 0) {
                    double relativeWantedY = wantedY - currentPos.getY();
                    wantedY = currentPos.getY() - Mth.abs((float) relativeWantedY);
                }
                if (shredder.level().isEmptyBlock(blockpos)) {
                    shredder.moveControl.setWantedPosition(wantedX, wantedY, wantedZ, 0.25D);
                    if (shredder.getTarget() == null) {
                        shredder.getLookControl().setLookAt(wantedX, wantedY, wantedZ, 180.0F, 20.0F);
                    }
                    break;
                }
            }
        }
    }
}
