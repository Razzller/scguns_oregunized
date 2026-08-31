package net.razetka.scguns_oregunized.common.entity.mobs.incinerator;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.razetka.scguns_oregunized.client.ModModelLayers;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

@OnlyIn(Dist.CLIENT)
public class IncineratorRenderer extends MobRenderer<IncineratorEntity, IncineratorModel<IncineratorEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(MOD_ID, "textures/entity/incinerator.png");

    public IncineratorRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new IncineratorModel<IncineratorEntity>(pContext.bakeLayer(ModModelLayers.INCINERATOR_LAYER)), 0.5f);
    }

    @Override
    public ResourceLocation getTextureLocation(IncineratorEntity pEntity) {
        return TEXTURE;
    }

    @Override
    public void render(IncineratorEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        pPoseStack.pushPose();
        pPoseStack.scale(1.0F, 1.0F, 1.0F);
        super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
        pPoseStack.popPose();
    }
}
