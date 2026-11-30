package net.razetka.scguns_oregunized.common.entity.mobs.zLayers;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.razetka.scguns_oregunized.common.entity.mobs.bomber.BomberEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.bomber.BomberModel;
import net.razetka.scguns_oregunized.common.entity.mobs.raven.RavenEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.raven.RavenModel;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

public class BomberEyesLayer<T extends BomberEntity, M extends BomberModel<T>> extends EyesLayer<T, M> {
    private static final RenderType EYE_TEXTURE = RenderType.eyes(new ResourceLocation(MOD_ID, "textures/entity/bomber_eyes.png"));

    public BomberEyesLayer(RenderLayerParent<T, M> pRenderer) {
        super(pRenderer);
    }

    @Override
    public RenderType renderType() {
        return EYE_TEXTURE;
    }
}
