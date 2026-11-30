package net.razetka.scguns_oregunized.mixin;

import galena.oreganized.content.entity.ShrapnelBomb;
import galena.oreganized.index.OBlocks;
import galena.oreganized.index.OSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ribs.scguns.entity.projectile.ProjectileEntity;

import static galena.oreganized.content.block.LeadOreBlock.spawnCloud;

@Mixin(ProjectileEntity.class)
public class ProjectileEntityMixin {
    @Unique
    ProjectileEntity scguns_oregunized$projectileEntity = (ProjectileEntity) (Object) this;

    @Inject(method = "onHitBlock", at = @At("HEAD"), remap = false)
    public void onHitBlock(BlockState state, BlockPos pos, Direction face, double x, double y, double z, CallbackInfo ci) {

        if (state.is(OBlocks.LEAD_BULB.get())) {
            if (!scguns_oregunized$projectileEntity.level().isClientSide()) {
                spawnCloud(scguns_oregunized$projectileEntity.level(), pos, 3F);
                scguns_oregunized$projectileEntity.level().destroyBlock(pos, false);
            }
            // TODO Remove once Scorched Guns fixes this on their side
        } else if (state.is(OBlocks.SHRAPNEL_BOMB.get())) {
            scguns_oregunized$projectileEntity.level().removeBlock(pos, false);


            ShrapnelBomb shrapnelBomb = new ShrapnelBomb(scguns_oregunized$projectileEntity.level(), (double)pos.getX() + (double)0.5F, (double)pos.getY(), (double)pos.getZ() + (double)0.5F, (LivingEntity) scguns_oregunized$projectileEntity.getOwner());
            scguns_oregunized$projectileEntity.level().addFreshEntity(shrapnelBomb);
            scguns_oregunized$projectileEntity.level().playSound(null, shrapnelBomb.getX(), shrapnelBomb.getY(), shrapnelBomb.getZ(), (SoundEvent) OSoundEvents.SHRAPNEL_BOMB_PRIMED.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            scguns_oregunized$projectileEntity.level().gameEvent(scguns_oregunized$projectileEntity.getOwner(), GameEvent.PRIME_FUSE, pos);
        }
    }
}