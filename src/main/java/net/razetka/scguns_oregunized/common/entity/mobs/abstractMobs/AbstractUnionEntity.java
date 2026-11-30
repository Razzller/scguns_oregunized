package net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs;

import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.razetka.scguns_oregunized.init.ModTags;
import org.jetbrains.annotations.Nullable;

// Exists for Alerting faction mobs
public abstract class AbstractUnionEntity extends AbstractOregunizedGunnerEntity {

    private static final UniformInt ALERT_INTERVAL = TimeUtil.rangeOfSeconds(4, 6);
    private int ticksUntilNextAlert;

    protected AbstractUnionEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Override
    public void tick() {
        if (this.getTarget() != null) {
            this.maybeAlertOthers();
        }
        super.tick();
    }

    private void maybeAlertOthers() {
        if (this.ticksUntilNextAlert > 0) {
            --this.ticksUntilNextAlert;
        } else {
            if (this.getSensing().hasLineOfSight(this.getTarget())) {
                this.alertOthers();
            }

            this.ticksUntilNextAlert = ALERT_INTERVAL.sample(this.random);
        }
    }

    private void alertOthers() {
        double d0 = this.getAttributeValue(Attributes.FOLLOW_RANGE);
        AABB alertArea = AABB.unitCubeFromLowerCorner(this.position()).inflate(d0, 10.0D, d0);
        this.level().getEntitiesOfClass(Mob.class, alertArea, EntitySelector.NO_SPECTATORS)
                .stream()
                .filter(entity -> entity != this)
                .filter(entity -> entity instanceof AbstractUnionEntity)
                .filter(entity -> entity.getTarget() == null)
                .filter(entity -> !entity.isAlliedTo(this.getTarget()))
                .forEach(entity -> entity.setTarget(this.getTarget()));

        this.level().getEntitiesOfClass(AbstractUnionEntity.class, alertArea, EntitySelector.NO_CREATIVE_OR_SPECTATOR)
                .stream()
                .filter(entity -> entity != this)
                .filter(entity -> !entity.isAlliedTo(this.getTarget()))

                .forEach(entity -> entity.setLastTargetKnownPos(this.getTarget().position()));
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        if (pSource.getEntity() != null && pSource.getEntity().getType().is(ModTags.Entities.WHITE_WOLF_MOBS)) pAmount *= 0.5f; // Reduce friendly damage

        return super.hurt(pSource, pAmount);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && target.getType().is(ModTags.Entities.WHITE_WOLF_MOBS)) {
            return;
        }

        if (this.getTarget() == null && target != null) {
            this.ticksUntilNextAlert = this.random.nextInt(20);
        }
        super.setTarget(target);
    }



    @Override
    public boolean canAttack(LivingEntity pTarget) {
        if (pTarget.getType().is(ModTags.Entities.WHITE_WOLF_MOBS)) {
            return false;
        }
        return super.canAttack(pTarget);
    }
}
