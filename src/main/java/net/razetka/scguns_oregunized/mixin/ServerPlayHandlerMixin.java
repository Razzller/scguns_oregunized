package net.razetka.scguns_oregunized.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mrcrayfish.framework.api.network.LevelLocation;
import galena.oreganized.content.entity.LeadBoltEntity;
import galena.oreganized.content.entity.ShrapnelBomb;
import galena.oreganized.index.OBlocks;
import galena.oreganized.index.OEntityTypes;
import galena.oreganized.index.OItems;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import net.razetka.scguns_oregunized.init.ModItems;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import top.ribs.scguns.Config;
import top.ribs.scguns.cache.HotBarrelCache;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.common.ProjectileManager;
import top.ribs.scguns.common.network.ServerPlayHandler;
import top.ribs.scguns.entity.projectile.ProjectileEntity;
import top.ribs.scguns.init.ModEnchantments;
import top.ribs.scguns.interfaces.IProjectileFactory;
import top.ribs.scguns.item.GunItem;
import net.minecraft.world.entity.projectile.Arrow;
import top.ribs.scguns.network.PacketHandler;
import top.ribs.scguns.network.message.S2CMessageBulletTrail;
import top.ribs.scguns.util.GunEnchantmentHelper;

/**
 * Author: Atoba Azul
 */


@Mixin(ServerPlayHandler.class)
public abstract class ServerPlayHandlerMixin {

