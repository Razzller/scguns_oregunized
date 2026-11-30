package net.razetka.scguns_oregunized.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.razetka.scguns_oregunized.client.render.gun.model.*;
import net.razetka.scguns_oregunized.init.ModItems;
import top.ribs.scguns.client.render.gun.ModelOverrides;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
public class ClientHandler {
    public static void registerClientHandlers(IEventBus bus) {
        bus.addListener(ClientHandler::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(ClientHandler::setup);
    }

    public static void setup() {
        registerModelOverrides();
    }

    private static void registerModelOverrides() {
        ModelOverrides.register(ModItems.WHIRLWIND.get(), new   WhirlwindModel());
        ModelOverrides.register(ModItems.HERMES.get(), new HermesModel());
        ModelOverrides.register(ModItems.AVANTRIMA.get(), new AvantrimaModel());
        ModelOverrides.register(ModItems.PEREGRINE.get(), new PeregrineModel());
        ModelOverrides.register(ModItems.TWOFOLD.get(), new TwofoldModel());
        ModelOverrides.register(ModItems.JACKRABBIT.get(), new JackrabbitModel());
        ModelOverrides.register(ModItems.CANTER.get(), new CanterModel());
        ModelOverrides.register(ModItems.AVIAN.get(), new AvianModel());
        ModelOverrides.register(ModItems.HARETROT.get(), new HaretrotModel());
        ModelOverrides.register(ModItems.VOLTERSP.get(), new VolterSPModel());
        ModelOverrides.register(ModItems.MACTRICIA.get(), new MactriciaModel());
        ModelOverrides.register(ModItems.NANOWATT.get(), new NanowattModel());
        ModelOverrides.register(ModItems.AMPERBREAKER.get(), new AmperbreakerModel());
        ModelOverrides.register(ModItems.JUPITER7.get(), new Jupiter7Model());
        ModelOverrides.register(ModItems.BETATRON.get(), new BetatronModel());
        ModelOverrides.register(ModItems.NEODYMATH.get(), new NeodymathModel());

        ModelOverrides.register(ModItems.WOLFHOUND.get(), new WolfhoundModel());
        ModelOverrides.register(ModItems.TIRONE_SMG.get(), new TironeSMGModel());
        ModelOverrides.register(ModItems.TIRONE_CONVERSION.get(), new TironeConversionModel());
        ModelOverrides.register(ModItems.WARTHOG.get(), new WarthogModel());
        ModelOverrides.register(ModItems.RIVAL.get(), new RivalModel());
        ModelOverrides.register(ModItems.SKORPIO.get(), new SkorpioModel());
        ModelOverrides.register(ModItems.BULLDOG.get(), new BulldogModel());
        ModelOverrides.register(ModItems.MARSKRIEG.get(), new MarskriegModel());
        ModelOverrides.register(ModItems.PROSPECTOR.get(), new ProspectorModel());
        ModelOverrides.register(ModItems.CHIMERA.get(), new ChimeraModel());
        ModelOverrides.register(ModItems.APOTHEOSIS.get(), new ApotheosisModel());
        ModelOverrides.register(ModItems.FIREFLY.get(), new FireflyModel());
        ModelOverrides.register(ModItems.SABRETUSK.get(), new SabretuskModel());
        ModelOverrides.register(ModItems.HELEPOLIS.get(), new HelepolisModel());
        ModelOverrides.register(ModItems.VULCANUS.get(), new VulcanusModel());
        ModelOverrides.register(ModItems.ONAGER.get(), new OnagerModel());
        ModelOverrides.register(ModItems.NEMESIS.get(), new NemesisModel());
        ModelOverrides.register(ModItems.MEGATHERIUM.get(), new MegatheriumModel());
        ModelOverrides.register(ModItems.DUSTER.get(), new DusterModel());
        ModelOverrides.register(ModItems.TRENCHBROOM.get(), new TrenchbroomModel());
    }
}
