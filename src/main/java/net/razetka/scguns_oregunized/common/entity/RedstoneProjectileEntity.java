package net.razetka.scguns_oregunized.common.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.razetka.scguns_oregunized.init.ModParticleTypes;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.entity.projectile.ProjectileEntity;
import top.ribs.scguns.item.GunItem;

public class RedstoneProjectileEntity extends ProjectileEntity {
    public RedstoneProjectileEntity(EntityType<? extends Entity> entityType, Level worldIn) {
        super(entityType, worldIn);
    }

    @Override
    protected void onProjectileTick() {
        if (this.level().isClientSide()) {
            if (this.tickCount % 3 == 0) {
                this.level().addParticle(ModParticleTypes.REDSTONE_RING_PARTICLE.get(), this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            }
        }
    }

    public RedstoneProjectileEntity(EntityType<? extends Entity> entityType, Level worldIn, LivingEntity shooter, ItemStack weapon, GunItem item, Gun modifiedGun) {
        super(entityType, worldIn, shooter, weapon, item, modifiedGun);
    }
}
