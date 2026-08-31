package net.razetka.scguns_oregunized.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.Config;
import net.razetka.scguns_oregunized.init.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ribs.scguns.client.handler.MeleeAttackHandler;
import top.ribs.scguns.item.GunItem;

import java.util.Comparator;

@Mixin(MeleeAttackHandler.class)
public class MeleeAttackHandlerMixin {
    @Unique
    private static LivingEntity scguns_oregunized$raycastForMeleeAttack(Player player, ItemStack heldItem) {
        GunItem gun = (GunItem) heldItem.getItem();
        float reach = gun.getModifiedGun(heldItem).getGeneral().getMeleeReach();

        Vec3 startVector = player.getEyePosition(1.0F);
        Vec3 lookVec = player.getLookAngle();
        Vec3 endVector = startVector.add(lookVec.scale(reach));
        AABB boundingBox = new AABB(startVector, endVector);

        return player.level().getEntitiesOfClass(LivingEntity.class, boundingBox, entity -> entity != player && entity.isAlive()).stream().min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
    }

    @Unique
    private static HitResult scguns_oregunized$rayTraceBlocks(Player player, ItemStack heldItem) {
        GunItem gunItem = (GunItem)heldItem.getItem();
        float reach = gunItem.getModifiedGun(heldItem).getGeneral().getMeleeReach();

        Vec3 eyePosition = player.getEyePosition(1.0F);
        Vec3 lookVector = player.getLookAngle();
        Vec3 reachVector = eyePosition.add(lookVector.scale(reach));
        return player.level().clip(new ClipContext(
                eyePosition,
                reachVector,
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE,
                player
        ));
    }

    @Inject(method = "performMeleeAttack", at = @At("HEAD"), remap = false)
    private static void scguns_oregunized$performMeleeAttack(ServerPlayer player, CallbackInfo ci) {
        ItemStack heldItem = player.getMainHandItem();
        if (!(heldItem.getItem() instanceof GunItem)) {return;}

        LivingEntity raycastTarget = scguns_oregunized$raycastForMeleeAttack(player, heldItem);
        if (heldItem.is(ModItems.ATLATL.get())) {
            if  (raycastTarget != null) {
                raycastTarget.knockback(3.0f, Mth.sin(player.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(player.getYRot() * Mth.DEG_TO_RAD));
            }
            else {
                HitResult hitResult = scguns_oregunized$rayTraceBlocks(player, heldItem);
                if (hitResult.getType() == HitResult.Type.BLOCK) {
                    Vec3 knockbackDirection = player.getLookAngle().scale(-0.75 * Config.COMMON.atlatlMeleePushForce.get());
                    player.push(knockbackDirection.x, knockbackDirection.y / 1.8, knockbackDirection.z);
                    player.hurtMarked = true;
                }
            }
        } else if (heldItem.is(ModItems.SABRETUSK.get())) {
            if (player.isFallFlying()) return; // Prevent infinite flying with elytra
            Vec3 knockbackDirection = player.getLookAngle().scale(0.5 * Config.COMMON.sabretuskMeleePushForce.get());
            player.push(knockbackDirection.x, knockbackDirection.y / 1.35, knockbackDirection.z);
            player.hurtMarked = true;
        }
    }
}
