package net.razetka.scguns_oregunized.common.entity.mobs.abstractMobs;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;


public class AbstractOregunizedGunnerEntity extends Monster {
    private static final EntityDataAccessor<Boolean> IS_RELOADING =
            SynchedEntityData.defineId(AbstractOregunizedGunnerEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<BlockPos> LAST_TARGET_KNOWN_POS =
            SynchedEntityData.defineId(AbstractOregunizedGunnerEntity.class, EntityDataSerializers.BLOCK_POS);

    public boolean reassesedGoals = false;

    double lastKnownPosX;
    double lastKnownPosY;
    double lastKnownPosZ;

    protected AbstractOregunizedGunnerEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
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
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putDouble("LastKnownPosX", lastKnownPosX);
        tag.putDouble("LastKnownPosY", lastKnownPosY);
        tag.putDouble("LastKnownPosZ", lastKnownPosZ);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        lastKnownPosX = tag.getDouble("LastKnownPosX");
        lastKnownPosY = tag.getDouble("LastKnownPosY");
        lastKnownPosZ = tag.getDouble("LastKnownPosZ");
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

    public Vec3 getLastTargetKnownPos() {
        return new Vec3(
                lastKnownPosX,
                lastKnownPosY,
                lastKnownPosZ
        );
    }

    public void setLastTargetKnownPos(Vec3 pos) {
        lastKnownPosX = pos.x;
        lastKnownPosY = pos.y;
        lastKnownPosZ = pos.z;
    }
}
