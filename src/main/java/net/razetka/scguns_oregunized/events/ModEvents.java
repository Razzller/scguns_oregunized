package net.razetka.scguns_oregunized.events;

import galena.oreganized.content.block.MoltenLeadCauldronBlock;
import galena.oreganized.index.OBlocks;
import galena.oreganized.index.OEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.razetka.scguns_oregunized.Config;
import net.razetka.scguns_oregunized.attributes.ModAttributes;
import net.razetka.scguns_oregunized.init.ModItems;
import net.razetka.scguns_oregunized.init.ModTags;
import top.ribs.scguns.entity.monster.AdjudicatorEntity;
import top.ribs.scguns.entity.monster.SubjugatorEntity;
import top.ribs.scguns.entity.projectile.ProjectileEntity;
import top.ribs.scguns.init.ModDamageTypes;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;
import static net.razetka.scguns_oregunized.common.entity.LeadRoundProjectileEntity.spawnParticles;
import static net.razetka.scguns_oregunized.init.ModTags.Entities.STELLAR_ORDER_HOSTILE_TO;
import static net.razetka.scguns_oregunized.init.ModTags.Entities.STELLAR_ORDER_MOBS;

@Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModEvents {

    @SubscribeEvent
    public static void LivingHurtEvent(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        DamageSource source = event.getSource();
        handleBulletDamageReduction(event, entity, source);
        handleMauviteGunAdvantage(event, entity, source);
    }





    @SubscribeEvent
    public static void onEntityTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.HELEPOLIS.get()) && player.tickCount % 10 == 0) {
                CompoundTag tag = stack.getOrCreateTag();
                int sustainedFire = tag.getInt("SustainedFire");

                tag.putInt("SustainedFire", Math.max(0, sustainedFire - 1));
            }
        }
    }

    @SubscribeEvent
    public static void blockItemInteractions(final PlayerInteractEvent.RightClickBlock event) {
//        Level world = event.getLevel();
//        BlockPos pos = event.getPos();
//        BlockState state = world.getBlockState(pos);
//        ItemStack itemStack = event.getItemStack();
//        Player player = event.getEntity();
//        InteractionHand hand = event.getHand();
//
//        if (itemStack.is(top.ribs.scguns.init.ModItems.THE_PACT.get()) && state.is(OBlocks.MOLTEN_LEAD_CAULDRON.get())) {
//            if (!state.getValue(MoltenLeadCauldronBlock.AGE).equals(3)) return;
//            ItemStack brainPact = new ItemStack(ModItems.BRAIN_PACT.get());
//
//            player.swing(hand);
//            if (!player.isCreative()) itemStack.shrink(1);
//            world.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);
//            if (!world.isClientSide()) player.awardStat(Stats.ITEM_USED.get(itemStack.getItem()));
//
//            if (itemStack.isEmpty()) {
//                player.setItemInHand(hand, brainPact);
//                return;
//            }
//            if (!player.getInventory().add(brainPact)) {
//                player.drop(brainPact, false);
//            }
//
//            world.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
//        }
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof AdjudicatorEntity || event.getEntity() instanceof SubjugatorEntity) {
            Monster entity = (Monster) event.getEntity();

            entity.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(entity, LivingEntity.class , true, (targetEntity) -> entity.getType().is(STELLAR_ORDER_MOBS)));
        }
    }

    public static void onWorldTick(TickEvent.ServerTickEvent event) {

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

    // For Brain Damage advantage on weapons
    // that don't fire Lead Rounds or Slugs
    private static void handleMauviteGunAdvantage(LivingHurtEvent event, LivingEntity entity, DamageSource source) {
        if (source.getDirectEntity() == null) return;
        Entity directEntity = source.getDirectEntity();

        float oldValue = event.getAmount();
        double lowDamageMultiplier = Config.COMMON.leadRoundDamageMultiplier.get();
        if (entity.hasEffect(OEffects.STUNNING.get()) &&
                directEntity instanceof ProjectileEntity projectileEntity &&
                !projectileEntity.getType().is(ModTags.Entities.STUNNING_ADVANTAGE_DEFAULT)) {

            if (projectileEntity.getWeapon().is(ModTags.BRAIN_DAMAGE_ADVANTAGE)) {
                event.setAmount((float) (oldValue * lowDamageMultiplier));
                spawnParticles(entity, entity.level());
            }
        }
    }
}
