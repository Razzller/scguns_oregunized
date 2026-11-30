package net.razetka.scguns_oregunized.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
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
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.init.ModEnchantments;
import top.ribs.scguns.item.GunItem;

import java.util.Comparator;
import java.util.List;

@Mixin(MeleeAttackHandler.class)
public abstract class MeleeAttackHandlerMixin {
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
        int lightFrameLevel = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.LIGHTWEIGHT.get(), player);

        LivingEntity raycastTarget = scguns_oregunized$raycastForMeleeAttack(player, heldItem);
        if (heldItem.is(ModItems.ONAGER.get())) {
            if (raycastTarget != null) {
                raycastTarget.knockback(2.5f, Mth.sin(player.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(player.getYRot() * Mth.DEG_TO_RAD));
            }
            else {
                HitResult hitResult = scguns_oregunized$rayTraceBlocks(player, heldItem);
                if (hitResult.getType() == HitResult.Type.BLOCK) {
                    float knockbackStrength = 0.9f;
                    if (lightFrameLevel > 0) knockbackStrength += ((float) lightFrameLevel / 5);
                    Vec3 knockbackDirection = player.getLookAngle().scale(-knockbackStrength * Config.COMMON.atlatlMeleePushForce.get());
                    player.push(knockbackDirection.x, knockbackDirection.y / 1.8, knockbackDirection.z);
                    player.hurtMarked = true;
                }
            }
        } else if (heldItem.is(ModItems.VULCANUS.get())) {
            if (raycastTarget != null) {
                raycastTarget.knockback(2.5f, -Mth.sin(player.getYRot() * Mth.DEG_TO_RAD), Mth.cos(player.getYRot() * Mth.DEG_TO_RAD));
            }
        } else if (heldItem.is(ModItems.SABRETUSK.get()) || heldItem.is(ModItems.CORVID.get())) {
            if (player.isFallFlying()) return; // Prevent infinite flying with elytra

            float knockbackStrength = 0.4f;
            if (lightFrameLevel > 0) knockbackStrength += ((float) lightFrameLevel / 7);

            Vec3 knockbackDirection = player.getLookAngle().scale(knockbackStrength * Config.COMMON.sabretuskMeleePushForce.get());
            player.push(knockbackDirection.x, knockbackDirection.y / 1.35, knockbackDirection.z);
            player.hurtMarked = true;
        } else if (heldItem.is(ModItems.HELEPOLIS.get())) {
            List<LivingEntity> targets = findTargetsInArea(player, 3.5);

            Gun modifiedGun = ((GunItem) heldItem.getItem()).getModifiedGun(heldItem);
            float baseDamage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
            float meleeDamage = modifiedGun.getGeneral().getMeleeDamage();

            DamageSource damageSource = player.serverLevel().damageSources().playerAttack(player);
            float attackDamage = baseDamage + meleeDamage;

            for (LivingEntity aoeTarget : targets) {
                if (aoeTarget.hurt(damageSource, attackDamage)) {
                    player.level().playSound(
                            null,
                            aoeTarget.getX(),
                            aoeTarget.getY(),
                            aoeTarget.getZ(),
                            SoundEvents.PLAYER_ATTACK_WEAK,
                            SoundSource.PLAYERS,
                            1.0F,
                            1.0F
                    );

                    applyEffects(player, aoeTarget, heldItem);
                }
            }
        }
    }

    @Unique
    private static void applyEffects(Player player, LivingEntity target, ItemStack stack) {
        int knockbackLevel = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.KNOCKBACK, stack);
        double configMultiplier = Config.COMMON.helepolisMeleePushForce.get();
        Vec3 direction = target.position().subtract(player.position()).normalize();
        target.knockback(0.75 * configMultiplier + (knockbackLevel), -direction.x(), -direction.z());

        int effectAmplifier = Config.COMMON.helepolisSlownessLevel.get() - 1;
        int effectDuration = Config.COMMON.helepolisSlownessDuration.get();

        if (effectDuration > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, effectDuration, effectAmplifier, true, true));
        }
    }

    @Unique
    private static List<LivingEntity> findTargetsInArea(Player player, double radius) {
        Vec3 position = player.position();
        AABB boundingBox = new AABB(position.subtract(radius, radius, radius), position.add(radius, radius, radius));

        return player.level().getEntitiesOfClass(LivingEntity.class, boundingBox, entity -> entity != player && entity.isAlive());
    }
}
