package net.razetka.scguns_oregunized;

import com.mojang.logging.LogUtils;
import galena.oreganized.index.OBlocks;
import galena.oreganized.index.OItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.razetka.scguns_oregunized.attributes.ModAttributes;
import net.razetka.scguns_oregunized.client.ClientHandler;
import net.razetka.scguns_oregunized.common.entity.*;
import net.razetka.scguns_oregunized.events.ElectrumWeaponEventHandler;
import net.razetka.scguns_oregunized.init.*;
import org.slf4j.Logger;
import top.ribs.scguns.client.screen.BlueprintScreen;
import top.ribs.scguns.common.ProjectileManager;
import top.ribs.scguns.entity.player.GunTierRegistry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static net.razetka.scguns_oregunized.init.ModItems.HERMES;
import static net.razetka.scguns_oregunized.init.ModItems.WHIRLWIND;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(ScGunsOregunized.MOD_ID)
public class ScGunsOregunized
{
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "scguns_oregunized";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();
    public static boolean scgunsCnCLoaded = false;

    public ScGunsOregunized(FMLJavaModLoadingContext context)
    {
        initializeModDependencies();

        IEventBus modEventBus = context.getModEventBus();

        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModEntities.register(modEventBus);
        ModSounds.register(modEventBus);
        ModEffects.register(modEventBus);
        ModParticleTypes.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModAttributes.register(modEventBus);


        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(ElectrumWeaponEventHandler.class);

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            ClientHandler.registerClientHandlers(modEventBus);
            BlueprintScreen.registerGunOrder(List.of(
                    "whirlwind", "hermes", "avantrima", "peregrine", "twofold", "jackrabbit", "canter", "avian", "haretrot", "nanowatt", "volter_sp", "mactricia", "amperbreaker", "betatron", "jupiter-7", "neodymath",

                    "wolfhound",  "tirone_smg", "tirone_conversion", "warthog", "rival", "skorpio", "bulldog", "marskrieg", "prospector", "chimera", "apotheosis", "firefly", "nemesis", "megatherium", "duster", "trenchbroom", "sabretusk", "helepolis", "vulcanus", "onager"
                    ));
        });

        modEventBus.addListener(this::commonSetup);


        Config.registerConfig();
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        GunTierRegistry.register("white_wolf", 4, "union_gun_tier", 3)
                .addPreviousTier("copper")
                .addPreviousTier("frontier")
                .addPreviousTier("antique");
        GunTierRegistry.register("stellar_order", 6, "stellar_order_gun_tier", 4)
                .addPreviousTier("iron")
                .addPreviousTier("white_wolf")
                .addPreviousTier("copper")
                .addPreviousTier("frontier")
                .addPreviousTier("antique");

        ProjectileManager.getInstance().registerFactory(OItems.LEAD_BOLT.get(), (worldIn, entity, weapon, item, modifiedGun) ->
                new DummyProjectileEntity(ModEntities.DUMMY_PROJECTILE.get(), worldIn, entity, weapon, item, modifiedGun));

        ProjectileManager.getInstance().registerFactory(ModItems.LEAD_ROUND.get(), (worldIn, entity, weapon, item, modifiedGun) ->
                new LeadRoundProjectileEntity(ModEntities.LEAD_ROUND_PROJECTILE.get(), worldIn, entity, weapon, item, modifiedGun));

        ProjectileManager.getInstance().registerFactory(ModItems.LEAD_SLUG.get(), (worldIn, entity, weapon, item, modifiedGun) ->
                new LeadRoundProjectileEntity(ModEntities.LEAD_ROUND_PROJECTILE.get(), worldIn, entity, weapon, item, modifiedGun));

        ProjectileManager.getInstance().registerFactory(OItems.LEAD_NUGGET.get(), (worldIn, entity, weapon, item, modifiedGun) ->
                new LeadRoundProjectileEntity(ModEntities.LEAD_ROUND_PROJECTILE.get(), worldIn, entity, weapon, item, modifiedGun));

        ProjectileManager.getInstance().registerFactory(ModItems.INCENDIARY_ROUND.get(), (worldIn, entity, weapon, item, modifiedGun) ->
                new IncendiaryRoundProjectileEntity(ModEntities.INCENDIARY_ROUND_PROJECTILE.get(), worldIn, entity, weapon, item, modifiedGun));

        ProjectileManager.getInstance().registerFactory(ModItems.INCENDIARY_PASTE.get(), (worldIn, entity, weapon, item, modifiedGun) ->
                new IncendiaryPasteProjectileEntity(ModEntities.INCENDIARY_PASTE_PROJECTILE.get(), worldIn, entity, weapon, item, modifiedGun));


        ProjectileManager.getInstance().registerFactory(ModItems.FLARE_ROUND.get(), (worldIn, entity, weapon, item, modifiedGun) ->
                new FlareRoundProjectileEntity(ModEntities.FLARE_ROUND_PROJECTILE.get(), worldIn, entity, weapon, item, modifiedGun));

        ProjectileManager.getInstance().registerFactory(ModItems.NEODYMATH_ROUND.get(), (worldIn, entity, weapon, item, modifiedGun) ->
                new RedstoneProjectileEntity(ModEntities.REDSTONE_PROJECTILE.get(), worldIn, entity, weapon, item, modifiedGun));

        ProjectileManager.getInstance().registerFactory(Blocks.TNT.asItem(), (worldIn, entity, weapon, item, modifiedGun) ->
                new DummyProjectileEntity(ModEntities.DUMMY_PROJECTILE.get(), worldIn, entity, weapon, item, modifiedGun));

        ProjectileManager.getInstance().registerFactory(OBlocks.SHRAPNEL_BOMB.get().asItem(), (worldIn, entity, weapon, item, modifiedGun) ->
                new DummyProjectileEntity(ModEntities.DUMMY_PROJECTILE.get(), worldIn, entity, weapon, item, modifiedGun));


    }

    private void initializeModDependencies() {
        scgunsCnCLoaded = ModList.get().isLoaded("scguns_cnc");
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(ModItems::setupTabEditors);
        }
    }
}
