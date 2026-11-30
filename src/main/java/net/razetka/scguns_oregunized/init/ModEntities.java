package net.razetka.scguns_oregunized.init;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.razetka.scguns_oregunized.common.entity.*;
import net.razetka.scguns_oregunized.common.entity.mobs.archon.ArchonEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.bomber.BomberEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.brazen_bull.BrazenBullEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.centurion.CenturionEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.gatekeeper.GatekeeperEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.firebug.FirebugEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.manadel.ManadelEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.raven.RavenEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.shredder.ShredderEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.shredder.hijacked.HijackedShredderEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.tirone.TironeEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.arphilem.ArphilemEntity;
import net.razetka.scguns_oregunized.common.entity.throwable.ThrowableArcGrenadeEntity;
import net.razetka.scguns_oregunized.common.entity.throwable.ThrowableIncendiaryGrenadeEntity;
import net.razetka.scguns_oregunized .common.entity.throwable.ThrowableLeadBombEntity;

import java.util.function.BiFunction;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);

    public static final RegistryObject<EntityType<DummyProjectileEntity>> DUMMY_PROJECTILE = registerBasic("dummy_projectile", DummyProjectileEntity::new);
    public static final RegistryObject<EntityType<RedstoneProjectileEntity>> REDSTONE_PROJECTILE = registerBasic("redstone_projectile", RedstoneProjectileEntity::new);
    public static final RegistryObject<EntityType<LeadRoundProjectileEntity>> LEAD_ROUND_PROJECTILE = registerBasic("lead_round_projectile", LeadRoundProjectileEntity::new);
    public static final RegistryObject<EntityType<IncendiaryRoundProjectileEntity>> INCENDIARY_ROUND_PROJECTILE = registerBasic("incendiary_round_projectile", IncendiaryRoundProjectileEntity::new);
    public static final RegistryObject<EntityType<FlareRoundProjectileEntity>> FLARE_ROUND_PROJECTILE = registerBasic("flare_round_projectile", FlareRoundProjectileEntity::new);
    public static final RegistryObject<EntityType<IncendiaryPasteProjectileEntity>> INCENDIARY_PASTE_PROJECTILE = registerBasic("incendiary_paste_projectile", IncendiaryPasteProjectileEntity::new);

    public static final RegistryObject<EntityType<ThrowableLeadBombEntity>> THROWABLE_LEAD_BOMB = registerBasic("throwable_lead_bomb", ThrowableLeadBombEntity::new);
    public static final RegistryObject<EntityType<ThrowableIncendiaryGrenadeEntity>> THROWABLE_INCENDIARY_GRENADE = registerBasic("throwable_incendiary_grenade", ThrowableIncendiaryGrenadeEntity::new);
    public static final RegistryObject<EntityType<ThrowableArcGrenadeEntity>> THROWABLE_ARC_GRENADE = registerBasic("throwable_arc_grenade", ThrowableArcGrenadeEntity::new);
    public static final RegistryObject<EntityType<ThrowingClubEntity>> THROWING_CLUB = registerBasic("throwing_club", ThrowingClubEntity::new);

    public static final RegistryObject<EntityType<TironeEntity>> TIRONE =
            ENTITIES.register("tirone", () -> EntityType.Builder.of(TironeEntity::new, MobCategory.MONSTER)
                    .sized(0.5F, 1.8F).build("tirone"));

    public static final RegistryObject<EntityType<FirebugEntity>> FIREBUG =
            ENTITIES.register("firebug", () -> EntityType.Builder.of(FirebugEntity::new, MobCategory.MONSTER)
                    .sized(0.5F, 1.8F).build("firebug"));

    public static final RegistryObject<EntityType<GatekeeperEntity>> GATEKEEPER =
            ENTITIES.register("gatekeeper", () -> EntityType.Builder.of(GatekeeperEntity::new, MobCategory.MONSTER)
                    .sized(0.75F, 2.2F).build("gatekeeper"));

    public static final RegistryObject<EntityType<CenturionEntity>> CENTURION =
            ENTITIES.register("centurion", () -> EntityType.Builder.of(CenturionEntity::new, MobCategory.MONSTER)
                    .sized(0.5F, 2.0F).build("centurion"));

    public static final RegistryObject<EntityType<BrazenBullEntity>> BRAZEN_BULL =
            ENTITIES.register("brazen_bull", () -> EntityType.Builder.of(BrazenBullEntity::new, MobCategory.MONSTER)
                    .sized(1.0F, 3.0F).build("brazen_bull"));


    public static final RegistryObject<EntityType<ArphilemEntity>> ARPHILEM =
            ENTITIES.register("arphilem", () -> EntityType.Builder.of(ArphilemEntity::new, MobCategory.MONSTER)
                    .sized(0.5F, 1.8F).build("arphilem"));

    public static final RegistryObject<EntityType<ManadelEntity>> MANADEL =
            ENTITIES.register("manadel", () -> EntityType.Builder.of(ManadelEntity::new, MobCategory.MONSTER)
                    .sized(0.5F, 1.8F).build("manadel"));

    public static final RegistryObject<EntityType<ShredderEntity>> SHREDDER =
            ENTITIES.register("shredder", () -> EntityType.Builder.of(ShredderEntity::new, MobCategory.MONSTER)
                    .sized(0.35F, 0.65F).build("shredder"));

    public static final RegistryObject<EntityType<HijackedShredderEntity>> HIJACKED_SHREDDER =
            ENTITIES.register("hijacked_shredder", () -> EntityType.Builder.of(HijackedShredderEntity::new, MobCategory.CREATURE)
                    .sized(0.35F, 0.65F).build("hijacked_shredder"));

    public static final RegistryObject<EntityType<BomberEntity>> BOMBER =
            ENTITIES.register("bomber", () -> EntityType.Builder.of(BomberEntity::new, MobCategory.MONSTER)
                    .sized(0.8F, 0.8F).build("bomber"));

    public static final RegistryObject<EntityType<ArchonEntity>> ARCHON =
            ENTITIES.register("archon", () -> EntityType.Builder.of(ArchonEntity::new, MobCategory.MONSTER)
                    .sized(0.5F, 2.0F).build("archon"));

    public static final RegistryObject<EntityType<RavenEntity>> RAVEN = ENTITIES.register("raven", () ->
            EntityType.Builder.of((EntityType<RavenEntity> entityType, Level level) -> new RavenEntity(entityType, level), MobCategory.MISC)
                    .sized(0.3F, 0.8F)
                    .build("raven"));


    private static <T extends Entity> RegistryObject<EntityType<T>> registerBasic(String id, BiFunction<EntityType<T>, Level, T> function) {
        return ENTITIES.register(id, () -> EntityType.Builder.of(function::apply, MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .setTrackingRange(100)
                .setUpdateInterval(1)
                .noSummon()
                .fireImmune()
                .noSave()
                .setShouldReceiveVelocityUpdates(true).build(id));
    }

    public static void register(IEventBus eventBus) {ENTITIES.register(eventBus);}
}
