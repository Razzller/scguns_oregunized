package net.razetka.scguns_oregunized.common.entity.mobs.brazen_bull;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs.AbstractUnionEntity;
import net.razetka.scguns_oregunized.init.ModItems;
import net.razetka.scguns_oregunized.init.ModSounds;
import net.razetka.scguns_oregunized.init.ModTags;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

import static net.razetka.scguns_oregunized.init.ModTags.Entities.STELLAR_ORDER_HOSTILE_TO;
import static net.razetka.scguns_oregunized.init.ModTags.Entities.WHITE_WOLF_HOSTILE_TO;


public class BrazenBullEntity extends AbstractUnionEntity {
    private static final EntityDataAccessor<Boolean> IS_ENRAGED =
            SynchedEntityData.defineId(BrazenBullEntity.class, EntityDataSerializers.BOOLEAN);
    private static final UUID SPEED_MODIFIER_UUID = UUID.fromString("62fe84f9-9779-41e2-951e-35bf9689bbf2");
    private static final EntityDataAccessor<Boolean> CHARGING =
            SynchedEntityData.defineId(BrazenBullEntity.class, EntityDataSerializers.BOOLEAN);


    public BrazenBullEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(1, new BrazenBullCannonAttackGoal<>(this, ModItems.BRAZEN_BULL_CANNON.get().getDefaultInstance(), 1.0f));
        this.goalSelector.addGoal(1, new BrazenBullChargeAttackGoal(this, 2.0f, 12f, 400));
        this.goalSelector.addGoal(2, new BrazenBullGrenadeAttackGoal(this));
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                if (this.mob.getLastHurtByMob() != null &&
                        this.mob.getLastHurtByMob().getType().is(ModTags.Entities.WHITE_WOLF_MOBS)) {
                    return false;
                }
                return super.canUse();
            }
        });
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false,
                player -> !((Player) player).isCreative() && !player.isSpectator()));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class , true, (entity) -> entity.getType().is(WHITE_WOLF_HOSTILE_TO)));

    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 150.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ARMOR, 20F)
                .add(Attributes.ARMOR_TOUGHNESS, 8f)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0F)
                .add(Attributes.ATTACK_DAMAGE, 6F)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5F)
                .add(Attributes.FOLLOW_RANGE, 48D);
    }

    @Override
    public void tick() {
        super.tick();
        if (isEnraged()) {
            spawnSmokeParticles(this);
        }
    }


    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        if (pSource.is(DamageTypeTags.IS_FIRE)) return false;
        if (pSource.is(DamageTypeTags.IS_EXPLOSION) && pSource.getEntity() != null && pSource.getEntity() != this) pAmount *= 2;
        if (pSource.getDirectEntity() != null && pSource.getDirectEntity().getType().is(ModTags.Entities.GATEKEEPER_VULNERABLE_TO)) pAmount *= 2;


        if (this.getHealth() <= this.getMaxHealth() / 2 && !isEnraged()) {
            setEnraged(true);

            this.playSound(ModSounds.BRAZEN_BULL_ENRAGED.get());

            if (Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED)).getModifier(SPEED_MODIFIER_UUID) == null) {
                Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED)).addPermanentModifier(
                        new AttributeModifier(SPEED_MODIFIER_UUID, "Second phase speed boost", 0.1, AttributeModifier.Operation.ADDITION)
                );
            }
        }

        return super.hurt(pSource, pAmount);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CHARGING, false);
        this.entityData.define(IS_ENRAGED, false);
    }

    public boolean isEnraged() {
        return this.entityData.get(IS_ENRAGED);
    }

    public void setEnraged(boolean bool) {
        this.entityData.set(IS_ENRAGED, bool);
    }


    public void setCharging(boolean charging) {
        this.entityData.set(CHARGING, charging);
    }

    public boolean isCharging() {
        return this.entityData.get(CHARGING);
    }



    @Override
    public boolean fireImmune() {
        return true;
    }

    protected float getStandingEyeHeight(Pose pPose, EntityDimensions pSize) {
        return 2.0F;
    }

    public void spawnSmokeParticles(BrazenBullEntity brazenBull) {
        if (this.level().isClientSide && brazenBull.tickCount % 5 == 0) {
            for (int i = 0; i < 4; i++) {
                this.level().addParticle(
                        ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        this.getX() + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                        this.getY() + this.random.nextDouble() * 0.5,
                        this.getZ() + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                        (this.random.nextDouble() - 0.5) * 0.1,
                        0.08,
                        (this.random.nextDouble() - 0.5) * 0.1
                );
            }
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return ModSounds.BRAZEN_BULL_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource pSource) {
        return ModSounds.GATEKEEPER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BRAZEN_BULL_ENRAGED.get();
    }
}
