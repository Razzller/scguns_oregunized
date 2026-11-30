package net.razetka.scguns_oregunized.common.item;

import galena.oreganized.index.OEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.common.entity.mobs.raven.RavenEntity;
import net.razetka.scguns_oregunized.init.ModEntities;
import org.jetbrains.annotations.NotNull;
import top.ribs.scguns.network.PacketHandler;
import top.ribs.scguns.network.message.S2CShowTotemAnimationMessage;

public class BrainPactItem extends Item {
    private static final double SUMMON_RANGE = (double) 12.0F;
    private static final int BLINDNESS_DURATION = 100;
    private static final int SLOWNESS_DURATION = 100;

    public BrainPactItem(Item.Properties pProperties) {
        super(pProperties);
    }

    public @NotNull InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, @NotNull InteractionHand pUsedHand) {
        ItemStack itemStack = pPlayer.getItemInHand(pUsedHand);
        if (!pLevel.isClientSide()) {
            ServerLevel serverLevel = (ServerLevel) pLevel;
            if (this.hasNearbyRavens(serverLevel, pPlayer)) {
                return InteractionResultHolder.fail(itemStack);
            } else {
                this.applyPactEffects(pPlayer);
                if (pPlayer instanceof ServerPlayer serverPlayer) {
                    PacketHandler.getPlayChannel().sendToPlayer(() -> serverPlayer, new S2CShowTotemAnimationMessage(itemStack));
                }

                pLevel.playSound(null, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 0.8F);
                Vec3 spawnPos = this.findSpawnPosition(pPlayer);
                RavenEntity raven = new RavenEntity(ModEntities.RAVEN.get(), serverLevel, true);
                raven.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
                raven.setSummoner(pPlayer);
                if (serverLevel.addFreshEntity(raven)) {
                    raven.createSpawnEffect();
                    if (!pPlayer.isCreative()) {
                        itemStack.shrink(1);
                    }

                    return InteractionResultHolder.sidedSuccess(itemStack, pLevel.isClientSide());
                } else {
                    return InteractionResultHolder.fail(itemStack);
                }
            }
        } else {
            return InteractionResultHolder.sidedSuccess(itemStack, pLevel.isClientSide());
        }
    }

    private void applyPactEffects(Player player) {
        float currentHealth = player.getHealth();
        if (currentHealth > 1.0F) {
            player.setHealth(1.0F);
        }

        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0, false, false, false));
        player.addEffect(new MobEffectInstance(OEffects.STUNNING.get(), 200, 0, false, false, false));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD.get(), SoundSource.PLAYERS, 0.8F, 0.7F);
    }

    private boolean hasNearbyRavens(ServerLevel level, Player player) {
        return level.getEntitiesOfClass(RavenEntity.class, player.getBoundingBox().inflate((double) 20.0F)).stream().anyMatch((raven) -> raven.getSummoner() != null && raven.getSummoner().getUUID().equals(player.getUUID()));
    }

    private Vec3 findSpawnPosition(Player player) {
        Vec3 playerPos = player.position();
        Level level = player.level();
        double[] spawnRadii = new double[]{(double) 6.0F, (double) 8.0F, (double) 10.0F};

        for (double radius : spawnRadii) {
            for (int attempts = 0; attempts < 32; ++attempts) {
                double angle = (double) attempts * Math.PI * (double) 2.0F / (double) 32.0F;
                double x = playerPos.x + Math.cos(angle) * radius;
                double z = playerPos.z + Math.sin(angle) * radius;

                for (int yOffset = 5; yOffset >= -10; --yOffset) {
                    int y = (int) playerPos.y + yOffset;
                    if (this.isValidMerchantSpawnPosition(level, x, y, z)) {
                        return new Vec3(x, (double) (y + 1), z);
                    }
                }
            }
        }

        return playerPos.add(0.0F, 1.0F, 0.0F);
    }

    private boolean isValidMerchantSpawnPosition(Level level, double x, int y, double z) {
        BlockPos groundPos = new BlockPos((int) x, y, (int) z);
        BlockPos spawnPos = groundPos.above();
        BlockPos headPos = spawnPos.above();
        if (!level.getBlockState(groundPos).isSolidRender(level, groundPos)) {
            return false;
        } else if (level.getBlockState(spawnPos).isAir() && level.getBlockState(headPos).isAir()) {
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    BlockPos checkPos = spawnPos.offset(dx, 0, dz);
                    if (!level.getBlockState(checkPos).isAir()) {
                        return false;
                    }
                }
            }

            boolean foundGroundNearby = false;

            for (int checkY = y; checkY >= y - 5; --checkY) {
                if (level.getBlockState(new BlockPos((int) x, checkY, (int) z)).isSolidRender(level, new BlockPos((int) x, checkY, (int) z))) {
                    foundGroundNearby = true;
                    break;
                }
            }

            return foundGroundNearby;
        } else {
            return false;
        }
    }

    @Override
    public boolean isFireResistant() {
        return true;
    }
}
