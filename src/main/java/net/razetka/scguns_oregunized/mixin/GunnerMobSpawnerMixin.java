package net.razetka.scguns_oregunized.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.PathfinderMob;
import net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs.AbstractOregunizedGunnerEntity;
import org.spongepowered.asm.mixin.Mixin;
import top.ribs.scguns.config.GunnerMobSpawner;

@Mixin(GunnerMobSpawner.class)
public class GunnerMobSpawnerMixin {
    @WrapMethod(method = "reassessWeaponGoal", remap = false)
    private static void scgund_oregunized$reassessWeaponGoal(PathfinderMob mob, Operation<Boolean> original) {
        if (!(mob instanceof AbstractOregunizedGunnerEntity)) {
            original.call(mob);
        }
    }

    @WrapMethod(method = "hasGunAttackGoal", remap = false)
    private static boolean scguns_oregunized$hasGunAttackGoal(PathfinderMob mob, Operation<Boolean> original) {
        if (mob instanceof AbstractOregunizedGunnerEntity) {
            return true;
        }

        return original.call(mob);
    }
}
