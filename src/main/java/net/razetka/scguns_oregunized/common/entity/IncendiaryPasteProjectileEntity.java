package net.razetka.scguns_oregunized.common.entity;

import galena.oreganized.index.OParticleTypes;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import top.ribs.scguns.Config;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.entity.projectile.ProjectileEntity;
import top.ribs.scguns.init.ModDamageTypes;
import top.ribs.scguns.init.ModTags;
import top.ribs.scguns.item.GunItem;
import top.ribs.scguns.network.PacketHandler;
import top.ribs.scguns.network.message.S2CMessageBlood;
import top.ribs.scguns.network.message.S2CMessageProjectileHitEntity;
import top.ribs.scguns.util.GunEnchantmentHelper;

import java.util.List;

public class IncendiaryPasteProjectileEntity extends ProjectileEntity {
    private static final float SPLASH_DAMAGE_RADIUS = 3.0F;
    private static final int FIRE_DURATION = 8;

    public IncendiaryPasteProjectileEntity(EntityType<? extends Entity> entityType, Level worldIn) {
        super(entityType, worldIn);
    }

    public IncendiaryPasteProjectileEntity(EntityType<? extends Entity> entityType, Level worldIn, LivingEntity shooter, ItemStack weapon, GunItem item, Gun modifiedGun) {
        super(entityType, worldIn, shooter, weapon, item, modifiedGun);
    }

