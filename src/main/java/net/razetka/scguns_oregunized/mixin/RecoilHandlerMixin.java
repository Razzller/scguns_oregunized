package net.razetka.scguns_oregunized.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.razetka.scguns_oregunized.init.ModItems;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import top.ribs.scguns.client.handler.RecoilHandler;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.event.GunFireEvent;
import top.ribs.scguns.item.GunItem;
import top.ribs.scguns.util.ExoSuitRecoilHelper;
import top.ribs.scguns.util.GunEnchantmentHelper;
import top.ribs.scguns.util.GunModifierHelper;

import java.util.Random;

@Mixin(RecoilHandler.class)
public class RecoilHandlerMixin {
    @Shadow
    private float cameraRecoil;
    @Shadow
    private float progressCameraRecoil;
    @Shadow
    private float gunRecoilRandom;
    @Final
    @Shadow
    private Random random;


    @WrapMethod(method = "onGunFire", remap = false)
    public void onGunFire(GunFireEvent.Post event, Operation<Void> original) {
        if (event.getStack().getItem() == ModItems.HELEPOLIS.get()) {
            if(!event.isClient())
                return;

            ItemStack heldItem = event.getStack();
            GunItem gunItem = (GunItem) heldItem.getItem();
            Gun modifiedGun = gunItem.getModifiedGun(heldItem);

            if(Minecraft.getInstance().player == null) return;

            float baseRecoilAngle = modifiedGun.getProjectile().getRecoilAngle();
            float exoSuitModifiedRecoil = ExoSuitRecoilHelper.getModifiedRecoilAngle(Minecraft.getInstance().player, baseRecoilAngle);

            float recoilModifier = 1.0F - GunModifierHelper.getRecoilModifier(heldItem);
            if (Minecraft.getInstance().player != null) {
                float enchantmentMultiplier = GunEnchantmentHelper.getRecoilModifier(Minecraft.getInstance().player, heldItem);
                recoilModifier *= enchantmentMultiplier;
            }
            CompoundTag tag = heldItem.getOrCreateTag();
            int sustainedFire = tag.getInt("SustainedFire");

            recoilModifier -= (float) sustainedFire / 20;


            cameraRecoil = exoSuitModifiedRecoil * recoilModifier;
            progressCameraRecoil = 0F;
            gunRecoilRandom = random.nextFloat();
        }
        else {
            original.call(event);
        }
    }
}
