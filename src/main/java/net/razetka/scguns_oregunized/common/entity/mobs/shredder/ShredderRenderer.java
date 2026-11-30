package net.razetka.scguns_oregunized.common.entity.mobs.shredder;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.razetka.scguns_oregunized.client.ModModelLayers;
import net.razetka.scguns_oregunized.common.entity.mobs.zLayers.ManadelEyesLayer;
import net.razetka.scguns_oregunized.common.entity.mobs.zLayers.ShredderEyesLayer;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

@OnlyIn(Dist.CLIENT)
public class ShredderRenderer extends MobRenderer<ShredderEntity, ShredderModel<ShredderEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(MOD_ID, "textures/entity/shredder.png");

    public ShredderRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new ShredderModel<>(pContext.bakeLayer(ModModelLayers.SHREDDER_LAYER)), 0.3f);
        this.addLayer(new ShredderEyesLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(ShredderEntity pEntity) {return TEXTURE;}
}
