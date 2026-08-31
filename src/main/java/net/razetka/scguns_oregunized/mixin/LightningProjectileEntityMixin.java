package net.razetka.scguns_oregunized.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.common.entity.mobs.manadel.ManadelEntity;
import net.razetka.scguns_oregunized.init.ModTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ribs.scguns.entity.projectile.LightningProjectileEntity;

@Mixin(LightningProjectileEntity.class)
public class LightningProjectileEntityMixin {
    @Inject(method = "onHitEntity", at = @At("TAIL"), remap = false)
    protected void scguns_oregunized$onHitEntity(Entity entity, Vec3 hitVec, Vec3 startVec, Vec3 endVec, boolean headshot, CallbackInfo ci) {
        if (entity instanceof ManadelEntity manadel) {
            manadel.stunTeleport(100);
        }
    }

    @WrapMethod(method = "bounceToNextTarget", remap = false)
    private void scguns_oregunized$bounceToNextTarget(LivingEntity nextTarget, Vec3 previousPosition, Operation<Void> original) {
        if (nextTarget.getType().is(ModTags.Entities.STELLAR_ORDER_MOBS)) {
            return;
        }
        else {
            original.call(nextTarget, previousPosition);
        }
    }
}
