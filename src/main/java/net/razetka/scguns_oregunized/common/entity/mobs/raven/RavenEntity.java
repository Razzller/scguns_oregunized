package net.razetka.scguns_oregunized.common.entity.mobs.raven;

import galena.oreganized.index.OEffects;
import galena.oreganized.index.OItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.razetka.scguns_oregunized.init.ModItems;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.UUID;

public class RavenEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> DESPAWN_TIMER =
            SynchedEntityData.defineId(RavenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SUMMONED_BY_PACT =
            SynchedEntityData.defineId(RavenEntity.class, EntityDataSerializers.BOOLEAN);

    private boolean summonedByPact = false;
    private UUID summonerUUID;
    private static final int DEFAULT_DESPAWN_TIME = 5000;
    private final float ESCAPE_EFFECT_RADIUS = 5f;

    public RavenEntity(EntityType<? extends PathfinderMob> pEntityType, Level pLevel, boolean summonedByPact) {
        super(pEntityType, pLevel);
        this.summonedByPact = summonedByPact;
        if (summonedByPact) {
            this.setDespawnTimer(DEFAULT_DESPAWN_TIME);
        }
    }


    public RavenEntity(EntityType<? extends PathfinderMob> entityEntityType, Level level) {
        this(entityEntityType, level, false);
    }


    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 100D)
                .add(Attributes.FOLLOW_RANGE, 24D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0f)
                .add(Attributes.ATTACK_KNOCKBACK, 0f)
                .add(Attributes.ATTACK_DAMAGE, 0f);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 10.0f, 1.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        performEscape();
        return false;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack item = player.getItemInHand(hand);
        if (item.is(OItems.UNKNOWN_DEVICE.get())) {
            if (!this.level().isClientSide()) {
                if (!player.getAbilities().instabuild) item.shrink(1);
                performEscape();
                ItemEntity gun = new ItemEntity(level(), this.getX(), this.getY(), this.getZ(), ModItems.CORVID.get().getDefaultInstance());
                gun.setPickUpDelay(20);
                this.level().addFreshEntity(gun);
            }
        }
        else {
            player.displayClientMessage(Component.translatable("message.scguns_oregunized.raven.needs_device"), true);
        }
        return super.mobInteract(player, hand);
    }

    private void performEscape() {
        this.discard();
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 15; i++) {
                double offsetX = (this.random.nextDouble() - 0.5);
                double offsetY = this.random.nextDouble();
                double offsetZ = (this.random.nextDouble() - 0.5);

                serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        this.getX() + offsetX,
                        this.getY() + offsetY + 1.0,
                        this.getZ() + offsetZ,
                        1, 0.0, 0.05, 0.0, 0.01);
            }

            for (int i = 0; i < 8; i++) {
                double offsetX = (this.random.nextDouble() - 0.5) * 1.5;
                double offsetY = this.random.nextDouble() * 1.5;
                double offsetZ = (this.random.nextDouble() - 0.5) * 1.5;

                serverLevel.sendParticles(ParticleTypes.SMOKE,
                        this.getX() + offsetX,
                        this.getY() + offsetY + 1.0,
                        this.getZ() + offsetZ,
                        1, 0.0, 0.05, 0.0, 0.01);
            }
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.SPIDER_HURT, SoundSource.HOSTILE, 1.5F, 0.4F);
        }

        giveBrainDamage(level());
    }

    private void giveBrainDamage(Level level) {
        int minX = Mth.floor(this.getX() - ESCAPE_EFFECT_RADIUS);
        int maxX = Mth.floor(this.getX() + ESCAPE_EFFECT_RADIUS);
        int minY = Mth.floor(this.getY() - ESCAPE_EFFECT_RADIUS);
        int maxY = Mth.floor(this.getY() + ESCAPE_EFFECT_RADIUS);
        int minZ = Mth.floor(this.getZ() - ESCAPE_EFFECT_RADIUS);
        int maxZ = Mth.floor(this.getZ() + ESCAPE_EFFECT_RADIUS);


        for (LivingEntity player : level.getEntitiesOfClass(Player.class, new AABB(minX, minY, minZ, maxX, maxY, maxZ))) {
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0, false, false, false));
        }
    }

    public void createSpawnEffect() {
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 40; i++) {
                double offsetX = (this.random.nextDouble() - 0.5) * 2.5;
                double offsetY = this.random.nextDouble() * 2.5;
                double offsetZ = (this.random.nextDouble() - 0.5) * 2.5;

                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                        this.getX() + offsetX,
                        this.getY() + offsetY,
                        this.getZ() + offsetZ,
                        1, 0.0, 0.15, 0.0, 0.03);
            }

            for (int i = 0; i < 15; i++) {
                double offsetX = (this.random.nextDouble() - 0.5) * 2.0;
                double offsetY = this.random.nextDouble() * 2.0;
                double offsetZ = (this.random.nextDouble() - 0.5) * 2.0;

                serverLevel.sendParticles(ParticleTypes.WITCH,
                        this.getX() + offsetX,
                        this.getY() + offsetY + 1.0,
                        this.getZ() + offsetZ,
                        1, 0.0, 0.1, 0.0, 0.02);
            }

            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 1.0F, 0.8F);
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DESPAWN_TIMER, DEFAULT_DESPAWN_TIME);
        this.entityData.define(SUMMONED_BY_PACT, false);
    }

    public void setSummoner(Player player) {
        this.summonerUUID = player.getUUID();
    }

    @Nullable
    public Player getSummoner() {
        if (summonerUUID != null && !this.level().isClientSide()) {
            return Objects.requireNonNull(this.level().getServer()).getPlayerList().getPlayer(summonerUUID);
        }
        return null;
    }

    public void setDespawnTimer(int timer) {
        this.entityData.set(DESPAWN_TIMER, timer);
    }

    public int getDespawnTimer() {
        return this.entityData.get(DESPAWN_TIMER);
    }

    public boolean isSummonedByPact() {
        return this.entityData.get(SUMMONED_BY_PACT);
    }

    public void setSummonedByPact(boolean summoned) {
        this.entityData.set(SUMMONED_BY_PACT, summoned);
        this.summonedByPact = summoned;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("SummonedByPact", this.summonedByPact);

        if (this.summonerUUID != null) {
            compound.putUUID("SummonerUUID", this.summonerUUID);
        }
    }
    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);

        this.summonedByPact = compound.getBoolean("SummonedByPact");
        this.setSummonedByPact(this.summonedByPact);

        if (compound.contains("SummonerUUID")) {
            this.summonerUUID = compound.getUUID("SummonerUUID");
        }
    }
}
