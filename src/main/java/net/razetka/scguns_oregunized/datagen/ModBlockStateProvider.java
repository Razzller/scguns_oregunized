package net.razetka.scguns_oregunized.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.*;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;
import net.razetka.scguns_oregunized.ScGunsOregunized;
import net.razetka.scguns_oregunized.init.ModBlocks;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, ScGunsOregunized.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        blockWithItem(ModBlocks.MAUVITE_BLOCK);
        simpleBlockWithItem(ModBlocks.MAUVITE_GRATE.get(), models().cubeAll(blockTexture(ModBlocks.MAUVITE_GRATE.get()).getPath(), blockTexture(ModBlocks.MAUVITE_GRATE.get())).renderType("cutout"));
        blockWithItem(ModBlocks.MAUVITE_BRICKS);
        blockWithItem(ModBlocks.CHISELED_MAUVITE_PLATED_BRICKS);
        blockWithItem(ModBlocks.MAUVITE_PLATED_BRICKS);

        stairsBlock((StairBlock) ModBlocks.MAUVITE_BRICK_STAIRS.get(), blockTexture(ModBlocks.MAUVITE_BRICKS.get()));
        slabBlock(((SlabBlock) ModBlocks.MAUVITE_BRICK_SLAB.get()), blockTexture(ModBlocks.MAUVITE_BRICKS.get()), blockTexture(ModBlocks.MAUVITE_BRICKS.get()));
        wallBlock(((WallBlock) ModBlocks.MAUVITE_BRICK_WALL.get()), blockTexture(ModBlocks.MAUVITE_BRICKS.get()));

        stairsBlock((StairBlock) ModBlocks.MAUVITE_PLATED_BRICK_STAIRS.get(), blockTexture(ModBlocks.MAUVITE_PLATED_BRICKS.get()));
        slabBlock(((SlabBlock) ModBlocks.MAUVITE_PLATED_BRICK_SLAB.get()), blockTexture(ModBlocks.MAUVITE_PLATED_BRICKS.get()), blockTexture(ModBlocks.MAUVITE_PLATED_BRICKS.get()));
        wallBlock(((WallBlock) ModBlocks.MAUVITE_PLATED_BRICK_WALL.get()), blockTexture(ModBlocks.MAUVITE_PLATED_BRICKS.get()));

        buttonBlock((ButtonBlock) ModBlocks.MAUVITE_BUTTON.get(), blockTexture(ModBlocks.MAUVITE_BLOCK.get()));
        pressurePlateBlock((PressurePlateBlock) ModBlocks.MAUVITE_PRESSURE_PLATE.get(), blockTexture(ModBlocks.MAUVITE_BLOCK.get()));
    }

    private void blockWithItem(RegistryObject<Block> blockRegistryObject) {
        simpleBlockWithItem(blockRegistryObject.get(), cubeAll(blockRegistryObject.get()));
    }
}
