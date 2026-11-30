package net.razetka.scguns_oregunized.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

public class ModTags{
    public static final TagKey<Item>  STELLAR_ORDER_TIER = createSCGunsItemTag("stellar_order_gun_tier");
    public static final TagKey<Block> MAUVITE_BLOCKS = createBlockTag("mauvite_blocks");
    public static final TagKey<Item>  BRAIN_DAMAGE_ADVANTAGE = createItemTag("brain_damage_advantage");


    public static class Entities {
        public static final TagKey<EntityType<?>> WHITE_WOLF_MOBS = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(MOD_ID, "white_wolf_mobs"));
        public static final TagKey<EntityType<?>> STELLAR_ORDER_MOBS = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(MOD_ID, "stellar_order_mobs"));
        public static final TagKey<EntityType<?>> STELLAR_ORDER_HOSTILE_TO = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(MOD_ID, "stellar_order_hostile_to"));
        public static final TagKey<EntityType<?>> WHITE_WOLF_HOSTILE_TO = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(MOD_ID, "white_wolf_hostile_to"));

        public static final TagKey<EntityType<?>> GATEKEEPER_VULNERABLE_TO = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(MOD_ID, "gatekeeper_vulnerable_to"));
        public static final TagKey<EntityType<?>> STUNNING_ADVANTAGE_DEFAULT = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(MOD_ID, "brain_damage_advantage_default"));

    }
    private static TagKey<Item> createSCGunsItemTag(String tagName){
        return TagKey.create(Registries.ITEM, new ResourceLocation("scguns", tagName));
    }

    private static TagKey<Block> createBlockTag(String tagName){
        return TagKey.create(Registries.BLOCK, new ResourceLocation(MOD_ID, tagName));
    }

    private static TagKey<Item> createItemTag(String tagName){
        return TagKey.create(Registries.ITEM, new ResourceLocation(MOD_ID, tagName));
    }
}
