package net.razetka.scguns_oregunized.common.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.razetka.scguns_oregunized.common.entity.mobs.shredder.hijacked.HijackedShredderEntity;
import net.razetka.scguns_oregunized.init.ModEntities;
import net.razetka.scguns_oregunized.init.ModItems;

public class ShredderPackageItem extends Item {
    public ShredderPackageItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (!world.isClientSide) {
            ServerLevel serverLevel = (ServerLevel) world;
            for (int i = 0; i < 3; ++i) {

                HijackedShredderEntity shredder = new HijackedShredderEntity(ModEntities.HIJACKED_SHREDDER.get(), serverLevel);
                shredder.setOwnerUUID(player.getUUID());
                shredder.setLimitedLifeTime(6000);
                shredder.setPos(player.getRandomX(2), player.getEyeY(), player.getRandomZ(2));

                serverLevel.addFreshEntity(shredder);
            }
            itemStack.shrink(1);
            player.getCooldowns().addCooldown(ModItems.SHREDDER_PACKAGE.get(), 20);
        }
        return InteractionResultHolder.sidedSuccess(itemStack, world.isClientSide());
    }
}
