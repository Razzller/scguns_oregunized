package net.razetka.scguns_oregunized.common.entity.mobs.arphilem;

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
import net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs.AbstractOrderEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.ai.NewGunAttackGoal;
import net.razetka.scguns_oregunized.common.entity.mobs.ai.NewMeleeAttackGoal;
import net.razetka.scguns_oregunized.common.entity.mobs.ai.PanicWhenBlinded;
import net.razetka.scguns_oregunized.init.ModSounds;
import net.razetka.scguns_oregunized.init.ModTags;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.ribs.scguns.config.EntityEquipmentConfig;
import top.ribs.scguns.entity.ai.AIType;
import top.ribs.scguns.item.GunItem;

import static net.razetka.scguns_oregunized.init.ModTags.Entities.STELLAR_ORDER_HOSTILE_TO;

public class ArphilemEntity extends AbstractOrderEntity {
    private final AIType aiType;

    private static final EntityDataAccessor<Boolean> ATTACKING =
            SynchedEntityData.defineId(ArphilemEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ATTACK_TIMEOUT =
            SynchedEntityData.defineId(ArphilemEntity.class, EntityDataSerializers.INT);

    public ArphilemEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);

        // Random AI type; 50% Tactical, 25% Smart, 25% Reckless
        if (this.getRandom().nextFloat() > 0.5f) aiType = AIType.TACTICAL;
        else if (this.getRandom().nextFloat() > 0.25f) aiType = AIType.SMART;
        else aiType = AIType.RECKLESS;
    }


    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 30.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ARMOR, 16F)
                .add(Attributes.ARMOR_TOUGHNESS, 6f)
                .add(Attributes.ATTACK_DAMAGE, 4F)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0F)
                .add(Attributes.FOLLOW_RANGE, 48D);
    }

    @Override
    public void handleEntityEvent(byte pId) {
        super.handleEntityEvent(pId);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @org.jetbrains.annotations.Nullable SpawnGroupData spawnData, @org.jetbrains.annotations.Nullable CompoundTag dataTag) {
        EntityEquipmentConfig.equipEntity(this, "scguns_oregunized:arphilem");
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
    public void customRegisterGoals() {
        super.customRegisterGoals();
        this.goalSelector.removeAllGoals(goal -> true);

        ItemStack mainHandItem = this.getMainHandItem();
        if (mainHandItem.getItem() instanceof GunItem) {
            this.goalSelector.addGoal(2, new NewGunAttackGoal<>(this, this.getMainHandItem(), 1.0F, aiType, 3, 1.0f, 1.0f));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false,
                    player -> !((Player) player).isCreative() && !player.isSpectator()));
        }
        else {
            this.goalSelector.addGoal(2, new NewMeleeAttackGoal(this, 1.0D, false));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true,
                    player -> !((Player) player).isCreative() && !player.isSpectator()));

        }
        this.goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(1, new PanicWhenBlinded(this, 1.2f));
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class , true, (entity) -> entity.getType().is(STELLAR_ORDER_HOSTILE_TO)));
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
}
