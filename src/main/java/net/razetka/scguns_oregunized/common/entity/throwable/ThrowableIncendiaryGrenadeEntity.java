package net.razetka.scguns_oregunized.common.entity.throwable;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.common.IncendiaryGrenadeRing;
import net.razetka.scguns_oregunized.init.ModEntities;
import net.razetka.scguns_oregunized.init.ModItems;
import top.ribs.scguns.entity.throwable.ThrowableGrenadeEntity;

public class ThrowableIncendiaryGrenadeEntity extends ThrowableGrenadeEntity
{
    private final float explosionRadius;
    private int ringTicks;
    private final int ringDuration;
    private final int activationDelay;
    private boolean ringActive = false;

    public ThrowableIncendiaryGrenadeEntity(EntityType<? extends ThrowableGrenadeEntity> entityType, Level worldIn)
    {
        super(entityType, worldIn);
        this.explosionRadius = 4.0f;
        this.ringDuration = 10 * 20;
        this.activationDelay = 40;
        this.ringTicks = 0;
    }

    public ThrowableIncendiaryGrenadeEntity(Level world, LivingEntity entity, int timeLeft, float radius)
    {
        super(ModEntities.THROWABLE_INCENDIARY_GRENADE.get(), world, entity);
        this.setShouldBounce(true);
        this.setItem(new ItemStack(ModItems.INCENDIARY_GRENADE.get()));
        this.setMaxLife(timeLeft);
        this.explosionRadius = radius;
        this.ringDuration = 10 * 20;
        this.activationDelay = 40;
        this.ringTicks = 0;
    }

    @Override
    protected void defineSynchedData()
    {
    }

    @Override
    public void tick()
    {
        super.tick();

        if (!ringActive && this.tickCount >= this.activationDelay) {
            ringActive = true;
            this.setMaxLife(this.tickCount + this.ringDuration);
            onRingActivation();
        }

        if (ringActive) {
            ringTicks++;
            emitRingParticles();
            applyEffects();

            if (ringTicks >= ringDuration) {
                this.remove(RemovalReason.KILLED);
            }
        }
    }


    private void onRingActivation() {
        double y = this.getY() + this.getType().getDimensions().height * 0.5;
        this.level().playSound(null, this.getX(), y, this.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 2, 1);
    }

    private void emitRingParticles() {
        Vec3 center = this.position();
        float intensity = 0.8f;

        if (!this.level().isClientSide) {
            IncendiaryGrenadeRing.spawnFlameParticles(this.level(), center, this.explosionRadius, intensity, this.random);
        }
    }

    private void applyEffects() {
        if (!this.level().isClientSide) {
            Vec3 center = this.position();
            IncendiaryGrenadeRing.applyEffects(this.level(), center, this.explosionRadius);
            //IncendiaryGrenadeRing.extinguishFireInArea(this.level(), center, this.explosionRadius);
        }
    }

    @Override
    public void onDeath()
    {
        if (!ringActive) {
            ringActive = true;
            onRingActivation();
        }
    }
}
