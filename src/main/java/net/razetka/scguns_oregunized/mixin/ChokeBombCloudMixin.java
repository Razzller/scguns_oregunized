package net.razetka.scguns_oregunized.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.common.entity.throwable.ThrowableIncendiaryGrenadeEntity;
import net.razetka.scguns_oregunized.init.ModEntities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ribs.scguns.common.ChokeBombCloud;

import java.util.List;

@Mixin(ChokeBombCloud.class)
public class ChokeBombCloudMixin {
    @Inject(method = "removeGasCloudsInArea", at = @At("TAIL"), remap = false)
    private static void removeGasCloudsInArea(Level level, Vec3 center, double radius, CallbackInfo ci) {
        AABB searchArea = new AABB(
                center.subtract(radius, radius, radius),
                center.add(radius, radius, radius)
        );

        List<? extends Entity> allEntities = level.getEntities((Entity) null, searchArea);

        for (Entity entity : allEntities) {
            if (entity.getClass() == ThrowableIncendiaryGrenadeEntity.class) {
                entity.remove(Entity.RemovalReason.DISCARDED);
            }
        }
    }
}
