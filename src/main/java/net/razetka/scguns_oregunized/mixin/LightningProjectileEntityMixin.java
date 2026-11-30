package net.razetka.scguns_oregunized.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.common.entity.mobs.manadel.ManadelEntity;
import net.razetka.scguns_oregunized.init.ModTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ribs.scguns.entity.projectile.LightningProjectileEntity;

@Mixin(LightningProjectileEntity.class)
public abstract class LightningProjectileEntityMixin {
    @Shadow protected abstract void spawnLightningParticles(Vec3 position);

    @Inject(method = "onHitEntity", at = @At("TAIL"), remap = false)
    protected void scguns_oregunized$onHitEntity(Entity entity, Vec3 hitVec, Vec3 startVec, Vec3 endVec, boolean headshot, CallbackInfo ci) {
        if (entity instanceof ManadelEntity manadel) {
            manadel.stunTeleport(100);
        }
    }

    @WrapMethod(method = "bounceToNextTarget", remap = false)
    private void scguns_oregunized$bounceToNextTarget(LivingEntity nextTarget, Vec3 previousPosition, Operation<Void> original) {
        LightningProjectileEntity lightningProjectile = (LightningProjectileEntity) (Object) this;
        if (lightningProjectile.getOwner().getType().is(ModTags.Entities.STELLAR_ORDER_MOBS)) { // Prevent Arcing from mobs
            return;
        }
        else {
            original.call(nextTarget, previousPosition);
        }
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"), remap = false)
    protected void scguns_oregunized$onHitBlock(BlockState state, BlockPos pos, Direction face, double x, double y, double z, CallbackInfo ci) {
        LightningProjectileEntity lightningProjectile = (LightningProjectileEntity) (Object) this;
        if (state.is(ModTags.MAUVITE_BLOCKS)) {
            scguns_oregunized$spawnParticlesAndSounds(new Vec3(x, y + 0.1, z), lightningProjectile.level());
            scguns_oregunized$createExplosion(new Vec3(x, y, z), lightningProjectile.level(), lightningProjectile);
        }
    }

    @Unique
    private void scguns_oregunized$createExplosion(Vec3 position, Level level, LightningProjectileEntity lightningProjectile) {
        final float EXPLOSION_RADIUS = 9f;

        double y = position.y + lightningProjectile.getType().getDimensions().height * 0.5;

        int minX = Mth.floor(position.x - EXPLOSION_RADIUS);
        int maxX = Mth.floor(position.x + EXPLOSION_RADIUS);
        int minY = Mth.floor(y - EXPLOSION_RADIUS);
        int maxY = Mth.floor(y + EXPLOSION_RADIUS);
        int minZ = Mth.floor(position.z - EXPLOSION_RADIUS);
        int maxZ = Mth.floor(position.z + EXPLOSION_RADIUS);


        for (LivingEntity hitEntity : level.getEntitiesOfClass(LivingEntity.class, new AABB(minX, minY, minZ, maxX, maxY, maxZ))) {
            if (hitEntity.ignoreExplosion()) continue;  

            double distanceTo = Mth.sqrt((float) hitEntity.distanceToSqr(position) / EXPLOSION_RADIUS);
            double exposure = Explosion.getSeenPercent(position, hitEntity);

            float baseDamage = lightningProjectile.getDamage();
            float damage = (float) ((1 - distanceTo) * exposure * baseDamage * 2);

            double pX = -(hitEntity.getX() - position.x);
            double pZ = -(hitEntity.getZ() - position.z);

            if (damage > 0.1) {
                hitEntity.hurt(lightningProjectile.getOwner().damageSources().lightningBolt(), damage);
                hitEntity.knockback(0.5f, pX, pZ);

                spawnLightningParticles(hitEntity.getEyePosition());
            }
        }
    }

        @Unique
    private void scguns_oregunized$spawnParticlesAndSounds(Vec3 position, Level level) {
        if (!level.isClientSide) {
            ServerLevel serverLevel = (ServerLevel) level;

            serverLevel.sendParticles(ParticleTypes.FLASH, position.x, position.y, position.z, 1, 0.0F, 0.0F, 0.0F, 0.0F);

            serverLevel.playSound(null, new BlockPos((int) position.x, (int) (position.y), (int) position.z),
                    SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.BLOCKS);
            serverLevel.playSound(null, new BlockPos((int) position.x, (int) (position.y), (int) position.z),
                    SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.BLOCKS);

        }
    }



}
