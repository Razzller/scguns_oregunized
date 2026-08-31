package net.razetka.scguns_oregunized;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.apache.commons.lang3.tuple.Pair;


@Mod.EventBusSubscriber(modid = ScGunsOregunized.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {
    public static final Common COMMON;
    private static final ForgeConfigSpec commonSpec;

    public static class Common {
        public final ForgeConfigSpec.DoubleValue leadRoundDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue incendiaryRoundDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue flareRoundDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue atlatlMeleePushForce;
        public final ForgeConfigSpec.DoubleValue sabretuskMeleePushForce;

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
            builder.comment("Guns").push("guns");
            {
                atlatlMeleePushForce = builder
                        .comment("Push force multiplier with Atlatl melee")
                        .defineInRange("atlatlMeleePushForce", 1, 0.0, Integer.MAX_VALUE);
                sabretuskMeleePushForce = builder
                        .comment("Push force multiplier with Atlatl melee")
                        .defineInRange("sabretuskMeleePushForce", 1, 0.0, Integer.MAX_VALUE);
            }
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
        }
    }

    static {
        final Pair<Common, ForgeConfigSpec> commonSpecPair = new ForgeConfigSpec.Builder().configure(Common::new);
        commonSpec = commonSpecPair.getRight();
        COMMON = commonSpecPair.getLeft();
    }

    public static void registerConfig() {
        var context = ModLoadingContext.get();
        context.registerConfig(ModConfig.Type.COMMON, commonSpec);
    }
}