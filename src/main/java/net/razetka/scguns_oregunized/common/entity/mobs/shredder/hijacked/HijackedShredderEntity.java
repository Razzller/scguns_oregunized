package net.razetka.scguns_oregunized.common.entity.mobs.shredder.hijacked;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;

import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.init.ModSounds;

import javax.annotation.Nullable;
import java.util.EnumSet;

public class HijackedShredderEntity extends TamableAnimal {
    static boolean isCharging = false;
    static boolean isFollowing = false;
    private int limitedLifeTime = 0;

    public HijackedShredderEntity(EntityType<? extends HijackedShredderEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.moveControl = new ShredderMoveControl(this);
    }



    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new ShredderChargeAttackGoal(this));
        this.goalSelector.addGoal(3, new ShredderFollowOwnerGoal(this, 1.0f, 10f, 2f, true));
        this.goalSelector.addGoal(8, new RandomMoveGoal(this));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 20.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.FLYING_SPEED, 1.5D)
                .add(Attributes.ARMOR, 0F)
                .add(Attributes.ARMOR_TOUGHNESS, 0f)
                .add(Attributes.ATTACK_DAMAGE, 6F)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0F)
                .add(Attributes.FOLLOW_RANGE, 24D);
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

    @Override
    public boolean causeFallDamage(float pFallDistance, float pMultiplier, DamageSource pSource) {
        return false;
    }

    public void setLimitedLifeTime(int duration) {
        limitedLifeTime = duration;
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


    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel pLevel, AgeableMob pOtherParent) {
        return null;
    }


    public static class RandomMoveGoal extends Goal {
        private final HijackedShredderEntity shredder;
        protected final RandomSource random = RandomSource.create();

        public RandomMoveGoal(HijackedShredderEntity pShredder) {
            this.shredder = pShredder;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        public boolean canUse() {
            return   !shredder.getMoveControl().hasWanted() &&
                     random.nextInt(10) == 0;
        }

        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void tick() {
            BlockPos currentPos = shredder.blockPosition();
            for(int i = 0; i < 3; ++i) {
                BlockPos blockpos = currentPos.offset(random.nextInt(15) - 7, random.nextInt(11) - 5, random.nextInt(15) - 7);
                double wantedX = blockpos.getX() + 0.5D;
                double wantedY = blockpos.getY() + 0.5D;
                double wantedZ = blockpos.getZ() + 0.5D;

                if (shredder.getDistanceToGround() > 5 && wantedY > 0) {
                    double relativeWantedY = wantedY - currentPos.getY();
                    wantedY = currentPos.getY() - Mth.abs((float) relativeWantedY);
                }
                if (shredder.level().isEmptyBlock(blockpos)) {
                    shredder.getMoveControl().setWantedPosition(wantedX, wantedY, wantedZ, 0.25D);
                    if (shredder.getTarget() == null) {
                        shredder.getLookControl().setLookAt(wantedX, wantedY, wantedZ, 180.0F, 20.0F);
                    }
                    break;
                }
            }
        }
    }



    public static class ShredderChargeAttackGoal extends Goal {
        private final HijackedShredderEntity shredder;
        private int cooldown;

        public ShredderChargeAttackGoal(HijackedShredderEntity pShredder) {
            this.setFlags(EnumSet.of(Flag.MOVE));
            this.shredder = pShredder;
            cooldown = 0;
        }


        public boolean canUse() {
            LivingEntity target;
            --cooldown;
            if (shredder.getTarget() != null) {
                target = shredder.getTarget();
                if (target.isAlive() &&
                        shredder.random.nextInt(reducedTickDelay(7)) == 0  &&
                        wantsToAttack(target, shredder)) {
                    return cooldown <= 0;
                }
            }
            return false;
        }


        public boolean canContinueToUse() {
            return isCharging && shredder.getTarget() != null && shredder.getTarget().isAlive();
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

        public boolean wantsToAttack(LivingEntity pTarget, LivingEntity pOwner) {
            if (!(pTarget instanceof Creeper) && !(pTarget instanceof Ghast)) {
                if (pTarget instanceof TamableAnimal tamableAnimal) {
                    return !tamableAnimal.isTame() || tamableAnimal.getOwner() != pOwner;
                } else if (pTarget instanceof Player && pOwner instanceof Player && !((Player)pOwner).canHarmPlayer((Player)pTarget)) {
                    return false;
                } else if (pTarget instanceof AbstractHorse && ((AbstractHorse)pTarget).isTamed()) {
                    return false;
                } else {
                    if (pTarget instanceof TamableAnimal) {
                        ((TamableAnimal) pTarget).isTame();
                    }
                    return true;
                }
            } else {
                return false;
            }
        }
    }


    public static class ShredderMoveControl extends MoveControl {
        HijackedShredderEntity shredder;
        public ShredderMoveControl(HijackedShredderEntity shredder) {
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
}
