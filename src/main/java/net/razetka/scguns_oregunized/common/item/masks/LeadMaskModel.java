package net.razetka.scguns_oregunized.common.item.masks;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

public class LeadMaskModel extends GeoModel<LeadMaskArmorItem> {
    @Override
    public ResourceLocation getModelResource(LeadMaskArmorItem mauviteMaskArmorItem) {
        return new ResourceLocation(MOD_ID, "geo/lead_mask.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(LeadMaskArmorItem animatable) {
        return new ResourceLocation(MOD_ID, "textures/armor/lead_mask.png");
    }

    @Override
    public ResourceLocation getAnimationResource(LeadMaskArmorItem mauviteMaskArmorItem) {
        return new ResourceLocation(MOD_ID, "animations/lead_mask.animation.json");
    }
}
