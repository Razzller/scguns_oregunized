package net.razetka.scguns_oregunized.common.entity.mobs.bomber;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.razetka.scguns_oregunized.client.ModModelLayers;
import net.razetka.scguns_oregunized.common.entity.mobs.zLayers.BomberEyesLayer;
import net.razetka.scguns_oregunized.common.entity.mobs.zLayers.BrazenBullEyesLayer;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

@OnlyIn(Dist.CLIENT)
public class BomberRenderer extends MobRenderer<BomberEntity, BomberModel<BomberEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(MOD_ID, "textures/entity/bomber.png");

    public BomberRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new BomberModel<>(pContext.bakeLayer(ModModelLayers.BOMBER_LAYER)), 0.5f);
        this.addLayer(new BomberEyesLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(BomberEntity pEntity) {
        return TEXTURE;
    }
}
