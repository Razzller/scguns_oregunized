package net.razetka.scguns_oregunized.common.entity.mobs.centurion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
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
import net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs.AbstractUnionEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.ai.NewGunAttackGoal;
import net.razetka.scguns_oregunized.common.entity.mobs.ai.NewMeleeAttackGoal;
import net.razetka.scguns_oregunized.common.entity.mobs.ai.PanicWhenBlinded;
import net.razetka.scguns_oregunized.init.ModItems;
import net.razetka.scguns_oregunized.init.ModSounds;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.ribs.scguns.config.EntityEquipmentConfig;
import top.ribs.scguns.entity.ai.AIType;
import top.ribs.scguns.item.GunItem;

import static net.razetka.scguns_oregunized.init.ModTags.Entities.WHITE_WOLF_HOSTILE_TO;

public class CenturionEntity extends AbstractUnionEntity {
    private static final EntityDataAccessor<Boolean> ATTACKING =
            SynchedEntityData.defineId(CenturionEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ATTACK_TIMEOUT =
            SynchedEntityData.defineId(CenturionEntity.class, EntityDataSerializers.INT);

    public CenturionEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public boolean preparingClub = false;
    public boolean hasShot = false;

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 30.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.275D)
                .add(Attributes.ARMOR, 20F)
                .add(Attributes.ARMOR_TOUGHNESS, 6f)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2F)
                .add(Attributes.ATTACK_DAMAGE, 4F)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5F)
                .add(Attributes.FOLLOW_RANGE, 48D);
    }


    @Override
    public void handleEntityEvent(byte pId) {
        super.handleEntityEvent(pId);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        EntityEquipmentConfig.equipEntity(this, "scguns_oregunized:centurion");
        return super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
    }

    // Vanilla registerGoals is called before equipment is assigned
    public void customRegisterGoals() {
        reassesedGoals = true;
        this.goalSelector.removeAllGoals(goal -> true);
        boolean mustSee;

        ItemStack mainHandItem = this.getMainHandItem();
        boolean isHoldingSabretusk = mainHandItem.is(ModItems.SABRETUSK.get());
        boolean isHoldingAGun = mainHandItem.getItem() instanceof GunItem;

        if (isHoldingSabretusk) {
            this.goalSelector.addGoal(3, new SabretuskGunAttackGoal<>(this, 1.0F, AIType.TACTICAL, 4));
            this.goalSelector.addGoal(2, new CenturionJumpAttackGoal(this));
            this.goalSelector.addGoal(2, new SabretuskRushGoal(this, 1.0f));
            mustSee = false;
            } else if (isHoldingAGun) {
            this.goalSelector.addGoal(3, new NewGunAttackGoal<>(this, this.getMainHandItem(), 1.0F, AIType.TACTICAL, 4, 1.2f, 1.2f));
            mustSee = false;
        } else {
            this.goalSelector.addGoal(2, new NewMeleeAttackGoal(this, 1.2D, false));
            mustSee = true;
        }
        this.goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(1, new PanicWhenBlinded(this, 1.2f));
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new CenturionThrowingClubAttackGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, (double)1.0F));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, mustSee,
                player -> !((Player) player).isCreative() && !player.isSpectator()));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class , mustSee, (entity) -> entity.getType().is(WHITE_WOLF_HOSTILE_TO)));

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
    public boolean canHoldItem(ItemStack stack) {
        return true;
    }




    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
    }

    public boolean isAttacking() {
        return this.entityData.get(ATTACKING);
    }

    public int getAttackTimeout() {
        return this.entityData.get(ATTACK_TIMEOUT);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return ModSounds.TIRONE_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return ModSounds.TIRONE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TIRONE_DEATH.get();
    }
}
