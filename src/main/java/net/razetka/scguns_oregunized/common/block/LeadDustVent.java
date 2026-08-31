package net.razetka.scguns_oregunized.common.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import top.ribs.scguns.ScorchedGuns;
import top.ribs.scguns.block.VentBlock;

import static galena.oreganized.content.block.LeadOreBlock.spawnCloud;

public class LeadDustVent extends VentBlock implements SimpleWaterloggedBlock {
    private static final float CLOUD_SIZE = 6f;
    private static final int DELAY_BETWEEN_CLOUD_SPAWNS = 30;
    public static final int MAX_ACTIVE_VENTS = 1;
    public static final int CHECK_RADIUS = 32;

    public LeadDustVent(Properties properties) {
        super(properties, new ResourceLocation(ScorchedGuns.MODID, "lead_vent"));
    }

    @Override
    public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (!world.isClientSide) {
            if (state.getValue(ACTIVE)) {
                if (state.getValue(VENT_TYPE) == VentType.TOP) {
                    if (world.getGameTime() % DELAY_BETWEEN_CLOUD_SPAWNS == 0) {
                        spawnCloud(world, pos, CLOUD_SIZE);
                    }
                }
            }
        }
        if (config == null) System.out.println("CONFIG IS NULL");
    }

    @Override
    protected boolean isActive(LevelAccessor level, BlockPos pos) {
        if (this.config == null) {
            reloadConfig();
            if (this.config == null) return false;
        }

        BlockPos basePos = getBasePos(level, pos);
        BlockState belowState = level.getBlockState(basePos.below());

        ResourceLocation configBaseBlock = this.config.getActivation().getBaseBlock();
        net.minecraft.world.level.block.Block baseBlock = ForgeRegistries.BLOCKS.getValue(configBaseBlock);
        if (baseBlock == null || !belowState.is(baseBlock)) {
            return false;
        }

        int activeVentCount = countActiveVentsNearby(level, basePos);
        return activeVentCount < MAX_ACTIVE_VENTS;
    }

    private int countActiveVentsNearby(LevelAccessor level, BlockPos pos) {
        int activeCount = 0;

        for (BlockPos checkPos : BlockPos.betweenClosed(
                pos.offset(-CHECK_RADIUS, -CHECK_RADIUS, -CHECK_RADIUS),
                pos.offset(CHECK_RADIUS, CHECK_RADIUS, CHECK_RADIUS))) {
            if (checkPos.equals(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(checkPos);
            if (state.getBlock() instanceof LeadDustVent &&
                    state.getValue(ACTIVE) &&
                    state.getValue(VENT_TYPE) == VentType.BASE) {
                activeCount++;
            }
            if (activeCount >= MAX_ACTIVE_VENTS) {
                return activeCount;
            }
        }
        return activeCount;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);

        BlockPos basePos = getBasePos(level, pos);
        int activeVentCount = countActiveVentsNearby(level, basePos);

        if (activeVentCount >= MAX_ACTIVE_VENTS && state.getValue(VENT_TYPE) == VentType.BASE) {
            Player player = level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 5, false);
            if (player != null) {
                player.displayClientMessage(Component.translatable("message.lead_vent.too_many_active")
                        .withStyle(ChatFormatting.RED), true);
            }
        }
    }
}
