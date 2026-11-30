package net.razetka.scguns_oregunized.common.entity.mobs.ai;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import top.ribs.scguns.init.ModEffects;

public class NewMeleeAttackGoal extends MeleeAttackGoal {
    public NewMeleeAttackGoal(PathfinderMob pMob, double pSpeedModifier, boolean pFollowingTargetEvenIfNotSeen) {
        super(pMob, pSpeedModifier, pFollowingTargetEvenIfNotSeen);
    }

    @Override
    public boolean canUse() {
        return super.canUse() &&
                !mob.hasEffect(ModEffects.BLINDED.get());
    }
}
