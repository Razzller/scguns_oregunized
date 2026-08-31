package net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

// Exists for IS_RELOADING state used in NewGunAttackGoal

public class AbstractOregunizedGunnerEntity extends Monster {
    private static final EntityDataAccessor<Boolean> IS_RELOADING =
            SynchedEntityData.defineId(AbstractOregunizedGunnerEntity.class, EntityDataSerializers.BOOLEAN);

    public boolean reassesedGoals = false;

    protected AbstractOregunizedGunnerEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Override
    public void tick() {
        if (!level().isClientSide() && !reassesedGoals) {
            customRegisterGoals();
        }
        super.tick();
    }

    // Vanilla registerGoals is called before equipment is assigned
    public void customRegisterGoals() {
        reassesedGoals = true;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(IS_RELOADING, false);
    }

    public void setReloading(boolean value) {
        this.entityData.set(IS_RELOADING, value);
    }

    public boolean isReloading() {
        return this.entityData.get(IS_RELOADING);
    }
}
