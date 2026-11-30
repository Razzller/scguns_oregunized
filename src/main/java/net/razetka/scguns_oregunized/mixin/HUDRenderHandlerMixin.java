package net.razetka.scguns_oregunized.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import galena.oreganized.Oreganized;
import galena.oreganized.content.item.DeviceItem;
import galena.oreganized.index.OBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;
import net.razetka.scguns_oregunized.init.ModItems;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationController;
import top.ribs.scguns.Config;
import top.ribs.scguns.client.handler.HUDRenderHandler;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.init.ModSyncedDataKeys;
import top.ribs.scguns.item.animated.AnimatedGunItem;
import top.ribs.scguns.util.GunModifierHelper;

@Mixin(HUDRenderHandler.class)
public class HUDRenderHandlerMixin {
    @Shadow
    private static ItemStack cachedGunStack;
    @Shadow
    private static TextureAtlasSprite cachedAmmoSprite;
    @Shadow
    private static Item cachedAmmoItem;



    @WrapMethod(method = "renderAmmoTypeTexture", remap = false)
    private static void renderAmmoTypeTexture(ItemStack ammoItemStack, int x, int y, GuiGraphics guiGraphics, Minecraft mc, Operation<Void> original) {
        if (cachedGunStack.is(ModItems.ONAGER.get())) {
            if (ammoItemStack.is(OBlocks.SHRAPNEL_BOMB.get().asItem())) {
                Item currentAmmoItem = OBlocks.SHRAPNEL_BOMB.get().asItem();

                RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
                int iconSize = 16;
                guiGraphics.blit(
                        new ResourceLocation("oreganized", "textures/block/shrapnel_bomb_side.png"),
                        x, y,
                        0, 0,
                        iconSize, iconSize,
                        16, 16
                );
            }
            else if (ammoItemStack.is(Blocks.TNT.asItem())) {
                RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
                int iconSize = 16;
                guiGraphics.blit(
                        new ResourceLocation("textures/block/tnt_side.png"),
                        x, y,
                        0, 0,
                        iconSize, iconSize,
                        16, 16
                );
            }
        }
        else {
            original.call(ammoItemStack, x, y, guiGraphics, mc);
        }
    }
}