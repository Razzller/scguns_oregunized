package net.razetka.scguns_oregunized;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.apache.commons.lang3.tuple.Pair;


@Mod.EventBusSubscriber(modid = ScGunsOregunized.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {
    public static final Client CLIENT;
    public static final Common COMMON;
    private static final ForgeConfigSpec commonSpec;
    private static final ForgeConfigSpec clientSpec;

    public static class Client {
        public final ForgeConfigSpec.BooleanValue renderElectrumWings;

        public Client(ForgeConfigSpec.Builder builder) {
            renderElectrumWings = builder
                    .comment("Should Electrum tier guns render their wings")
                    .define("renderElectrumWings", true);

        }
    }

    public static class Common {
        public final ForgeConfigSpec.DoubleValue leadRoundDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue incendiaryRoundDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue flareRoundDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue atlatlMeleePushForce;
        public final ForgeConfigSpec.DoubleValue sabretuskMeleePushForce;
        public final ForgeConfigSpec.DoubleValue helepolisMeleePushForce;
        public final ForgeConfigSpec.IntValue helepolisSlownessLevel;
        public final ForgeConfigSpec.IntValue helepolisSlownessDuration;
        public final ForgeConfigSpec.BooleanValue archonMolotov;

        public final ForgeConfigSpec.IntValue mauviteClubDamage;
        public final ForgeConfigSpec.DoubleValue mauviteClubKnocbackMultiplier;
        public final ForgeConfigSpec.IntValue mauviteClubEffectDuration;


        private Common(ForgeConfigSpec.Builder builder) {
            builder.comment("Round configs").push("rounds");
            {
                leadRoundDamageMultiplier = builder
                        .comment("Damage multiplier for Lead Rounds and Lead Slugs upon hitting a target with the Brain Damage effect")
                        .defineInRange("leadRoundDamageMultiplier", 1.5, 1.0, Integer.MAX_VALUE);
                incendiaryRoundDamageMultiplier = builder
                        .comment("Damage multiplier for Incendiary Round upon hitting a target with the Brain Damage effect")
                        .defineInRange("incendiaryRoundDamageMultiplier", 1.75, 1.0, Integer.MAX_VALUE);
                flareRoundDamageMultiplier = builder
                        .comment("Damage multiplier for Flare Round upon hitting a burning target")
                        .defineInRange("flareRoundDamageMultiplier", 3, 1.0, Integer.MAX_VALUE);
            }
            builder.pop();
            builder.comment("Guns").push("guns");
            {
                sabretuskMeleePushForce = builder
                        .comment("Push force multiplier with Sabretusk melee")
                        .defineInRange("sabretuskMeleePushForce", 1, 0.0, Integer.MAX_VALUE);
                helepolisMeleePushForce = builder
                        .comment("Push force multiplier with Helepolis melee")
                        .defineInRange("helepolisMeleePushForce", 1, 0.0, Integer.MAX_VALUE);
                atlatlMeleePushForce = builder
                        .comment("Push force multiplier with Atlatl melee")
                        .defineInRange("atlatlMeleePushForce", 1, 0.0, Integer.MAX_VALUE);

                helepolisSlownessLevel = builder
                        .comment("Slowness effect level with Helepolis melee")
                        .defineInRange("helepolisSlownessLevel", 2, 1, Integer.MAX_VALUE);

                helepolisSlownessDuration = builder
                        .comment("Slowness effect duration with Helepolis melee")
                        .defineInRange("helepolisSlownessDuration", 80, 0, Integer.MAX_VALUE);
            }
            builder.pop();
            builder.comment("Items").push("items");
            {
                mauviteClubDamage = builder
                        .comment("Damage dealt by mauvite Throwing Clubs")
                        .defineInRange("mauviteClubDamage", 6, 1, Integer.MAX_VALUE);
                mauviteClubKnocbackMultiplier = builder
                        .comment("Knockback multiplier dealt by mauvite Throwing Clubs")
                        .defineInRange("mauviteClubKnocbackMultiplier", 1.0, 0.0, Integer.MAX_VALUE);
                mauviteClubEffectDuration = builder
                        .comment("Duration of Brain Damage dealt by mauvite Throwing Clubs in ticks. 20 Ticks = 1 second")
                        .defineInRange("mauviteClubEffectDuration", 100, 0, Integer.MAX_VALUE);
            }
            builder.pop();
            archonMolotov = builder
                    .comment("Whether or not Archons can use Molotovs")
                    .define("archonCanUseMolotovs", true);
        }
    }

    static {
        final Pair<Common, ForgeConfigSpec> commonSpecPair = new ForgeConfigSpec.Builder().configure(Common::new);
        commonSpec = commonSpecPair.getRight();
        COMMON = commonSpecPair.getLeft();

        Pair<Client, ForgeConfigSpec> clientSpecPair = new ForgeConfigSpec.Builder().configure(Client::new);
        clientSpec = clientSpecPair.getRight();
        CLIENT = clientSpecPair.getLeft();
    }

    public static void registerConfig() {
        var context = ModLoadingContext.get();
        context.registerConfig(ModConfig.Type.COMMON, commonSpec);
        context.registerConfig(ModConfig.Type.CLIENT, clientSpec);
    }
}