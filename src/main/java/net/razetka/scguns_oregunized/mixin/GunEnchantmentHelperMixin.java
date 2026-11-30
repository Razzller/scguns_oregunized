package net.razetka.scguns_oregunized.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.razetka.scguns_oregunized.init.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import top.ribs.scguns.cache.HotBarrelCache;
import top.ribs.scguns.util.GunEnchantmentHelper;

@Mixin(GunEnchantmentHelper.class)
public class GunEnchantmentHelperMixin {
    @WrapMethod(method = "getRecoilModifier(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)F", remap = false)
    private static float scguns_oregunized$getRecoilModifier(Player player, ItemStack weapon, Operation<Float> original) {
        float recoil = original.call(player, weapon);

        if (weapon.is(ModItems.HELEPOLIS.get())) {
            CompoundTag tag = weapon.getOrCreateTag();
            int sustainedFire = tag.getInt("SustainedFire");


            return recoil - (float) sustainedFire / 20;
        }
        return recoil;
    }

    @WrapMethod(method = "getHotBarrelRecoil", remap = false)
    private static float getHotBarrelRecoil(Player player, ItemStack weapon, float baseRecoil, Operation<Float> original) {
        if (weapon.is(ModItems.HELEPOLIS.get())) {
            return baseRecoil;
        }
        else {
            return original.call(player, weapon, baseRecoil);
        }
    }
}
