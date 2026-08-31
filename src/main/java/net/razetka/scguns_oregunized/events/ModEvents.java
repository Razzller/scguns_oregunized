package net.razetka.scguns_oregunized.events;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.razetka.scguns_oregunized.attributes.ModAttributes;
import net.razetka.scguns_oregunized.common.entity.mobs.archon.ArchonEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.arphilem.ArphilemEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.manadel.ManadelEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.zGoals.NearestTagAttackableTargetGoal;
import net.razetka.scguns_oregunized.init.ModEffects;
import net.razetka.scguns_oregunized.init.ModItems;
import net.razetka.scguns_oregunized.init.ModTags;
import top.ribs.scguns.entity.monster.AdjudicatorEntity;
import top.ribs.scguns.entity.monster.SubjugatorEntity;
import top.ribs.scguns.init.ModDamageTypes;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModEvents {

    @SubscribeEvent
    public static void LivingHurtEvent(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        DamageSource source = event.getSource();
        handleBulletDamageReduction(event, entity, source);
        handleVulnerabilityEffect(event, entity, source);
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof AdjudicatorEntity || event.getEntity() instanceof SubjugatorEntity) {
            Monster entity = (Monster) event.getEntity();

            entity.targetSelector.addGoal(3, new NearestTagAttackableTargetGoal(entity, LivingEntity.class, true, ModTags.Entities.STELLAR_ORDER_MOBS));
        }
    }


    private static void handleBulletDamageReduction(LivingHurtEvent event, LivingEntity entity, DamageSource source) {
        if (!(entity instanceof Player)) return;

        AttributeInstance attribute = entity.getAttribute(ModAttributes.BULLET_DAMAGE_REDUCTION.get());
        if (attribute != null && source.is(DamageTypeTags.IS_PROJECTILE) ||
                source.is(ModDamageTypes.BULLET)) { // Why the hell the BULLET isn't in IS_PROJECTILE damage type tag
            float newDamage = (float) (event.getAmount() - (event.getAmount() * attribute.getValue() ));
            event.setAmount(newDamage);
        }
    }

    private static void handleVulnerabilityEffect(LivingHurtEvent event, LivingEntity entity, DamageSource source) {
        if (entity.hasEffect(ModEffects.VULNERABILITY.get())) {
            float initialDamage = event.getAmount();
            float multiplier = entity.getEffect(ModEffects.VULNERABILITY.get()).getAmplifier() * 0.33f;
            event.setAmount(initialDamage + initialDamage * multiplier);
        }
    }
}
