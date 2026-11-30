package net.razetka.scguns_oregunized.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.razetka.scguns_oregunized.Config;
import software.bernie.geckolib.cache.object.GeoBone;
import top.ribs.scguns.client.render.gun.animated.AnimatedGunRenderer;
import top.ribs.scguns.item.animated.AnimatedGunItem;

public class ElectrumGunRenderer extends AnimatedGunRenderer {
    private ItemStack currentRenderStack;

    public ElectrumGunRenderer(ResourceLocation path) {
        super(path);
    }

    private void handleWingBoneVisibility(GeoBone bone) {
        if (this.currentRenderStack != null && (bone.getName().matches("left_wing") || bone.getName().matches("right_wing"))) {
            float scale = Config.CLIENT.renderElectrumWings.get() ? 1 : 0;
            bone.updateScale(scale, scale, scale);
        }
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext transformType, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        super.renderByItem(stack, transformType, poseStack, bufferSource, packedLight, packedOverlay);
        this.currentRenderStack = stack;
    }

    @Override
    public void renderRecursively(PoseStack poseStack, AnimatedGunItem animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
        handleWingBoneVisibility(bone);
    }
}
