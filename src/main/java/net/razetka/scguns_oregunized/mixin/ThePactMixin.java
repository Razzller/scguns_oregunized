package net.razetka.scguns_oregunized.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import galena.oreganized.content.block.MoltenLeadCauldronBlock;
import galena.oreganized.index.OBlocks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.razetka.scguns_oregunized.init.ModItems;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import top.ribs.scguns.item.ThePactItem;

@Mixin(ThePactItem.class)
public class ThePactMixin {
    @WrapMethod(method = "use", remap = false)
    public @NotNull InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, @NotNull InteractionHand pUsedHand, Operation<InteractionResultHolder<ItemStack>> original) {
        double reach = pPlayer.getBlockReach();
        ItemStack itemStack = pPlayer.getUseItem();

        HitResult hitResult = pPlayer.pick(reach, 0, false);
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHitResult = (BlockHitResult) hitResult;
            BlockState state = pLevel.getBlockState(blockHitResult.getBlockPos());
            if (state.is(OBlocks.MOLTEN_LEAD_CAULDRON.get())) {
                pPlayer.setItemInHand(pUsedHand, ModItems.BRAIN_PACT.get().getDefaultInstance());
    
                pLevel.setBlockAndUpdate(blockHitResult.getBlockPos(), Blocks.CAULDRON.defaultBlockState());
                pLevel.playSound(pPlayer, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);

                if (!pLevel.isClientSide()) pPlayer.awardStat(Stats.ITEM_USED.get(itemStack.getItem()));

                return InteractionResultHolder.success(ModItems.BRAIN_PACT.get().getDefaultInstance());
            }
        }

        return original.call(pLevel, pPlayer, pUsedHand);
    }
}
