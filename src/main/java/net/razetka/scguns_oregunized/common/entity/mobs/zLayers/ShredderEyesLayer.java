package net.razetka.scguns_oregunized.common.entity.mobs.zLayers;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.razetka.scguns_oregunized.common.entity.mobs.shredder.ShredderEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.shredder.ShredderModel;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

public class ShredderEyesLayer<T extends ShredderEntity, M extends ShredderModel<T>> extends EyesLayer<T, M> {
    private static final RenderType EYE_TEXTURE = RenderType.eyes(new ResourceLocation(MOD_ID, "textures/entity/shredder_eyes.png"));

    public ShredderEyesLayer(RenderLayerParent<T, M> pRenderer) {
        super(pRenderer);
    }

    @Override
    public RenderType renderType() {
        return EYE_TEXTURE;
    }
}
