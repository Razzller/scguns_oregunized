package net.razetka.scguns_oregunized.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import galena.oreganized.content.entity.LeadBoltEntity;
import galena.oreganized.index.OEntityTypes;
import galena.oreganized.index.OItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import net.razetka.scguns_oregunized.common.entity.IncendiaryRoundProjectileEntity;
import net.razetka.scguns_oregunized.common.entity.RedstoneProjectileEntity;
import net.razetka.scguns_oregunized.init.ModEntities;
import net.razetka.scguns_oregunized.init.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.common.ProjectileManager;
import top.ribs.scguns.common.network.ServerPlayHandler;
import top.ribs.scguns.entity.projectile.ProjectileEntity;
import top.ribs.scguns.interfaces.IProjectileFactory;
import top.ribs.scguns.item.GunItem;
import net.minecraft.world.entity.projectile.Arrow;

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


        } else if (heldItem.is(ModItems.NEODYMATH.get())) {
            CompoundTag tag = heldItem.getOrCreateTag();
            int currentAmmo = tag.getInt("AmmoCount");

            int volley = modifiedGun.getProjectile().getProjectileAmount();

            for (int i = 0; i < volley; ++i) {
                if (!player.isCreative() && !tag.getBoolean("IgnoreAmmo")) {
                    tag.putInt("AmmoCount", Math.max(0, currentAmmo - (volley - 1)));
                }
                IProjectileFactory factory = ProjectileManager.getInstance().getFactory(ForgeRegistries.ITEMS.getKey(ModItems.NEODYMATH_ROUND.get()));
                ProjectileEntity projectile = factory.create(world, player, heldItem, item, modifiedGun);
                projectile.setWeapon(heldItem);
                float currentDamage = modifiedGun.getProjectile().getDamage();
                projectile.setAdditionalDamage(currentDamage * volley - currentDamage);
                world.addFreshEntity(projectile);
                projectile.tick();
            }
        }
        else {
            original.call(world, player, heldItem, item, modifiedGun);
        }
    }
}


