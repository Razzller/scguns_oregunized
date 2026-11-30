package net.razetka.scguns_oregunized.common.entity.mobs.archon;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import net.razetka.scguns_oregunized.init.ModSounds;

public class TpIfCantReachGoal extends Goal {
    private final ArchonEntity archon;
    private int cantReachTime = 0;
    private static final int MAX_TIME = 100;

    public TpIfCantReachGoal(ArchonEntity archon) {
        this.archon = archon;
    }

    @Override
    public boolean canUse() {
        if (archon.getTarget() == null) return false;

        Path path = archon.getNavigation().createPath(archon.getTarget(), 0);
        if (path != null) ++cantReachTime;
        else cantReachTime = 0;

        return cantReachTime > MAX_TIME;
    }

    @Override
    public void start() {
        LivingEntity target = archon.getTarget();
        archon.teleportTo(target.getX(), target.getY(), target.getZ());
        archon.level().playSound(null, archon.getX(), archon.getEyeY(), archon.getZ(),
                ModSounds.ARCHON_TELEPORT.get(), SoundSource.HOSTILE, 1f, 1f);
        cantReachTime = 0;
        archon.setRandomTpCooldown(100);
    }
}