    @WrapMethod(method = "fireProjectiles", remap = false)
    private static void scguns_oregunized$fireProjectiles(Level world, ServerPlayer player, ItemStack heldItem, GunItem item, Gun modifiedGun, Operation<Void> original) {
        if (modifiedGun.getProjectile().getItem() == OItems.LEAD_BOLT.get()) {

            LeadBoltEntity arrow = new LeadBoltEntity(OEntityTypes.LEAD_BOLT.get(), world, player);

            float speed = (float) modifiedGun.getProjectile().getSpeed() * 0.35f;
            float pitch = player.getXRot();
            float yaw = player.getYRot();
            float f = -Mth.sin(yaw * ((float) Math.PI / 180F)) * Mth.cos(pitch * ((float) Math.PI / 180F));
            float f1 = -Mth.sin(pitch * ((float) Math.PI / 180F));
            float f2 = Mth.cos(yaw * ((float) Math.PI / 180F)) * Mth.cos(pitch * ((float) Math.PI / 180F));

            Vec3 motion = new Vec3(f, f1, f2);
            Vec3 spawnPos = player.getEyePosition().add(motion.x * 0.5, -0.1, motion.z * 0.5);
            arrow.setPos(spawnPos);
            arrow.setDeltaMovement(motion.x * speed, motion.y * speed, motion.z * speed);

            float horizontalDistance = Mth.sqrt((float) (motion.x * motion.x + motion.z * motion.z));
            arrow.setYRot((float) (Mth.atan2(motion.x, motion.z) * (180F / Math.PI)));
            arrow.setXRot((float) (Mth.atan2(motion.y, horizontalDistance) * (180F / Math.PI)));
            arrow.yRotO = arrow.getYRot();
            arrow.xRotO = arrow.getXRot();

            //arrow.setBaseDamage(modifiedGun.getProjectile().getDamage() * 0.1);  Base damage value is hard coded

            arrow.pickup = Arrow.Pickup.ALLOWED;

            world.addFreshEntity(arrow);


        } else if (modifiedGun.getProjectile().getItem() == Blocks.TNT.asItem()) {
            float chargeProgress = player.getPersistentData().getFloat("ChargeProgress");

            PrimedTnt tnt = new PrimedTnt(world, 0, 0, 0, player);

            tnt.setFuse((int) (60 - chargeProgress * 40)); // Fuse goes to 20 ticks on max charge

            float speed = (float) modifiedGun.getProjectile().getSpeed() * chargeProgress * 0.8f + 0.5f;
            float pitch = player.getXRot();
            float yaw = player.getYRot();
            float f = -Mth.sin(yaw * ((float) Math.PI / 180F)) * Mth.cos(pitch * ((float) Math.PI / 180F));
            float f1 = -Mth.sin(pitch * ((float) Math.PI / 180F));
            float f2 = Mth.cos(yaw * ((float) Math.PI / 180F)) * Mth.cos(pitch * ((float) Math.PI / 180F));

            Vec3 motion = new Vec3(f, f1, f2);
            Vec3 spawnPos = player.getEyePosition().add(motion.x * 0.5, -0.1, motion.z * 0.5);
            tnt.setPos(spawnPos);
            tnt.setDeltaMovement(motion.x * speed, motion.y * speed, motion.z * speed);

            float horizontalDistance = Mth.sqrt((float) (motion.x * motion.x + motion.z * motion.z));
            tnt.setYRot((float) (Mth.atan2(motion.x, motion.z) * (180F / Math.PI)));
            tnt.setXRot((float) (Mth.atan2(motion.y, horizontalDistance) * (180F / Math.PI)));
            tnt.yRotO = tnt.getYRot();
            tnt.xRotO = tnt.getXRot();

            world.addFreshEntity(tnt);

        }
        else if (modifiedGun.getProjectile().getItem() == OBlocks.SHRAPNEL_BOMB.get().asItem()) {
            float chargeProgress = player.getPersistentData().getFloat("ChargeProgress");

            ShrapnelBomb tnt = new ShrapnelBomb(world, 0, 0, 0, player);

            tnt.setFuse((int) (60 - chargeProgress * 40)); // Fuse goes to 20 ticks on max charge

            float speed = (float) modifiedGun.getProjectile().getSpeed() * chargeProgress * 0.8f + 0.5f;
            float pitch = player.getXRot();
            float yaw = player.getYRot();
            float f = -Mth.sin(yaw * ((float) Math.PI / 180F)) * Mth.cos(pitch * ((float) Math.PI / 180F));
            float f1 = -Mth.sin(pitch * ((float) Math.PI / 180F));
            float f2 = Mth.cos(yaw * ((float) Math.PI / 180F)) * Mth.cos(pitch * ((float) Math.PI / 180F));

            Vec3 motion = new Vec3(f, f1, f2);
            Vec3 spawnPos = player.getEyePosition().add(motion.x * 0.5, -0.1, motion.z * 0.5);
            tnt.setPos(spawnPos);
            tnt.setDeltaMovement(motion.x * speed, motion.y * speed, motion.z * speed);

            float horizontalDistance = Mth.sqrt((float) (motion.x * motion.x + motion.z * motion.z));
            tnt.setYRot((float) (Mth.atan2(motion.x, motion.z) * (180F / Math.PI)));
            tnt.setXRot((float) (Mth.atan2(motion.y, horizontalDistance) * (180F / Math.PI)));
            tnt.yRotO = tnt.getYRot();
            tnt.xRotO = tnt.getXRot();

            world.addFreshEntity(tnt);
    }
        if (heldItem.is(ModItems.NEODYMATH.get())) {
            int volley = 1;
            if (EnchantmentHelper.getEnchantmentLevel(ModEnchantments.TRIGGER_FINGER.get(), player) >= 2) volley += 1;
            if (HotBarrelCache.hasHotBarrelEnchantment(heldItem) && HotBarrelCache.getSmoothHotBarrelPercentage(player, heldItem) > 0.99f) volley += 1;

            Gun.Projectile projectileProps = modifiedGun.getProjectile(heldItem);

            CompoundTag tag = heldItem.getOrCreateTag();
            int currentAmmo = player.isCreative() ? modifiedGun.getReloads().getMaxAmmo() : tag.getInt("AmmoCount");
            volley = Math.min(volley, currentAmmo);

            ProjectileEntity[] spawnedProjectiles = new ProjectileEntity[volley];

            for (int i = 0; i < volley; ++i) {

                IProjectileFactory factory = ProjectileManager.getInstance().getFactory(ModItems.NEODYMATH_ROUND.getId());
                ProjectileEntity projectileEntity = factory.create(world, player, heldItem, item, modifiedGun);
                projectileEntity.setWeapon(heldItem);
                projectileEntity.setAdditionalDamage(Gun.getAdditionalDamage(heldItem));
                world.addFreshEntity(projectileEntity);
                spawnedProjectiles[i] = projectileEntity;
                projectileEntity.tick();

            }

            if (!projectileProps.shouldHideProjectile()) {
                scguns_oregunized$sendProjectileTrail(player, spawnedProjectiles, projectileProps, false);
            }
        } else if (heldItem.is(ModItems.HELEPOLIS.get())) {
            Gun.Projectile projectileProps = modifiedGun.getProjectile(heldItem);

            CompoundTag tag = heldItem.getOrCreateTag();
            int currentAmmo = tag.getInt("AmmoCount");
            int sustainedFire = tag.getInt("SustainedFire");

            if (!player.isCreative() && !tag.getBoolean("IgnoreAmmo")) {
                tag.putInt("AmmoCount", Math.max(0, currentAmmo - 1));
            }
            tag.putInt("SustainedFire", Math.min(18, sustainedFire + 2));

            IProjectileFactory factory = ProjectileManager.getInstance().getFactory(ForgeRegistries.ITEMS.getKey(projectileProps.getItem()));
            ProjectileEntity projectile = factory.create(world, player, heldItem, item, modifiedGun);
            projectile.setWeapon(heldItem);
            world.addFreshEntity(projectile);
            projectile.tick();
        } else {
            original.call(world, player, heldItem, item, modifiedGun);
        }
    }

