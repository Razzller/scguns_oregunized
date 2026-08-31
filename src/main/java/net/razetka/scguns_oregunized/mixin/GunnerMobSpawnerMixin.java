package net.razetka.scguns_oregunized.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.PathfinderMob;
import net.razetka.scguns_oregunized.common.entity.mobs.zGoals.NewGunAttackGoal;
import org.spongepowered.asm.mixin.Mixin;
import top.ribs.scguns.config.GunnerMobSpawner;

@Mixin(GunnerMobSpawner.class)
public class GunnerMobSpawnerMixin {
    @WrapMethod(method = "reassessWeaponGoal", remap = false)
    private static void scgund_oregunized$reassessWeaponGoal(PathfinderMob mob, Operation<Boolean> original) {
        boolean hasCustomGunAttackGoal = mob.goalSelector.getAvailableGoals().stream()
                .anyMatch(goal ->goal.getGoal() instanceof NewGunAttackGoal<?>);

        if (!hasCustomGunAttackGoal) {
            original.call(mob);
        }
    }
}
