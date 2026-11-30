package net.razetka.scguns_oregunized.events;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.razetka.scguns_oregunized.client.ModModelLayers;
import net.razetka.scguns_oregunized.common.entity.mobs.archon.ArchonEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.archon.ArchonModel;
import net.razetka.scguns_oregunized.common.entity.mobs.arphilem.ArphilemModel;
import net.razetka.scguns_oregunized.common.entity.mobs.bomber.BomberEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.bomber.BomberModel;
import net.razetka.scguns_oregunized.common.entity.mobs.brazen_bull.BrazenBullEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.brazen_bull.BrazenBullModel;
import net.razetka.scguns_oregunized.common.entity.mobs.centurion.CenturionEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.centurion.CenturionModel;
import net.razetka.scguns_oregunized.common.entity.mobs.gatekeeper.GatekeeperEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.gatekeeper.GatekeeperModel;
import net.razetka.scguns_oregunized.common.entity.mobs.firebug.FirebugEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.firebug.FirebugModel;
import net.razetka.scguns_oregunized.common.entity.mobs.manadel.ManadelEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.manadel.ManadelModel;
import net.razetka.scguns_oregunized.common.entity.mobs.raven.RavenEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.raven.RavenModel;
import net.razetka.scguns_oregunized.common.entity.mobs.shredder.ShredderEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.shredder.ShredderModel;
import net.razetka.scguns_oregunized.common.entity.mobs.shredder.hijacked.HijackedShredderEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.tirone.TironeEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.tirone.TironeModel;
import net.razetka.scguns_oregunized.common.entity.mobs.arphilem.ArphilemEntity;
import net.razetka.scguns_oregunized.init.ModEntities;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEventBusEvents {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.TIRONE.get(), TironeEntity.createAttributes().build());
        event.put(ModEntities.FIREBUG.get(), FirebugEntity.createAttributes().build());
        event.put(ModEntities.GATEKEEPER.get(), GatekeeperEntity.createAttributes().build());
        event.put(ModEntities.CENTURION.get(), CenturionEntity.createAttributes().build());
        event.put(ModEntities.BRAZEN_BULL.get(), BrazenBullEntity.createAttributes().build());
        event.put(ModEntities.ARPHILEM.get(), ArphilemEntity.createAttributes().build());
        event.put(ModEntities.SHREDDER.get(), ShredderEntity.createAttributes().build());
        event.put(ModEntities.HIJACKED_SHREDDER.get(), HijackedShredderEntity.createAttributes().build());
        event.put(ModEntities.BOMBER.get(), BomberEntity.createAttributes().build());
        event.put(ModEntities.MANADEL.get(), ManadelEntity.createAttributes().build());
        event.put(ModEntities.ARCHON.get(), ArchonEntity.createAttributes().build());
        event.put(ModEntities.RAVEN.get(), RavenEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayers.TIRONE_LAYER, TironeModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.INCINERATOR_LAYER, FirebugModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.GATEKEEPER, GatekeeperModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.CENTURION_LAYER, CenturionModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.BRAZEN_BULL_LAYER, BrazenBullModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ARPHILEM_LAYER, ArphilemModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SHREDDER_LAYER, ShredderModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.HIJACKED_SHREDDER, ShredderModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.BOMBER_LAYER, BomberModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.MANADEL_LAYER, ManadelModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ARCHON_LAYER, ArchonModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.RAVEN_LAYER, RavenModel::createBodyLayer);
    }
}
