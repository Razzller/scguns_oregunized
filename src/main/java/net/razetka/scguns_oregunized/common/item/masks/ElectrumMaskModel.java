package net.razetka.scguns_oregunized.common.item.masks;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import top.ribs.scguns.Reference;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

public class ElectrumMaskModel extends GeoModel<ElectrumMaskArmorItem> {
    @Override
    public ResourceLocation getModelResource(ElectrumMaskArmorItem electrumMaskArmorItem) {
        return new ResourceLocation(MOD_ID, "geo/electrum_mask.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ElectrumMaskArmorItem animatable) {
        return new ResourceLocation(MOD_ID, "textures/armor/electrum_mask.png");
    }

    @Override
    public ResourceLocation getAnimationResource(ElectrumMaskArmorItem electrumMaskArmorItem) {
        return new ResourceLocation(MOD_ID, "animations/electrum_mask.animation.json");
    }
}
