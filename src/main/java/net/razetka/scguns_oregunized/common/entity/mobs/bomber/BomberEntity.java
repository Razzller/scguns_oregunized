package net.razetka.scguns_oregunized.common.entity.mobs.bomber;

import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import top.ribs.scguns.entity.projectile.MicroJetEntity;
import top.ribs.scguns.init.ModEntities;
import top.ribs.scguns.init.ModItems;
import top.ribs.scguns.init.ModSounds;

import java.util.EnumSet;

public class BomberEntity extends Monster {
    public BomberEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.moveControl = new BomberMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 20.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.1D)
                .add(Attributes.ARMOR, 6F)
                .add(Attributes.ARMOR_TOUGHNESS, 0f)
                .add(Attributes.ATTACK_DAMAGE, 6F)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0F)
                .add(Attributes.FOLLOW_RANGE, 72D);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(5, new RandomFloatAroundGoal(this));
        this.goalSelector.addGoal(7, new BomberLookGoal(this));
        this.goalSelector.addGoal(7, new BomberAttackGoal(this));this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true,
                player -> !((Player) player).isCreative() && !player.isSpectator()));
    }

    @Override
    public void tick() {
        this.setNoGravity(true);
        super.tick();
    }

    @Override
    public boolean isInvulnerableTo(DamageSource pSource) {
        if (pSource.is(DamageTypes.FALL)) return true;
        return super.isInvulnerableTo(pSource);
    }

    public HitResult getDistanceToGround() {
        Vec3 startVec = this.getEyePosition();
        Vec3 endVec = new Vec3(startVec.x, startVec.y - 20, startVec.z);
        HitResult hitResult = this.level().clip(new ClipContext(
                startVec, endVec,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY,
                this
        ));
        return hitResult;
    }

    static class BomberLookGoal extends Goal {
        private final BomberEntity bomber;

        public BomberLookGoal(BomberEntity bomber) {
            this.bomber = bomber;
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        /**
         * Returns whether execution should begin. You can also read and cache any state necessary for execution in this
         * method as well.
         */
        public boolean canUse() {
            return true;
        }

        public boolean requiresUpdateEveryTick() {
            return true;
        }

        /**
         * Keep ticking a continuous task that has already been started
         */
        public void tick() {
            if (this.bomber.getTarget() == null) {
                Vec3 vec3 = this.bomber.getDeltaMovement();
                this.bomber.setYRot(-((float)Mth.atan2(vec3.x, vec3.z)) * (180F / (float)Math.PI));
                this.bomber.yBodyRot = this.bomber.getYRot();
            } else {
                LivingEntity livingentity = this.bomber.getTarget();
                double d0 = 64.0D;
                if (livingentity.distanceToSqr(this.bomber) < 4096.0D) {
                    double d1 = livingentity.getX() - this.bomber.getX();
                    double d2 = livingentity.getZ() - this.bomber.getZ();
                    this.bomber.setYRot(-((float)Mth.atan2(d1, d2)) * (180F / (float)Math.PI));
                    this.bomber.yBodyRot = this.bomber.getYRot();
                }
            }

        }
    }

    static class BomberMoveControl extends MoveControl {
        private final BomberEntity bomber;
        private int floatDuration;

        public BomberMoveControl(BomberEntity bomber) {
            super(bomber);
            this.bomber = bomber;
        }

        public void tick() {
            if (this.operation == MoveControl.Operation.MOVE_TO) {
                if (this.floatDuration-- <= 0) {
                    this.floatDuration += this.bomber.getRandom().nextInt(5) + 2;
                    Vec3 vec3 = new Vec3(this.wantedX - this.bomber.getX(), this.wantedY - this.bomber.getY(), this.wantedZ - this.bomber.getZ());
                    double d0 = vec3.length();
                    vec3 = vec3.normalize();
                    if (this.canReach(vec3, Mth.ceil(d0))) {
                        this.bomber.setDeltaMovement(this.bomber.getDeltaMovement().add(vec3.scale(0.05D)));
                    } else {
                        this.operation = MoveControl.Operation.WAIT;
                    }
                }

            }
        }

        private boolean canReach(Vec3 pPos, int pLength) {
            AABB aabb = this.bomber.getBoundingBox();

            for(int i = 1; i < pLength; ++i) {
                aabb = aabb.move(pPos);
                if (!this.bomber.level().noCollision(this.bomber, aabb)) {
                    return false;
                }
            }

            return true;
        }
    }

    static class RandomFloatAroundGoal extends Goal {
        private final BomberEntity bomber;

        public RandomFloatAroundGoal(BomberEntity bomber) {
            this.bomber = bomber;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        public boolean canUse() {
            MoveControl movecontrol = this.bomber.getMoveControl();
            if (!movecontrol.hasWanted()) {
                return true;
            } else {
                double d0 = movecontrol.getWantedX() - this.bomber.getX();
                double d1 = movecontrol.getWantedY() - this.bomber.getY();
                double d2 = movecontrol.getWantedZ() - this.bomber.getZ();
                double d3 = d0 * d0 + d1 * d1 + d2 * d2;
                return d3 < 1.0D || d3 > 3600.0D;
            }
        }

        public boolean canContinueToUse() {
            return false;
        }

        public void start() {
            RandomSource randomsource = this.bomber.getRandom();
            double wantedX = this.bomber.getX() + (double)((randomsource.nextFloat() * 2.0F - 1.0F) * 12.0F);
            double wantedY = this.bomber.getY() + (double)((randomsource.nextFloat() * 2.0F - 1.0F) * 4.0F);
            double wantedZ = this.bomber.getZ() + (double)((randomsource.nextFloat() * 2.0F - 1.0F) * 12.0F);

            if (bomber.getDistanceToGround().distanceTo(bomber) > 10) {
                wantedY = -(Math.abs(wantedY));
            } else if (bomber.getDistanceToGround().distanceTo(bomber) < 4) {
                wantedY = (Math.abs(wantedY)) * 1.5f;
            }
            this.bomber.getMoveControl().setWantedPosition(wantedX, wantedY, wantedZ, 1.0D);
        }
    }

    static class BomberAttackGoal extends Goal {
        private final BomberEntity bomber;
        private LivingEntity target;
        private Level level;
        private int cooldown;
        private int maxDistance;

        public BomberAttackGoal(BomberEntity incinerator) {
            this.bomber = incinerator;
            this.level = incinerator.level();
            this.maxDistance = 24;
            this.cooldown = 10;
        }

        @Override
        public boolean canUse() {
            this.target = bomber.getTarget();
            if (this.cooldown > 0) cooldown--;
            return  target != null &&
                    cooldown == 0;
        }



        @Override
        public void tick() {
            if (!level.isClientSide()) {
                double distance = bomber.distanceToSqr(target);
                boolean lineOfSight = bomber.hasLineOfSight(target);
                bomber.getLookControl().setLookAt(this.target);
                if (distance > maxDistance * maxDistance || !lineOfSight) {
                    bomber.getNavigation().moveTo(target, 1.2);
                }
                else {
                    bomber.getNavigation().moveTo(target, 0.5);
                    fireProjectile();
                    cooldown = 50;
                }
            }
        }

        private void fireProjectile() {
            MicroJetEntity microjet = new MicroJetEntity(
                    ModEntities.PROJECTILE.get(),
                    level,
                    bomber,
                    new ItemStack(ModItems.CYCLONE.get()),
                    ModItems.CYCLONE.get(),
                    ModItems.CYCLONE.get().getGun());


            Vec3 vec3 = this.bomber.getViewVector(1.0F);
            microjet.setPos(this.bomber.getX() + vec3.x * 4.0D, this.bomber.getY(0.5D) + 0.5D, microjet.getZ() + vec3.z * 4.0D);
            double dx = target.getX() - bomber.getX();
            double dy = target.getY() - bomber.getY();
            double dz = target.getZ() - bomber.getZ();

            Vec3 vec31 = this.bomber.getViewVector(1.0F);
            double d2 = target.getX() - (this.bomber.getX() + vec3.x * 4.0D);
            double d3 = target.getY(0.5D) - (0.5D + this.bomber.getY(0.5D));
            double d4 = target.getZ() - (this.bomber.getZ() + vec3.z * 4.0D);

            microjet.setDeltaMovement(
                    dx * 0.5,
                    dy * 0.5,
                    dz * 0.5
            );
            level.addFreshEntity(microjet);
            level.playSound(null, bomber.getX(), bomber.getY(), bomber.getZ(), ModSounds.GYROJET_FIRE.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
        }
    }
}
