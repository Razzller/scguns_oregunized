package net.razetka.scguns_oregunized.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class ExposureEffect extends MobEffect {
    public ExposureEffect(MobEffectCategory pCategory, int pColor) {
        super(pCategory, pColor);
        this.addAttributeModifier(Attributes.ARMOR, "d8d6b257-820d-4268-9994-c70f0e9feb1f", -6, AttributeModifier.Operation.ADDITION);
        this.addAttributeModifier(Attributes.ARMOR_TOUGHNESS, "d8d6b257-820d-4268-9994-c70f0e9feb1f", -4, AttributeModifier.Operation.ADDITION);
    }
}
