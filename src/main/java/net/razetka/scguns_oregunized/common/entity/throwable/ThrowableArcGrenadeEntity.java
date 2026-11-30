package net.razetka.scguns_oregunized.common.entity.throwable;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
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
    private boolean hasBounced = false;
    private int currentExplosion = 0;
    private int explosionDelay = 20;

    private final int MAX_BOUNCES = 5;
    private final float MAX_AWAY_DISTANCE = 6.0f;
    private Vec3 firstBouncePos;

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
        super.tick();
        this.prevRotation = this.rotation;
        this.particleTick();
        if (hasBounced) {
            explosionDelay = Math.max(0, --explosionDelay);
            if (explosionDelay == 0) {
                doElectricExplosion(level());
                hasBounced = false;
                explosionDelay = 20;
            }
        }
        if (currentExplosion >= MAX_BOUNCES) {
            this.discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        firstBouncePos = this.getPosition(0);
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
        switch (direction.getAxis()) {
            case X:
                this.setDeltaMovement(this.getDeltaMovement().multiply(-0.75F, 0.9F, 0.9F));
                break;
            case Y:
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.9F, -0.5F, 0.9F));
                if (this.getDeltaMovement().y() < (double)this.getGravity()) {
                    this.setDeltaMovement(this.getDeltaMovement().multiply(1.0F, 0.0F, 1.0F));
                }
                break;
            case Z:
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.9F, 0.9F, -0.75F));
        }
        if (!hasBounced) {
            hasBounced = true;
        }
    }

    private static Vec3 generateRandomDirection(RandomSource random) {
        float x, y, z;
        float lengthSquared;

        do {
            x = random.nextFloat() * 2.0f - 1.0f;
            y = random.nextFloat() / 2 + 0.25f;
            z = random.nextFloat() * 2.0f - 1.0f;
            lengthSquared = x * x + y * y + z * z;
        } while ((lengthSquared > 1.0f || lengthSquared < 0.001f));

        float length = net.minecraft.util.Mth.sqrt(lengthSquared);
        return new Vec3(x / length, y / length, z / length);
    }


    public void doElectricExplosion(Level level) {
        ++currentExplosion;

        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        level.addParticle(ParticleTypes.FLASH, x, y, z, 0, 0, 0);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 3f, 1f);

        float speed = 0.5f;
        Vec3 direction = generateRandomDirection(this.random).scale(speed);
        double distToFirstPos = this.distanceToSqr(firstBouncePos);

        System.out.println(distToFirstPos);
        if (distToFirstPos > MAX_AWAY_DISTANCE * MAX_AWAY_DISTANCE) {
            direction = new Vec3(
                    firstBouncePos.normalize().x,
                    firstBouncePos.normalize().y,
                    firstBouncePos.normalize().z
            );
        }
        this.setDeltaMovement(direction);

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

    private void spawnLightningParticles(LivingEntity entity) {
        if (this.level() instanceof ClientLevel clientLevel) {
            double distance = this.distanceTo(entity);
            Vec3 direction = this.getPosition(0).subtract(entity.getEyePosition()).normalize();
            double stepSize = 0.1;
            for (double d = 0; d < distance; d += stepSize) {
                Vec3 particlePos = entity.getEyePosition().add(direction.scale(d));
                clientLevel.addParticle(ParticleTypes.ELECTRIC_SPARK, particlePos.x, particlePos.y, particlePos.z, 0, 0, 0);
            }
        }
    }
}
