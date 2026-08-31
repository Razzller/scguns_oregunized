package net.razetka.scguns_oregunized.common.entity.mobs.zGoals;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

public class NearestTagAttackableTargetGoal extends NearestAttackableTargetGoal {
    protected TagKey tag;
    public NearestTagAttackableTargetGoal(Mob pMob, Class pTargetType, boolean pMustSee, TagKey tag) {
        super(pMob, pTargetType, pMustSee);
        this.tag = tag;
    }

    @Override
    public boolean canUse() {
        if (this.randomInterval > 0 && this.mob.getRandom().nextInt(this.randomInterval) != 0) {
            return false;
        } else {
            this.findTarget();
            return this.target != null && target.getType().is(tag);
        }
    }
}
