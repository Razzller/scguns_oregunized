package net.razetka.scguns_oregunized.common.entity.mobs.manadel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.common.entity.mobs.zGoals.NewGunAttackGoal;
import net.razetka.scguns_oregunized.init.ModSounds;
import net.razetka.scguns_oregunized.init.ModTags;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.ribs.scguns.config.EntityEquipmentConfig;
import top.ribs.scguns.entity.ai.AIType;
import top.ribs.scguns.entity.monster.AdjudicatorEntity;
import top.ribs.scguns.entity.monster.SubjugatorEntity;
import top.ribs.scguns.item.GunItem;

public class ManadelEntity extends Monster {
    private static final EntityDataAccessor<Boolean> ATTACKING =
            SynchedEntityData.defineId(ManadelEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ATTACK_TIMEOUT =
            SynchedEntityData.defineId(ManadelEntity.class, EntityDataSerializers.INT);
    private static int teleportCooldown = 0;
    private static int teleportStunTime = 0;
    private int randomTpCooldown = 100;

    public ManadelEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    private boolean reassesedGoals = false;



    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 25.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.4D)
                .add(Attributes.ARMOR, 8F)
                .add(Attributes.ARMOR_TOUGHNESS, 4f)
                .add(Attributes.ATTACK_DAMAGE, 4F)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0F)
                .add(Attributes.FOLLOW_RANGE, 24D);
    }



    @Override
    public void handleEntityEvent(byte pId) {
        super.handleEntityEvent(pId);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        EntityEquipmentConfig.equipEntity(this, "scguns_oregunized:manadel");
        return super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ATTACKING, false);
        this.entityData.define(ATTACK_TIMEOUT, 0);
    }
    // Vanilla registerGoals is called before equipment is assigned
    public void registerCustomGoals() {
        reassesedGoals = true;
        this.goalSelector.removeAllGoals(goal -> true);

        ItemStack mainHandItem = this.getMainHandItem();
        if (mainHandItem.getItem() instanceof GunItem) {
            this.goalSelector.addGoal(2, new NewGunAttackGoal<>(this, this.getMainHandItem(), 1.0F, AIType.SMART, 4, 1.0f, 1.0f));
        }
        else {
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false) {
            });
        }
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true,
                player -> !((Player) player).isCreative() && !player.isSpectator()));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, SubjugatorEntity.class , true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AdjudicatorEntity.class, true));
    }

    @Override
    public void tick() {
        teleportCooldown = Math.max(0, teleportCooldown - 1);
        handleRandomTeleport();
        super.tick();
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        if (!level().isClientSide() && teleportCooldown <= 0 && teleportStunTime <= 0) {
            performTeleport();
        }
        if (pSource.getEntity() != null && pSource.getEntity().getType().is(ModTags.Entities.STELLAR_ORDER_MOBS)) { //Whacky solution to prevent mobs from damaging each other with Shock guns
            return false;
        }
        return super.hurt(pSource, pAmount);
    }


    public void handleRandomTeleport() {
        --randomTpCooldown;
        if (getTarget() != null) {
            double distanceToSquared = this.distanceToSqr(getTarget().getX(), getTarget().getY(), getTarget().getZ());

            if (distanceToSquared < 16 * 16 && randomTpCooldown <= 0) {
                performTeleport();
                randomTpCooldown = (int) (Math.random() * 100 + 80);
            }
        }
    }


    private void performTeleport() {
        if (isDeadOrDying()) return;
        teleportCooldown = 100;
        if (!this.level().isClientSide && this.isAlive()) {
            // Calculate warp destination
            Vec3 warpPos = null;
            LivingEntity target = this.getTarget();

            for (int i = 0; i < 16; i++) {
                double randomX = this.getX() + (this.random.nextDouble() - 0.5) * 32.0;
                double randomY = this.getY() + (this.random.nextInt(16) - 8);
                double randomZ = this.getZ() + (this.random.nextDouble() - 0.5) * 32.0;

                if (target != null) {
                    // Warp to medium range from target
                    double currentDist = this.distanceTo(target);
                    if (currentDist < 10.0) {
                        Vec3 awayVector = this.position().subtract(target.position()).normalize();
                        randomX = this.getX() + awayVector.x * 32.0;
                        randomZ = this.getZ() + awayVector.z * 32.0;
                    }
                }

                if (this.randomTeleport(randomX, randomY, randomZ, true)) {
                    warpPos = new Vec3(randomX, randomY, randomZ);
                    break;
                }
            }

            if (warpPos != null) {
                // Spawn particles at old position
                this.level().broadcastEntityEvent(this, (byte) 46);

                this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
            }
        }
    }

    public void stunTeleport(int duration) {
        if (duration > 0 && !(teleportStunTime > 0)) {
            teleportStunTime = duration;
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration,  1));
            this.level().addParticle(ParticleTypes.FLASH, this.getX(), this.getEyeY(), this.getZ(), 0, 0, 0);
        }
    }


    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("TeleportStunTime", teleportStunTime);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        teleportStunTime = tag.getInt("TeleportStunTime");
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return ModSounds.ARPHILEM_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return ModSounds.ARPHILEM_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ARPHILEM_DEATH.get();
    }
}
