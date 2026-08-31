package net.razetka.scguns_oregunized.common.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import top.ribs.scguns.entity.projectile.ProjectileEntity;

public class CorrodingFlaskProjectileEntity extends ProjectileEntity {
    public CorrodingFlaskProjectileEntity(EntityType<? extends Entity> entityType, Level worldIn) {
        super(entityType, worldIn);
    }
}