    @WrapMethod(method = "consumeAmmo", remap = false)
    private static void scguns_oregunized$consumeAmmo(ServerPlayer player, @NotNull ItemStack heldItem, Operation<Void> original) {
        if (heldItem.is(ModItems.NEODYMATH.get()) && heldItem.getItem() instanceof GunItem gunItem) {
            int volley = 1;
            if (EnchantmentHelper.getEnchantmentLevel(ModEnchantments.TRIGGER_FINGER.get(), player) >= 2) volley += 1;
            if (HotBarrelCache.hasHotBarrelEnchantment(heldItem) && HotBarrelCache.getSmoothHotBarrelPercentage(player, heldItem) > 0.99f) volley += 1;

            CompoundTag tag = heldItem.getOrCreateTag();
            int currentAmmo = tag.getInt("AmmoCount");
            volley = Math.min(volley, currentAmmo);
            if (!player.isCreative()) {
                if (!tag.getBoolean("IgnoreAmmo")) {
                    int level = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.RECLAIMED.get(), heldItem);
                    for (int i = 0; i < volley; i++) {
                        if (level == 0 || player.level().random.nextInt(4 - Mth.clamp(level, 1, 2)) != 0) {
                            currentAmmo = tag.getInt("AmmoCount");
                            tag.putInt("AmmoCount", Math.max(0, currentAmmo - 1));
                        }
                    }
                }
            }
        }
        else {
            original.call(player, heldItem);
        }
    }

    @Unique
    private static void scguns_oregunized$sendProjectileTrail(ServerPlayer player, ProjectileEntity[] projectiles, Gun.Projectile projectileProps, boolean b) {
        if (projectileProps.shouldHideTrail()) {
            return;
        }

        double spawnX = player.getX();
        double spawnY = player.getY() + 1.0;
        double spawnZ = player.getZ();
        double radius = Config.COMMON.network.projectileTrackingRange.get();
        ParticleOptions data = GunEnchantmentHelper.getParticle(player.getMainHandItem());

        S2CMessageBulletTrail messageBulletTrail = new S2CMessageBulletTrail(projectiles, projectileProps, player.getId(), data, true);

        PacketHandler.getPlayChannel().sendToNearbyPlayers(() -> LevelLocation.create(player.level(), spawnX, spawnY, spawnZ, radius), messageBulletTrail);
    }
}


