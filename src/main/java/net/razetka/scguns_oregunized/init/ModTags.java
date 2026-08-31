package net.razetka.scguns_oregunized.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

public class ModTags{
    public static final TagKey<Item> STELLAR_ORDER_TIER = createSCGunsItemTag("stellar_order_gun_tier");

    public static class Entities {
        public static final TagKey<EntityType<?>> WHITE_WOLF_MOBS = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(MOD_ID, "white_wolf_mobs"));
        public static final TagKey<EntityType<?>> STELLAR_ORDER_MOBS = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(MOD_ID, "stellar_order_mobs"));
        public static final TagKey<EntityType<?>> STELLAR_ORDER_HOSTILE_TO = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(MOD_ID, "stellar_order_hostile_to"));
        public static final TagKey<EntityType<?>> WHITE_WOLF_HOSTILE_TO = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(MOD_ID, "white_wolf_hostile_to"));

        public static final TagKey<EntityType<?>> GATEKEEPER_VULNERABLE_TO = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(MOD_ID, "gatekeeper_vulnerable_to"));

    }
    private static TagKey<Item> createSCGunsItemTag(String tagName){
        return TagKey.create(Registries.ITEM, new ResourceLocation("scguns", tagName));
    }
}
