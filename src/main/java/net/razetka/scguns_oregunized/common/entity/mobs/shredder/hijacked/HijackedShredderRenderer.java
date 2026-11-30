package net.razetka.scguns_oregunized.common.entity.mobs.shredder.hijacked;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.razetka.scguns_oregunized.client.ModModelLayers;
import net.razetka.scguns_oregunized.common.entity.mobs.shredder.ShredderModel;
import net.razetka.scguns_oregunized.common.entity.mobs.zLayers.HijackedShredderEyesLayer;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

@OnlyIn(Dist.CLIENT)
public class HijackedShredderRenderer extends MobRenderer<HijackedShredderEntity, ShredderModel<HijackedShredderEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(MOD_ID, "textures/entity/hijacked_shredder.png");

    public HijackedShredderRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ShredderModel<>(pContext.bakeLayer(ModModelLayers.SHREDDER_LAYER)), 0.3f);
        this.addLayer(new HijackedShredderEyesLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(HijackedShredderEntity pEntity) {
        return TEXTURE;
    }
}
