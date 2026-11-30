package net.razetka.scguns_oregunized.common.entity.mobs.brazen_bull;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.razetka.scguns_oregunized.client.ModModelLayers;
import net.razetka.scguns_oregunized.common.entity.mobs.zLayers.BrazenBullEyesLayer;
import net.razetka.scguns_oregunized.common.entity.mobs.zLayers.ManadelEyesLayer;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

@OnlyIn(Dist.CLIENT)
public class BrazenBullRenderer extends MobRenderer<BrazenBullEntity, BrazenBullModel<BrazenBullEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(MOD_ID, "textures/entity/brazen_bull.png");

    public BrazenBullRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new BrazenBullModel<BrazenBullEntity>(pContext.bakeLayer(ModModelLayers.BRAZEN_BULL_LAYER)), 1.0f);
        this.addLayer(new BrazenBullEyesLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(BrazenBullEntity pEntity) {
        return TEXTURE;
    }

    @Override
    public void render(BrazenBullEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        pPoseStack.pushPose();
        pPoseStack.scale(1.0F, 1.0F, 1.0F);
        super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
        pPoseStack.popPose();
    }
}
