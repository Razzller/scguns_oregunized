package net.razetka.scguns_oregunized.common.entity.mobs.archon;

import galena.oreganized.index.OItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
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
import net.razetka.scguns_oregunized.common.entity.mobs.zGoals.NearestTagAttackableTargetGoal;
import net.razetka.scguns_oregunized.common.entity.mobs.zGoals.NewGunAttackGoal;
import net.razetka.scguns_oregunized.init.ModEntities;
import net.razetka.scguns_oregunized.init.ModSounds;
import net.razetka.scguns_oregunized.init.ModTags;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.ribs.scguns.config.EntityEquipmentConfig;
import top.ribs.scguns.entity.ai.AIType;
import top.ribs.scguns.item.AmmoItem;
import top.ribs.scguns.item.GrenadeItem;
import top.ribs.scguns.item.GunItem;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ArchonEntity extends AbstractOrderEntity {
    private static final EntityDataAccessor<Boolean> ATTACKING =
            SynchedEntityData.defineId(ArchonEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ATTACK_TIMEOUT =
            SynchedEntityData.defineId(ArchonEntity.class, EntityDataSerializers.INT);
    private static final UUID SPEED_MODIFIER_UUID = UUID.fromString("78fb08b8-e0dd-4cd4-ba18-d4aa96f22370");

    private static final int MAX_SHREDDERS_NEARBY = 6;
    private static final float SHREDDER_SEARCH_RADIUS = 32f;

    public static final int NUM_ILLUSIONS = 4;
    public static final int ILLUSION_TRANSITION_TICKS = 3;
    public static final int ILLUSION_SPREAD = 3;
    public int clientSideIllusionTicks;
    public final Vec3[][] clientSideIllusionOffsets;
    public boolean isPreparingGrenade = false;

    private int illusionTicks = 0;

    public ArchonEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);

        this.clientSideIllusionOffsets = new Vec3[2][4];

        for(int i = 0; i < 4; ++i) {
            this.clientSideIllusionOffsets[0][i] = Vec3.ZERO;
            this.clientSideIllusionOffsets[1][i] = Vec3.ZERO;
        }
    }
    private boolean secondPhaseTriggered = false;

    private Vec3 teleportFrenzyOrigin;
    private boolean teleportFrenzyActive = false;
    private int teleportFrenzyCooldown = 0;
    private int teleportFrenzyCount = 7;

    private int randomTpCooldown = 100;





    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 60.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ARMOR, 20F)
                .add(Attributes.ARMOR_TOUGHNESS, 6f)
                .add(Attributes.ATTACK_DAMAGE, 4F)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0F)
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
        this.goalSelector.addGoal(1, new RetreatGoal(this));
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ArchonGrenadeAttackGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0f));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true,
                player -> !((Player) player).isCreative() && !player.isSpectator()));
        this.targetSelector.addGoal(3, new NearestTagAttackableTargetGoal(this, LivingEntity.class , true, ModTags.Entities.STELLAR_ORDER_HOSTILE_TO));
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
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        if (!secondPhaseTriggered){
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
        --illusionTicks;

        --randomTpCooldown;
        if (this.getTarget() != null) {
            handleRandomTeleports();
        }
        if (!level().isClientSide()) {
            if (teleportFrenzyActive) {
                handleTeleportFrenzy();
                this.getNavigation().stop();
            }
        }
    }

    public void handleSecondPhase() {
        if (!secondPhaseTriggered && this.getHealth() < this.getMaxHealth() / 2) {
            secondPhaseTriggered = true;
            teleportFrenzyActive = true;
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 4, false, false));
            this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 5, false, false));
            if (Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED)).getModifier(SPEED_MODIFIER_UUID) == null) {
                Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED)).addPermanentModifier(
                        new AttributeModifier(SPEED_MODIFIER_UUID, "Second phase speed boost", 0.08, AttributeModifier.Operation.ADDITION)
                );
            }
            this.setItemInHand(InteractionHand.MAIN_HAND, OItems.ELECTRUM_AXE.get().getDefaultInstance());
        }
    }

    public void handleTeleportFrenzy() {
        teleportFrenzyCooldown = Math.max(0, --teleportFrenzyCooldown);
        if (teleportFrenzyCooldown <= 0) {
            teleportFrenzyCooldown = 8; //Wait 8 ticks before teleporting again
            --teleportFrenzyCount;
            performTeleport(false, teleportFrenzyOrigin);
            if (teleportFrenzyCount <= 0) {
                teleportFrenzyActive = false;
            }
        }
    }

    public void handleRandomTeleports() {
        double distanceToSquared = this.distanceToSqr(getTarget().getX(), getTarget().getY(), getTarget().getZ());
        if (secondPhaseTriggered) {
//            if (distanceToSquared < 8 * 8 && randomTpCooldown <= 0) {
//                performTeleport(true, this.getEyePosition());
//                randomTpCooldown = (int) (Math.random() * 100 + 120);
//            }
        }
        else {
            if (distanceToSquared < 12 * 12 && randomTpCooldown <= 0) {
                performTeleport(false, this.getEyePosition());
                randomTpCooldown = (int) (Math.random() * 160 + 200);
            }
        }
    }


    public void performTeleport(boolean spawnShredders, Vec3 center) {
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
                    double currentDist = this.distanceTo(target);
                    if (currentDist < 6.0) {
                        Vec3 awayVector = this.position().subtract(target.position()).normalize();
                        randomX = this.getX() + awayVector.x * 10.0;
                        randomZ = this.getZ() + awayVector.z * 10.0;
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

            if (spawnShredders) {
                spawnShredders(oldPos);
            }
        }
    }

    public void spawnShredders(Vec3 oldPos) {
        int count = (int) (Math.random() * 2 + 1);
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

    public boolean isSecondPhaseTriggered() {
        return secondPhaseTriggered;
    }

    public void setIllusionTicks(int duration) {
        illusionTicks = duration;
    }

    public int getIllusionTicks() {
        return illusionTicks;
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

    public Vec3[] getIllusionOffsets(float pPartialTicks) {
        if (this.clientSideIllusionTicks <= 0) {
            return this.clientSideIllusionOffsets[1];
        } else {
            double d0 = (((float)this.clientSideIllusionTicks - pPartialTicks) / 3.0F);
            d0 = Math.pow(d0, 0.25D);
            Vec3[] avec3 = new Vec3[4];

            for(int i = 0; i < 4; ++i) {
                avec3[i] = this.clientSideIllusionOffsets[1][i].scale(1.0D - d0).add(this.clientSideIllusionOffsets[0][i].scale(d0));
            }

            return avec3;
        }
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

            return (archon.secondPhaseTriggered &&
                    cooldown <= 0 &&
                    archon.getTarget() != null &&
                    archon.distanceTo(archon.getTarget()) < 6);
        }

        @Override
        public boolean canContinueToUse() {
            --retreatTicks;
            return (retreatTicks > 0);
        }

        @Override
        public void start() {
            retreatTicks = 20;
            archon.getNavigation().stop();

            Vec3 awayVector = archon.position().subtract(archon.getTarget().position()).normalize();
            Vec3 retreatPos = archon.position().add(awayVector.scale(2.0));

            archon.getNavigation().moveTo(retreatPos.x, retreatPos.y, retreatPos.z, 1.0f);
        }


        @Override
        public void stop() {
            archon.performTeleport(true, archon.getEyePosition());
            cooldown = 200;
        }
    }
}