    @Override
    protected void onProjectileTick() {
        if (this.level().isClientSide()) {
            if (this.tickCount % 2 == 0) {
                this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            }
            if (this.tickCount % 3 == 0) {
                this.level().addParticle(ParticleTypes.LAVA, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            }
        }
    }


    protected void onHitEntity(Entity entity, Vec3 hitVec, Vec3 startVec, Vec3 endVec, boolean headshot) {
        float damage = this.getDamage();
        float newDamage = this.getCriticalDamage(this.getWeapon(), this.random, damage);
        boolean critical = damage != newDamage;
        damage = newDamage * this.advantageMultiplier(entity);
        boolean wasAlive = entity instanceof LivingEntity && entity.isAlive();
        LivingEntity var11 = this.shooter;
        if (var11 instanceof Player player) {
            damage = GunEnchantmentHelper.getWaterProofDamage(this.getWeapon(), player, damage);
        }

        if (headshot) {
            damage = (float)((double)damage * (Double)Config.COMMON.gameplay.headShotDamageMultiplier.get());
        }

        if (entity instanceof LivingEntity livingTarget) {
            damage = GunEnchantmentHelper.getPuncturingDamageReduction(this.getWeapon(), livingTarget, damage);
            damage = this.applyProjectileProtection(livingTarget, damage);
            damage = this.calculateArmorBypassDamage(livingTarget, damage);
        }

        DamageSource source = ModDamageTypes.Sources.projectile(this.level().registryAccess(), this, this.getShooter());
        boolean blocked = ProjectileEntity.ProjectileHelper.handleShieldHit(entity, this, damage);
        if (!blocked && (!entity.getType().is(ModTags.Entities.GHOST) || this.getProjectile().getAdvantage().equals(ModTags.Entities.UNDEAD.location()))) {
            if (damage > 0.0F) {
                entity.hurt(source, damage);
                createFieryExplosion(hitVec, damage);
            }

            if (entity instanceof LivingEntity livingEntity) {
                ResourceLocation effectLocation = this.projectile.getImpactEffect();
                if (effectLocation != null) {
                    float effectChance = this.projectile.getImpactEffectChance();
                    if (this.random.nextFloat() < effectChance) {
                        MobEffect effect = (MobEffect) ForgeRegistries.MOB_EFFECTS.getValue(effectLocation);
                        if (effect != null) {
                            livingEntity.addEffect(new MobEffectInstance(effect, this.projectile.getImpactEffectDuration(), this.projectile.getImpactEffectAmplifier()));
                        }
                    }
                }
            }
        }

        if (entity instanceof LivingEntity) {
            GunEnchantmentHelper.applyElementalPopEffect(this.getWeapon(), (LivingEntity)entity);
        }

        if (this.shooter instanceof Player) {
            int hitType = critical ? 2 : (headshot ? 1 : 0);
            PacketHandler.getPlayChannel().sendToPlayer(() -> (ServerPlayer)this.shooter, new S2CMessageProjectileHitEntity(hitVec.x, hitVec.y, hitVec.z, hitType, entity instanceof Player));
        }

        PacketHandler.getPlayChannel().sendToTracking(() -> entity, new S2CMessageBlood(hitVec.x, hitVec.y, hitVec.z, entity.getType()));
    }


    @Override
    protected void onHitBlock(BlockState state, BlockPos pos, Direction face, double x, double y, double z) {
        super.onHitBlock(state, pos, face, x, y, z);

        Vec3 center = new Vec3(x, y, z);
        createFieryExplosion(center, this.getDamage() * 0.6f);
    }

    @Override
    protected void onExpired() {
        super.onExpired();

        Vec3 center = new Vec3(this.getX(), this.getY(), this.getZ());
        createFieryExplosion(center, this.getDamage() * 0.6f);
    }

    private void createFieryExplosion(Vec3 center, float baseSplashDamage) {
        if (!this.level().isClientSide()) {

            ((ServerLevel)this.level()).sendParticles(ParticleTypes.FLAME,
                    this.getX(), this.getY(0.05D) , this.getZ(), 10, 0.0D, 0.0D, 0.0D, 0.3f);
            ((ServerLevel)this.level()).sendParticles(ParticleTypes.LAVA,
                    this.getX(), this.getY(0.05D) , this.getZ(), 10, 0.0D, 0.0D, 0.0D, 1.0f);


            List<LivingEntity> nearbyEntities = this.level().getEntitiesOfClass(LivingEntity.class, new AABB(center.x - SPLASH_DAMAGE_RADIUS, center.y - SPLASH_DAMAGE_RADIUS, center.z - SPLASH_DAMAGE_RADIUS, center.x + SPLASH_DAMAGE_RADIUS, center.y + SPLASH_DAMAGE_RADIUS, center.z + SPLASH_DAMAGE_RADIUS));
            DamageSource splashSource = ModDamageTypes.Sources.projectile(this.level().registryAccess(), this, this.getShooter());

            for(LivingEntity target : nearbyEntities) {
                double distance = target.position().distanceTo(center);
                if (!(distance > SPLASH_DAMAGE_RADIUS)) {
                    float distanceRatio = (float)(distance / SPLASH_DAMAGE_RADIUS);
                    float damageMultiplier = 1.0F - distanceRatio * 0.3F;
                    float splashDamage = baseSplashDamage * damageMultiplier;
                    if (target == this.getShooter()) return;


                    if (splashDamage > 0.5F) {
                        target.hurt(splashSource, splashDamage);
                        this.applyEffect(target, damageMultiplier, false);
                        target.setSecondsOnFire(FIRE_DURATION);
                    }
                }
            }
        }
    }


    private void applyEffect(LivingEntity target, float powerMultiplier, boolean headshot) {
        ResourceLocation effectLocation = this.getProjectile().getImpactEffect();
        if (effectLocation != null) {
            float effectChance = this.getProjectile().getImpactEffectChance() * powerMultiplier;
            if (headshot) {
                effectChance = Math.min(1.0F, effectChance * 1.25F);
            }

            if (this.random.nextFloat() < effectChance) {
                MobEffect effect = (MobEffect)ForgeRegistries.MOB_EFFECTS.getValue(effectLocation);
                if (effect != null) {
                    int duration = this.getProjectile().getImpactEffectDuration();
                    if (headshot) {
                        duration = (int)((float)duration * 1.5F);
                    }

                    duration = (int)((float)duration * powerMultiplier);
                    target.addEffect(new MobEffectInstance(effect, duration, this.getProjectile().getImpactEffectAmplifier()));
                }
            }
        }

    }
}
