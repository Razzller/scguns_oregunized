package net.razetka.scguns_oregunized.common.entity;

import galena.oreganized.index.OEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.razetka.scguns_oregunized.Config;
import net.razetka.scguns_oregunized.init.ModEntities;
import net.razetka.scguns_oregunized.init.ModItems;
import net.razetka.scguns_oregunized.Config;
import net.razetka.scguns_oregunized.init.ModParticleTypes;

import static net.razetka.scguns_oregunized.common.entity.LeadRoundProjectileEntity.spawnParticles;


public class ThrowingClubEntity extends ThrowableItemProjectile {
    private boolean dropsOnBlockHit = true;

    public ThrowingClubEntity(EntityType<? extends ThrowingClubEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public ThrowingClubEntity(Level pLevel, LivingEntity pShooter) {
        super(ModEntities.THROWING_CLUB.get(), pShooter, pLevel);
    }

    public ThrowingClubEntity(Level pLevel, LivingEntity pShooter, boolean dropsOnBlockHit) {
        super(ModEntities.THROWING_CLUB.get(), pShooter, pLevel);
        this.dropsOnBlockHit = dropsOnBlockHit;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.THROWING_CLUB.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult pResult) {
        super.onHitEntity(pResult);
        if (pResult.getEntity() instanceof LivingEntity livingEntity) {
            livingEntity.hurt(this.damageSources().thrown(this, this.getOwner()), Config.COMMON.mauviteClubDamage.get());
            livingEntity.knockback(Config.COMMON.mauviteClubKnocbackMultiplier.get(), -Mth.sin(getYRot() * Mth.DEG_TO_RAD), -Mth.cos(getYRot() * Mth.DEG_TO_RAD));
            spawnParticles(livingEntity, livingEntity.level());
            if (Config.COMMON.mauviteClubEffectDuration.get() > 0) {
                livingEntity.addEffect(new MobEffectInstance(OEffects.STUNNING.get(), Config.COMMON.mauviteClubEffectDuration.get(), 0, true, true));
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult pResult) {
        super.onHitBlock(pResult);
        if (dropsOnBlockHit) {
            ItemEntity itemEntity = new ItemEntity(level(), getX(), getY(), getZ(), new ItemStack(ModItems.THROWING_CLUB.get()));
            itemEntity.setPickUpDelay(10);
            level().addFreshEntity(itemEntity);
        }
    }

    @Override
    protected void onHit(HitResult pResult) {
        super.onHit(pResult);
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }
}
