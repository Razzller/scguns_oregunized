package net.razetka.scguns_oregunized.common.entity.mobs.archon;

import galena.oreganized.index.OItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs.AbstractOrderEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.shredder.ShredderEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.ai.NewGunAttackGoal;
import net.razetka.scguns_oregunized.init.ModEntities;
import net.razetka.scguns_oregunized.init.ModSounds;
import net.razetka.scguns_oregunized.init.ModTags;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.ribs.scguns.config.EntityEquipmentConfig;
import top.ribs.scguns.entity.ai.AIType;
import top.ribs.scguns.init.ModEffects;
import top.ribs.scguns.item.AmmoItem;
import top.ribs.scguns.item.GunItem;

import java.util.List;
import java.util.UUID;

import static net.razetka.scguns_oregunized.init.ModTags.Entities.STELLAR_ORDER_HOSTILE_TO;

public class ArchonEntity extends AbstractOrderEntity {
    private static final EntityDataAccessor<Boolean> SECOND_PHASE_DATA =
            SynchedEntityData.defineId(ArchonEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ATTACKING =
            SynchedEntityData.defineId(ArchonEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ATTACK_TIMEOUT =
            SynchedEntityData.defineId(ArchonEntity.class, EntityDataSerializers.INT);
    private static final UUID SPEED_MODIFIER_UUID = UUID.fromString("78fb08b8-e0dd-4cd4-ba18-d4aa96f22370");

    private static final int MAX_SHREDDERS_NEARBY = 6;
    private static final float SHREDDER_SEARCH_RADIUS = 32f;

    public boolean isPreparingGrenade = false;

    public ArchonEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    private Vec3 teleportFrenzyOrigin;
    private boolean teleportFrenzyActive = false;
    private int teleportFrenzyCooldown = 0;
    private int teleportFrenzyCount = 7;

    private int randomTpCooldown = 100;





    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 80.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ARMOR, 20F)
                .add(Attributes.ARMOR_TOUGHNESS, 6f)
                .add(Attributes.ATTACK_DAMAGE, 4F)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0F)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4f)
                .add(Attributes.FOLLOW_RANGE, 32D);
    }

    // Vanilla registerGoals is called before equipment is assigned
    public void customRegisterGoals() {
        reassesedGoals = true;
        this.goalSelector.removeAllGoals(goal -> true);

        this.goalSelector.addGoal(2, new NewGunAttackGoal<>(this, this.getMainHandItem(), 1.0F, AIType.TACTICAL, 4, 1.0f, 1.0f));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false) {
            @Override
            public boolean canUse() {
                return super.canUse() &&
                        !isPreparingGrenade &&
                        !(useItem.getItem() instanceof GunItem) &&
                        !(useItem.getItem() instanceof AmmoItem);
            }
        });
        this.goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(1, new RetreatGoal(this));
        this.goalSelector.addGoal(1, new TpIfCantReachGoal(this));
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ArchonGrenadeAttackGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0f));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false,
                player -> !((Player) player).isCreative() && !player.isSpectator()));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class , true, (entity) -> entity.getType().is(STELLAR_ORDER_HOSTILE_TO)));
    }



    @Override
    public void handleEntityEvent(byte pId) {
        super.handleEntityEvent(pId);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        EntityEquipmentConfig.equipEntity(this, "scguns_oregunized:archon");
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
        this.entityData.define(SECOND_PHASE_DATA, false);
    }

    public boolean isSecondPhaseActive() {
        return this.entityData.get(SECOND_PHASE_DATA);
    }

    public void setSecondPhase(boolean bool) {
        this.entityData.set(SECOND_PHASE_DATA, bool);
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        if (!isSecondPhaseActive()){
            teleportFrenzyOrigin = this.getEyePosition();
            handleSecondPhase();
        }
        if (pSource.getEntity() != null &&
                pSource.getEntity().is(this)) pAmount *= 0.5f; // Decrease self damage from grenades
        return super.hurt(pSource, pAmount);
    }

    @Override
    public void tick() {
        super.tick();

        --randomTpCooldown;
        if (this.getTarget() != null) {
            handleRandomTeleports();
        }
        if (!level().isClientSide()) {
            if (this.hasEffect(ModEffects.BLINDED.get()) || this.hasEffect(ModEffects.DEAFENED.get())) {
                this.removeEffect(ModEffects.BLINDED.get());
                this.removeEffect(ModEffects.DEAFENED.get());
                this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, false, false));
                teleportFrenzyOrigin = this.getEyePosition();
                teleportFrenzyActive = true;
            }

            if (teleportFrenzyActive) {
                handleTeleportFrenzy();
                this.getNavigation().stop();
            }
        }

        if (!isSprinting()) {
            setSprinting((this.getDeltaMovement().x > 0 || this.getDeltaMovement().z > 0));
        }
    }

    public void handleSecondPhase() {
        if (!isSecondPhaseActive() && this.getHealth() < this.getMaxHealth() / 2) {
            setSecondPhase(true);
            teleportFrenzyActive = true;
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 4, false, false));
            this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 5, false, false));
            this.setItemInHand(InteractionHand.MAIN_HAND, OItems.ELECTRUM_AXE.get().getDefaultInstance());
        }
    }

    public void handleTeleportFrenzy() {
        teleportFrenzyCooldown = Math.max(0, --teleportFrenzyCooldown);
        if (teleportFrenzyCooldown <= 0) {
            teleportFrenzyCooldown = 8; // Wait 8 ticks before teleporting again
            --teleportFrenzyCount;
            performTeleport(0, teleportFrenzyOrigin);
            if (teleportFrenzyCount <= 0) {
                teleportFrenzyActive = false;
            }
        }
    }

    public void handleRandomTeleports() {
        double distanceToSquared = this.distanceToSqr(getTarget().getX(), getTarget().getY(), getTarget().getZ());
        if (isSecondPhaseActive()) {
//            if (distanceToSquared < 8 * 8 && randomTpCooldown <= 0) {
//                performTeleport(true, this.getEyePosition());
//                randomTpCooldown = (int) (Math.random() * 100 + 120);
//            }
        }
        else {
            if (distanceToSquared < 12 * 12 && randomTpCooldown <= 0) {
                performTeleport(0, this.getEyePosition());
                randomTpCooldown = (int) (Math.random() * 160 + 200);
            }
        }
    }


    public void performTeleport(int shredderCount, Vec3 center) {
        if (!this.level().isClientSide && this.isAlive()) {
            // Calculate warp destination
            Vec3 warpPos = null;
            Vec3 oldPos = this.getPosition(0);
            LivingEntity target = this.getTarget();

            for (int i = 0; i < 16; i++) {
                double randomX = center.x + (this.random.nextDouble() - 0.5) * 16.0;
                double randomY = center.y + (this.random.nextInt(16) - 8);
                double randomZ = center.z + (this.random.nextDouble() - 0.5) * 16.0;

                if (target != null) {
                    // Warp to medium range from target
                    float f = (float)(this.getX() - randomX);
                    float f1 = (float)(this.getY() - randomY);
                    float f2 = (float)(this.getZ() - randomZ);
                    double warpDistance = Mth.sqrt(f * f + f1 * f1 + f2 * f2);

                    if (warpDistance < 8.0) {
                        Vec3 awayVector = this.position().subtract(target.position()).normalize();
                        randomX = this.getX() + awayVector.x * 6.0;
                        randomZ = this.getZ() + awayVector.z * 6.0;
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

                float pitch = (float) (Math.random() * 0.3f + 0.85f);
                this.level().playSound(null, this.getX(), this.getEyeY(), this.getZ(),
                        ModSounds.ARCHON_TELEPORT.get(), SoundSource.HOSTILE, 1.5f, pitch);

            }

            if (shredderCount > 0) {
                spawnShredders(oldPos, shredderCount);
            }
        }
    }

    public void spawnShredders(Vec3 oldPos, int count) {
        if (countNearbyShredders() > MAX_SHREDDERS_NEARBY) {return;}

        for (int i = 0; i < count; ++i) {
            ShredderEntity shredder = new ShredderEntity(ModEntities.SHREDDER.get(), level());
            shredder.setPos(oldPos);
            shredder.setLimitedLifeTime(600);
            level().addFreshEntity(shredder);
        }
    }

    private int countNearbyShredders() {
        if (this.level().isClientSide) return 0;

        AABB searchArea = new AABB(
                this.getX() - SHREDDER_SEARCH_RADIUS, this.getY() - 20, this.getZ() - SHREDDER_SEARCH_RADIUS,
                this.getX() + SHREDDER_SEARCH_RADIUS, this.getY() + 40, this.getZ() + SHREDDER_SEARCH_RADIUS
        );

        List<ShredderEntity> shredders = this.level().getEntitiesOfClass(ShredderEntity.class, searchArea);
        return shredders.size();
    }
    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return ModSounds.ARCHON_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return ModSounds.ARCHON_HURT.get();
    }

    public void setRandomTpCooldown(int value) {
        this.randomTpCooldown = value;
    }



    static class RetreatGoal extends Goal {
        private final ArchonEntity archon;
        private int cooldown;
        private int retreatTicks;

        private RetreatGoal(ArchonEntity pArchon) {
            this.archon = pArchon;
            cooldown = 100;
        }

        @Override
        public boolean canUse() {
            --cooldown;

            return (archon.isSecondPhaseActive() &&
                    cooldown <= 0 &&
                    archon.getTarget() != null &&
                    !archon.isPreparingGrenade &&
                    archon.distanceTo(archon.getTarget()) < 6);
        }

        @Override
        public boolean canContinueToUse() {
            --retreatTicks;
            return (retreatTicks > 0);
        }

        @Override
        public void start() {
            retreatTicks = 30;
            archon.getNavigation().stop();

            Vec3 awayVector = archon.position().subtract(archon.getTarget().position()).normalize();
            Vec3 retreatPos = archon.position().add(awayVector.scale(2.0));

            archon.getNavigation().moveTo(retreatPos.x, retreatPos.y, retreatPos.z, 1.0f);
        }


        @Override
        public void stop() {
            archon.performTeleport(1, archon.getEyePosition());
            cooldown = 200;
        }
    }
}
