package net.razetka.scguns_oregunized.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.razetka.scguns_oregunized.common.block.MauvitePressurePlateBlock;

import java.util.function.Supplier;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);

    public static final RegistryObject<Block> MAUVITE_BLOCK = registerBlock("mauvite_block",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.METAL)));

    public static final RegistryObject<Block> MAUVITE_PLATED_BRICKS = registerBlock("mauvite_plated_bricks",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.METAL)));

    public static final RegistryObject<Block> MAUVITE_PLATED_BRICK_STAIRS = registerBlock("mauvite_plated_brick_stairs",
            () -> new StairBlock(() -> ModBlocks.MAUVITE_PLATED_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.copy(MAUVITE_PLATED_BRICKS.get())));

    public static final RegistryObject<Block> MAUVITE_PLATED_BRICK_SLAB = registerBlock("mauvite_plated_brick_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.copy(MAUVITE_PLATED_BRICKS.get())));

    public static final RegistryObject<Block> MAUVITE_PLATED_BRICK_WALL = registerBlock("mauvite_plated_brick_wall",
            () -> new WallBlock(BlockBehaviour.Properties.copy(MAUVITE_PLATED_BRICKS.get())));


    public static final RegistryObject<Block> CHISELED_MAUVITE_PLATED_BRICKS = registerBlock("chiseled_mauvite_plated_bricks",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.METAL)));


    public static final RegistryObject<Block> MAUVITE_GRATE = registerBlock("mauvite_grate",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.METAL).noOcclusion()));

    public static final RegistryObject<Block> MAUVITE_GRATE_PANE = registerBlock("mauvite_grate_pane",
            () -> new IronBarsBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.METAL).noOcclusion()));

    public static final RegistryObject<Block> MAUVITE_BRICKS = registerBlock("mauvite_bricks",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.METAL)));

    public static final RegistryObject<Block> MAUVITE_BRICK_STAIRS = registerBlock("mauvite_brick_stairs",
            () -> new StairBlock(() -> ModBlocks.MAUVITE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.copy(MAUVITE_BRICKS.get())));

    public static final RegistryObject<Block> MAUVITE_BRICK_SLAB = registerBlock("mauvite_brick_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.copy(MAUVITE_BRICKS.get())));

    public static final RegistryObject<Block> MAUVITE_BRICK_WALL = registerBlock("mauvite_brick_wall",
            () -> new WallBlock(BlockBehaviour.Properties.copy(MAUVITE_BRICKS.get())));

    public static final RegistryObject<Block> MAUVITE_BUTTON = registerBlock("mauvite_button",
            () -> new ButtonBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(0.5F, 0.0F).sound(SoundType.METAL)
                    .sound(SoundType.METAL).noOcclusion().noCollission().strength(0.5f, 0f), BlockSetType.IRON, 60, false));

    public static final RegistryObject<Block> MAUVITE_PRESSURE_PLATE = registerBlock("mauvite_pressure_plate",
            () -> new MauvitePressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(0.5F, 0.0F).sound(SoundType.METAL)
                    .sound(SoundType.METAL).noOcclusion().noCollission().strength(0.5f, 0f), BlockSetType.IRON));





    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block) {
        return ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) { BLOCKS.register(eventBus); }
}
