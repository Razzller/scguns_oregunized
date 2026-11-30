package net.razetka.scguns_oregunized.common.entity.mobs.firebug;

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
public class FirebugRenderer extends MobRenderer<FirebugEntity, FirebugModel<FirebugEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(MOD_ID, "textures/entity/firebug.png");

    public FirebugRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new FirebugModel<FirebugEntity>(pContext.bakeLayer(ModModelLayers.INCINERATOR_LAYER)), 0.5f);
    }

    @Override
    public ResourceLocation getTextureLocation(FirebugEntity pEntity) {
        return TEXTURE;
    }

    @Override
    public void render(FirebugEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        pPoseStack.pushPose();
        pPoseStack.scale(1.0F, 1.0F, 1.0F);
        super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
        pPoseStack.popPose();
    }
}
