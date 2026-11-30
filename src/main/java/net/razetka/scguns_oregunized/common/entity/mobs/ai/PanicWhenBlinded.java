package net.razetka.scguns_oregunized.common.entity.mobs.ai;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs.AbstractOregunizedGunnerEntity;
import top.ribs.scguns.init.ModEffects;

// Moved into a separate goal to support Melee mobs

public class PanicWhenBlinded extends Goal {
    protected final AbstractOregunizedGunnerEntity mob;
    protected final double speedModifier;
    protected double posX;
    protected double posY;
    protected double posZ;

    public PanicWhenBlinded(AbstractOregunizedGunnerEntity pMob, double pSpeedModifier) {
        super();
        this.mob = pMob;
        this.speedModifier = pSpeedModifier;
    }

    @Override
    public boolean canUse() {
        if (!mob.hasEffect(ModEffects.BLINDED.get())) return false;
        return findRandomPosition();
    }

    public void start() {
        this.mob.getNavigation().moveTo(this.posX, this.posY, this.posZ, speedModifier);
        this.mob.setSprinting(true);
    }

    public void stop() {
        this.mob.setSprinting(false);
    }

    public boolean canContinueToUse() {
        return !this.mob.getNavigation().isDone();
    }

    protected boolean findRandomPosition() {
        Vec3 vec3 = DefaultRandomPos.getPos(this.mob, 5, 4);
        if (vec3 == null) {
            return false;
        } else {
            this.posX = vec3.x;
            this.posY = vec3.y;
            this.posZ = vec3.z;
            return true;
        }
    }
}
