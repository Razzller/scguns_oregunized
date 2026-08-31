package net.razetka.scguns_oregunized.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.razetka.scguns_oregunized.init.ModEffects;
import net.razetka.scguns_oregunized.init.ModParticleTypes;

public class ElectrocutedEffect extends MobEffect {
    public ElectrocutedEffect(MobEffectCategory pCategory, int pColor) {
        super(pCategory, pColor);
        this.addAttributeModifier(Attributes.ARMOR, "d8d6b257-820d-4268-9994-c70f0e9feb1f", -4, AttributeModifier.Operation.ADDITION);
        this.addAttributeModifier(Attributes.ARMOR_TOUGHNESS, "d8d6b257-820d-4268-9994-c70f0e9feb1f", -1, AttributeModifier.Operation.ADDITION);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, "d8d6b257-820d-4268-9994-c70f0e9feb1f", -0.2F, AttributeModifier.Operation.MULTIPLY_TOTAL);

    }

    @Override
    public boolean isDurationEffectTick(int pDuration, int pAmplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity livingEntity, int amplifier) {
        int particleCount = 3;
        if (livingEntity.tickCount % 40 == 0) {
            if (!livingEntity.level().isClientSide()) {
                livingEntity.hurt(livingEntity.damageSources().lightningBolt(), 2.0F * amplifier);
            } else {
                for (int i = 0; i < particleCount; i++) {
                    livingEntity.level().addParticle(ModParticleTypes.ELECTRICITY_PARTICLE.get(),
                            livingEntity.getRandomX(1), livingEntity.getRandomY(), livingEntity.getRandomZ(1),
                            0, 0, 0);
                }
            }
        }

        if (livingEntity.isInWater() && !livingEntity.level().isClientSide()) {
            livingEntity.level().explode(null, livingEntity.getX(), livingEntity.getEyeY(), livingEntity.getZ(), (livingEntity.getEffect(ModEffects.ELECTROCUTED.get()).getAmplifier() + 1) / 2, Level.ExplosionInteraction.NONE);
            livingEntity.removeEffect(ModEffects.ELECTROCUTED.get());
        }
    }
}
