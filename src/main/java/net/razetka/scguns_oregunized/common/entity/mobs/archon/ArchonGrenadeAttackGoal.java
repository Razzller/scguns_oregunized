package net.razetka.scguns_oregunized.common.entity.mobs.archon;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import top.ribs.scguns.entity.throwable.ThrowableGrenadeEntity;
import top.ribs.scguns.entity.throwable.ThrowableMolotovCocktailEntity;
import top.ribs.scguns.entity.throwable.ThrowableNailBombEntity;
import top.ribs.scguns.init.ModItems;
import top.ribs.scguns.init.ModSounds;

public class ArchonGrenadeAttackGoal extends Goal {
    private final ArchonEntity archon;
    private LivingEntity target;
    private final int maxDistance;
    private int preFireCooldown;
    private int cooldown;
    private Level level;
    private ItemStack initialItem;
    ThrowableGrenadeEntity grenadeEntity;


    public ArchonGrenadeAttackGoal(ArchonEntity archon) {
        this.archon = archon;
        this.maxDistance = 12;
        this.cooldown = (int) (Math.random() * 100 + 50);;
        this.level = archon.level();
    }

    @Override
    public boolean canUse() {
        target = archon.getTarget();
        if (target != null && this.cooldown > 0 && archon.isSecondPhaseTriggered()) cooldown--;
        return  archon.isSecondPhaseTriggered() &&
                archon.getTarget() != null &&
                this.cooldown <= 0 &&
                archon.hasLineOfSight(target) &&
                archon.distanceToSqr(target.getX(), target.getEyeY(), target.getZ()) < maxDistance * maxDistance;
    }

    @Override
    public boolean canContinueToUse() {
        return preFireCooldown > 0 &&
                target != null;
    }

    @Override
    public void start() {
        initialItem = archon.getMainHandItem();

        preFireCooldown = 12;
        archon.isPreparingGrenade = true;
        archon.getNavigation().stop();
        archon.performTeleport(false, target.getEyePosition());

        if (archon.getRandom().nextBoolean()) {
            handleIllusions();
        }

        double random = Math.random();
        if (random > 0.7) {
            level.playSound(null, archon.getX(), archon.getY(), archon.getZ(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.HOSTILE, 1.5F, 1.0F);

            grenadeEntity = new ThrowableMolotovCocktailEntity(level, archon, 600);
            archon.setItemInHand(InteractionHand.MAIN_HAND, ModItems.MOLOTOV_COCKTAIL.get().getDefaultInstance());
        } else if (random > 0.3) {
            level.playSound(null, archon.getX(), archon.getY(), archon.getZ(), ModSounds.ITEM_GRENADE_PIN.get(), SoundSource.HOSTILE, 1.5F, 1.0F);

            grenadeEntity = new ThrowableGrenadeEntity(level, archon, 30);
            archon.setItemInHand(InteractionHand.MAIN_HAND, ModItems.GRENADE.get().getDefaultInstance());
        } else {
            level.playSound(null, archon.getX(), archon.getY(), archon.getZ(), SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 1.5F, 1.0F);

            grenadeEntity = new ThrowableNailBombEntity(level, archon, 600);
            archon.setItemInHand(InteractionHand.MAIN_HAND, ModItems.NAIL_BOMB.get().getDefaultInstance());
        }
    }

    @Override
    public void tick() {
        if (preFireCooldown > 0) preFireCooldown--;
        archon.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
        archon.getNavigation().stop();
    }

    @Override
    public void stop() {
        archon.isPreparingGrenade = false;
        if (!level.isClientSide()) {
            double dx = target.getX() - archon.getX();
            double dy = target.getEyeY() - archon.getEyeY();
            double dz = target.getZ() - archon.getZ();
            double distance = Math.sqrt(dx*dx + dy*dy + dz*dz);

            grenadeEntity.setPos(archon.getEyePosition());
            grenadeEntity.shoot(
                    dx / distance,
                    dy / distance,
                    dz / distance,
                    1.5f, 2.0f);
            level.playSound(null, archon.getX(), archon.getY(), archon.getZ(), ModSounds.ITEM_GRENADE_PIN.get(), SoundSource.HOSTILE, 1.5F, 1.0F);
            level.addFreshEntity(grenadeEntity);
            cooldown = (int) (Math.random() * 20 + 10);

            archon.performTeleport(true, archon.getEyePosition());
            archon.setItemInHand(InteractionHand.MAIN_HAND, initialItem);
        }
    }

    private void handleIllusions() {
        archon.setIllusionTicks(13);
        archon.clientSideIllusionTicks = 3;

        --archon.clientSideIllusionTicks;

        if (archon.hurtTime != 1 && archon.tickCount % 1200 != 0) {
            if (archon.hurtTime == archon.hurtDuration - 1) {
                archon.clientSideIllusionTicks = 3;

                for(int k = 0; k < 4; ++k) {
                    archon.clientSideIllusionOffsets[0][k] = archon.clientSideIllusionOffsets[1][k];
                    archon.clientSideIllusionOffsets[1][k] = new Vec3(0.0D, 0.0D, 0.0D);
                }
            }
        } else {
            archon.clientSideIllusionTicks = 3;
            float f = -6.0F;
            int i = 13;

            for(int j = 0; j < 4; ++j) {
                archon.clientSideIllusionOffsets[0][j] = archon.clientSideIllusionOffsets[1][j];
                archon.clientSideIllusionOffsets[1][j] = new Vec3((double)(-6.0F + (float)archon.getRandom().nextInt(13)) * 0.5D, (double)Math.max(0, archon.getRandom().nextInt(6) - 4), (double)(-6.0F + (float)archon.getRandom().nextInt(13)) * 0.5D);
            }

            for(int l = 0; l < 16; ++l) {
                archon.level().addParticle(ParticleTypes.CLOUD, archon.getRandomX(0.5D), archon.getRandomY(), archon.getZ(0.5D), 0.0D, 0.0D, 0.0D);
            }

            archon.level().playLocalSound(archon.getX(), archon.getY(), archon.getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, archon.getSoundSource(), 1.0F, 1.0F, false);
        }


    }
}
