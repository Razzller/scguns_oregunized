package net.razetka.scguns_oregunized.common.entity.throwable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.razetka.scguns_oregunized.init.ModEffects;
import net.razetka.scguns_oregunized.init.ModEntities;
import net.razetka.scguns_oregunized.init.ModItems;
import net.razetka.scguns_oregunized.init.ModParticleTypes;
import top.ribs.scguns.entity.throwable.ThrowableGrenadeEntity;
import top.ribs.scguns.entity.throwable.ThrowableItemEntity;

import java.util.List;


public class ThrowableArcGrenadeEntity extends ThrowableGrenadeEntity {
    public float rotation;
    public float prevRotation;
    boolean shouldBounce;
    int maxBounces = 4;
    int currentExplosion = 0;
    int explosionDelay = 0;

    public ThrowableArcGrenadeEntity(EntityType<? extends ThrowableItemEntity> entityType, Level worldIn) {
        super(entityType, worldIn);
    }

    public ThrowableArcGrenadeEntity(Level world, LivingEntity entity, int timeLeft) {
        super(ModEntities.THROWABLE_ARC_GRENADE.get(), world, entity);
        this.setShouldBounce(true);
        this.setGravityVelocity(0.05F);
        this.setItem(new ItemStack(ModItems.ARC_GRENADE.get()));
        this.setMaxLife(timeLeft);
    }

    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        this.prevRotation = this.rotation;
        double speed = this.getDeltaMovement().length();
        this.particleTick();
        explosionDelay = Math.max(0, --explosionDelay);
        super.tick();
    }

    @Override
    protected void onHit(HitResult result) {
        double speed = this.getDeltaMovement().length();
        switch (result.getType()) {
            case BLOCK: {
                BlockHitResult blockResult = (BlockHitResult) result;
                BlockPos resultPos = blockResult.getBlockPos();
                BlockState state = this.level().getBlockState(resultPos);
                SoundEvent event = state.getBlock().getSoundType(state, this.level(), resultPos, this).getStepSound();
                if (speed > 0.1) {
                    this.level().playSound(null, result.getLocation().x, result.getLocation().y, result.getLocation().z, event, SoundSource.AMBIENT, 1.0F, 1.0F);
                }

                this.bounce(blockResult.getDirection());
                break;
            }
            case ENTITY: {
                EntityHitResult entityResult = (EntityHitResult) result;
                Entity entity = entityResult.getEntity();

                if (speed > 0.1) {
                    entity.hurt(entity.damageSources().thrown(this, this.getOwner()), 1.0F);
                }

                this.bounce(Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite());
                this.setDeltaMovement(this.getDeltaMovement().multiply( 0.25F, 1.0F, 0.25F));
            }
        }
    }

    void bounce(Direction direction) {
        if (explosionDelay == 0) {
            explosionDelay = 10;
            currentExplosion += 1;
            //level().explode(this, this.getX(), this.getY(), this.getZ(), 3, Level.ExplosionInteraction.NONE);
            doElectricExplosion(level(), this.getX(), this.getY(), this.getZ());
        }
        double initialXVelocity = 0;
        double initialZVelocity = 0;
        if (currentExplosion == 1) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.75, 0.75, 0.75));
            initialXVelocity = this.getDeltaMovement().x;
            initialZVelocity = this.getDeltaMovement().z;
        }
        double randomDirX = RandomSource.create().nextBoolean() ? initialXVelocity : -initialXVelocity;
        double randomDirZ = RandomSource.create().nextBoolean() ? initialZVelocity : -initialZVelocity;
        float randomMultiplier = (float) (Math.random() * 0.5 - 1);
        switch (direction.getAxis()) {
            case X:
                this.setDeltaMovement(randomDirX * randomMultiplier, 0.3, randomDirZ * randomMultiplier);
                break;
            case Y:
                this.setDeltaMovement(randomDirX * randomMultiplier, this.getDeltaMovement().y * -1, randomDirZ * randomMultiplier);
                if (this.getDeltaMovement().y() < (double)this.getGravity()) {
                    this.setDeltaMovement(randomDirX * randomMultiplier, this.getDeltaMovement().y, randomDirZ * randomMultiplier);
                }
                break;
            case Z:
                this.setDeltaMovement(this.getDeltaMovement().multiply(randomDirX * randomMultiplier, 1.0F, -randomDirZ * randomMultiplier));
        }
        if (currentExplosion >= maxBounces) {
            this.remove(RemovalReason.KILLED);
        }
    }



    public void doElectricExplosion(Level level, double x, double y, double z) {
        level.addParticle(ParticleTypes.FLASH, x, y, z, 0, 0, 0);

        float explosionRadius = 4;
        int minX = Mth.floor(x - explosionRadius - 1.0D);
        int maxX = Mth.floor(x + explosionRadius + 1.0D);
        int minY = Mth.floor(y - explosionRadius - 1.0D);
        int maxY = Mth.floor(y + explosionRadius + 1.0D);
        int minZ = Mth.floor(z - explosionRadius - 1.0D);
        int maxZ = Mth.floor(z + explosionRadius + 1.0D);

        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, new AABB(minX, minY, minZ, maxX, maxY, maxZ));
        Vec3 explosionPos = new Vec3(x, y, z);

        for(LivingEntity entity : entities) {
            if (entity.ignoreExplosion()) continue;

            double distance = Math.sqrt(entity.distanceToSqr(explosionPos));
            double maxDamageDistance = explosionRadius;
            double maxDistance = explosionRadius * 2.0;

            if(distance >= maxDistance) {
                continue;
            }

            float damage;
            if (distance <= maxDamageDistance) {
                damage = 20;
            } else {
                float falloffMultiplier = 1.0f - (float)((distance - maxDamageDistance) / (maxDistance - maxDamageDistance));
                damage = 20 * falloffMultiplier;
            }

            int particleCount = 3;
            for (int i = 0; i < particleCount; i++) {
                entity.level().addParticle(ModParticleTypes.ELECTRICITY_PARTICLE.get(),
                        entity.getRandomX(0.75), entity.getRandomY(), entity.getRandomZ(0.75),
                        0.0, 0.0,0.0);
            }
            DamageSource source = this.damageSources().explosion(getOwner(), this);
            entity.hurt(source, damage);
            if (entity.hasEffect(ModEffects.ELECTROCUTED.get())) {

                int currentAmplifier = entity.getEffect(ModEffects.ELECTROCUTED.get()).getAmplifier();
                int currentDuration = entity.getEffect(ModEffects.ELECTROCUTED.get()).getDuration();
                entity.addEffect(new MobEffectInstance(ModEffects.ELECTROCUTED.get(), currentDuration + 100, currentAmplifier + 1));

            } else {
                entity.addEffect(new MobEffectInstance(ModEffects.ELECTROCUTED.get(), 100, 0, false, true));
            }
        }
    }
}
