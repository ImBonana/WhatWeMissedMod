package me.imbanana.whatwemissed.fabric.datagen.model;

import me.imbanana.whatwemissed.block.ModBlocks;
import me.imbanana.whatwemissed.block.custom.BeamBlock;
import me.imbanana.whatwemissed.fabric.datagen.model.util.ModModelTemplates;
import me.imbanana.whatwemissed.fabric.datagen.model.util.ModelProviderHelper;
import me.imbanana.whatwemissed.item.ModDataComponents;
import me.imbanana.whatwemissed.item.ModItems;
import me.imbanana.whatwemissed.item.components.CopperStateDataComponent;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.properties.select.ComponentContents;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.block.state.properties.WallSide;

import java.util.*;

public class ModModelProvider extends FabricModelProvider {

    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModelGenerators) {
        ModBlocks.COPPER_RAIL.zipUnwaxedWaxed((unwaxed, waxed) -> MinecartModelProviderHelper.createCopperRail(blockModelGenerators, unwaxed, waxed));
        MinecartModelProviderHelper.createRailJunction(blockModelGenerators, ModBlocks.RAIL_JUNCTION);
        MinecartModelProviderHelper.createDirectionalActiveRail(blockModelGenerators, ModBlocks.DIRECTOR_RAIL);
        MinecartModelProviderHelper.createConveyorRail(blockModelGenerators, ModBlocks.CONVEYOR_RAIL);

        PistonModelProviderHelper.createPistonVariant(blockModelGenerators, ModBlocks.TACKY_PISTON, "_tacky");
        PistonModelProviderHelper.createPistonHeads(blockModelGenerators, List.of(
                PistonModelProviderHelper.PistonHeadType.ofVanilla(PistonType.DEFAULT, ""),
                PistonModelProviderHelper.PistonHeadType.ofVanilla(PistonType.STICKY, "_sticky"),
                PistonModelProviderHelper.PistonHeadType.of(PistonType.WHAT_WE_MISSED_TACKY, "_tacky")
        ));

        Set<Block> baseTexturedWalls = Set.of(
                ModBlocks.OAK_BEAM,
                ModBlocks.SPRUCE_BEAM,
                ModBlocks.BIRCH_BEAM,
                ModBlocks.JUNGLE_BEAM,
                ModBlocks.ACACIA_BEAM,
                ModBlocks.DARK_OAK_BEAM,
                ModBlocks.MANGROVE_BEAM,
                ModBlocks.CHERRY_BEAM,
                ModBlocks.PALE_OAK_BEAM,
                ModBlocks.POPLAR_BEAM,
                ModBlocks.CRIMSON_STEM_BEAM,
                ModBlocks.WARPED_STEM_BEAM
        );
        ModBlocks.woodWalls().forEach((wall, base) -> createBeam(blockModelGenerators, wall, baseTexturedWalls.contains(wall) ? base : wall));
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerators) {
        createMinecartCopperChestItem(itemModelGenerators, ModItems.COPPER_CHEST_MINECART);
    }

    @Override
    public String getName() {
        return "ModModelProvider";
    }

    private static void createBeam(BlockModelGenerators blockModelGenerators, Block block, Block textureSource) {
        TextureMapping texture = TextureMapping.singleSlot(TextureSlot.WALL, TextureMapping.getBlockTexture(textureSource));
        MultiVariant post = BlockModelGenerators.plainVariant(ModelTemplates.WALL_POST.create(block, texture, blockModelGenerators.modelOutput));
        MultiVariant lowSide = BlockModelGenerators.plainVariant(ModelTemplates.WALL_LOW_SIDE.create(block, texture, blockModelGenerators.modelOutput));
        MultiVariant tallSide = BlockModelGenerators.plainVariant(ModelTemplates.WALL_TALL_SIDE.create(block, texture, blockModelGenerators.modelOutput));
        MultiVariant horizontal = BlockModelGenerators.plainVariant(ModModelTemplates.WALL_POST_HORIZONTAL.create(block, texture, blockModelGenerators.modelOutput));

        blockModelGenerators.blockStateOutput.accept(createBeamDefinition(block, post, lowSide, tallSide, horizontal));
        blockModelGenerators.registerSimpleItemModel(block, ModelTemplates.WALL_INVENTORY.create(block, texture, blockModelGenerators.modelOutput));
    }

    private static BlockModelDefinitionGenerator createBeamDefinition(final Block block, final MultiVariant post, final MultiVariant lowSide, final MultiVariant tallSide, final MultiVariant horizontal) {
        return MultiPartGenerator.multiPart(block)
                .with(BlockModelGenerators.condition().term(BlockStateProperties.UP, true).term(BeamBlock.HORIZONTAL, false), post)
                .with(BlockModelGenerators.condition().term(BlockStateProperties.NORTH_WALL, WallSide.LOW).term(BeamBlock.HORIZONTAL, false), lowSide.with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.EAST_WALL, WallSide.LOW).term(BeamBlock.HORIZONTAL, false), lowSide.with(BlockModelGenerators.Y_ROT_90).with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.SOUTH_WALL, WallSide.LOW).term(BeamBlock.HORIZONTAL, false), lowSide.with(BlockModelGenerators.Y_ROT_180).with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.WEST_WALL, WallSide.LOW).term(BeamBlock.HORIZONTAL, false), lowSide.with(BlockModelGenerators.Y_ROT_270).with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.NORTH_WALL, WallSide.TALL).term(BeamBlock.HORIZONTAL, false), tallSide.with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.EAST_WALL, WallSide.TALL).term(BeamBlock.HORIZONTAL, false), tallSide.with(BlockModelGenerators.Y_ROT_90).with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.SOUTH_WALL, WallSide.TALL).term(BeamBlock.HORIZONTAL, false), tallSide.with(BlockModelGenerators.Y_ROT_180).with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.WEST_WALL, WallSide.TALL).term(BeamBlock.HORIZONTAL, false), tallSide.with(BlockModelGenerators.Y_ROT_270).with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH).term(BeamBlock.HORIZONTAL, true), horizontal.with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST).term(BeamBlock.HORIZONTAL, true), horizontal.with(BlockModelGenerators.Y_ROT_90).with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH).term(BeamBlock.HORIZONTAL, true), horizontal.with(BlockModelGenerators.Y_ROT_180).with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST).term(BeamBlock.HORIZONTAL, true), horizontal.with(BlockModelGenerators.Y_ROT_270).with(BlockModelGenerators.UV_LOCK));
    }

    private static void createMinecartCopperChestItem(ItemModelGenerators itemModelGenerators, Item item) {
        ItemModel.Unbaked base = ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(item, ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked exposed = ItemModelUtils.plainModel(ModelProviderHelper.createFlatItemModelWithPrefix(itemModelGenerators, item, "exposed_", ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked weathered = ItemModelUtils.plainModel(ModelProviderHelper.createFlatItemModelWithPrefix(itemModelGenerators, item, "weathered_", ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked oxidized = ItemModelUtils.plainModel(ModelProviderHelper.createFlatItemModelWithPrefix(itemModelGenerators, item, "oxidized_", ModelTemplates.FLAT_ITEM));

        itemModelGenerators.itemModelOutput
                .accept(
                        item,
                        ItemModelUtils.select(
                                new ComponentContents<>(ModDataComponents.COPPER_STATE),
                                base,
                                ItemModelUtils.when(
                                        List.of(
                                                new CopperStateDataComponent(WeatheringCopper.WeatherState.EXPOSED, false),
                                                new CopperStateDataComponent(WeatheringCopper.WeatherState.EXPOSED, true)
                                        ),
                                        exposed
                                ),
                                ItemModelUtils.when(
                                        List.of(
                                                new CopperStateDataComponent(WeatheringCopper.WeatherState.WEATHERED, false),
                                                new CopperStateDataComponent(WeatheringCopper.WeatherState.WEATHERED, true)
                                        ),
                                        weathered
                                ),
                                ItemModelUtils.when(
                                        List.of(
                                                new CopperStateDataComponent(WeatheringCopper.WeatherState.OXIDIZED, false),
                                                new CopperStateDataComponent(WeatheringCopper.WeatherState.OXIDIZED, true)
                                        ),
                                        oxidized
                                )
                        )
                );
    }

}
