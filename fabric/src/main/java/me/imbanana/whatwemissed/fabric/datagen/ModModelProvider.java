package me.imbanana.whatwemissed.fabric.datagen;

import me.imbanana.whatwemissed.WhatWeMissed;
import me.imbanana.whatwemissed.block.ModBlocks;
import me.imbanana.whatwemissed.block.custom.BeamBlock;
import me.imbanana.whatwemissed.block.custom.ConveyorRailBlock;
import me.imbanana.whatwemissed.block.custom.RailJunctionBlock;
import me.imbanana.whatwemissed.fabric.datagen.util.ModModelTemplates;
import me.imbanana.whatwemissed.fabric.datagen.util.ModTextureSlots;
import me.imbanana.whatwemissed.item.ModDataComponents;
import me.imbanana.whatwemissed.item.ModItems;
import me.imbanana.whatwemissed.item.components.CopperStateDataComponent;
import me.imbanana.whatwemissed.util.IDirectionalRailBlock;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.properties.select.ComponentContents;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.WallSide;

import java.util.*;

public class ModModelProvider extends FabricModelProvider {

    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModelGenerators) {
        ModBlocks.COPPER_RAIL.zipUnwaxedWaxed((unwaxed, waxed) -> createCopperRail(blockModelGenerators, unwaxed, waxed));
        createRailJunction(blockModelGenerators, ModBlocks.RAIL_JUNCTION);
        createDirectionalActiveRail(blockModelGenerators, ModBlocks.DIRECTOR_RAIL);
        createConveyorRail(blockModelGenerators, ModBlocks.CONVEYOR_RAIL);

        createPistonVariant(blockModelGenerators, ModBlocks.TACKY_PISTON, "_tacky");
        createPistonHeads(blockModelGenerators, List.of(
                PistonHeadType.ofVanilla(PistonType.DEFAULT, ""),
                PistonHeadType.ofVanilla(PistonType.STICKY, "_sticky"),
                PistonHeadType.of(PistonType.WHAT_WE_MISSED_TACKY, "_tacky")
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

    private static void createCopperRail(BlockModelGenerators blockModelGenerators, Block unwaxed, Block waxed) {
        TextureMapping texture = TextureMapping.rail(unwaxed);
        MultiVariant flat = BlockModelGenerators.plainVariant(ModelTemplates.RAIL_FLAT.create(unwaxed, texture, blockModelGenerators.modelOutput));
        MultiVariant risingNE = BlockModelGenerators.plainVariant(ModelTemplates.RAIL_RAISED_NE.create(unwaxed, texture, blockModelGenerators.modelOutput));
        MultiVariant risingSW = BlockModelGenerators.plainVariant(ModelTemplates.RAIL_RAISED_SW.create(unwaxed, texture, blockModelGenerators.modelOutput));

        PropertyDispatch<MultiVariant> states = PropertyDispatch.initial(BlockStateProperties.RAIL_SHAPE_STRAIGHT)
                .select(RailShape.NORTH_SOUTH, flat)
                .select(RailShape.EAST_WEST, flat.with(BlockModelGenerators.Y_ROT_90))
                .select(RailShape.ASCENDING_EAST, risingNE.with(BlockModelGenerators.Y_ROT_90))
                .select(RailShape.ASCENDING_WEST, risingSW.with(BlockModelGenerators.Y_ROT_90))
                .select(RailShape.ASCENDING_NORTH, risingNE)
                .select(RailShape.ASCENDING_SOUTH, risingSW);

        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(unwaxed).with(states));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(waxed).with(states));

        blockModelGenerators.registerSimpleFlatItemModel(unwaxed);
        blockModelGenerators.itemModelOutput.copy(unwaxed.asItem(), waxed.asItem());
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

    private static void createRailJunction(BlockModelGenerators blockModelGenerators, Block block) {
        TextureMapping texture = TextureMapping.rail(block);
        MultiVariant flat = BlockModelGenerators.plainVariant(ModelTemplates.RAIL_FLAT.create(block, texture, blockModelGenerators.modelOutput));

        PropertyDispatch<MultiVariant> states = PropertyDispatch.initial(RailJunctionBlock.SHAPE)
                .select(RailShape.NORTH_SOUTH, flat)
                .select(RailShape.EAST_WEST, flat.with(BlockModelGenerators.Y_ROT_90));

        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(states));

        blockModelGenerators.registerSimpleFlatItemModel(block);
    }

    private static void createDirectionalActiveRail(BlockModelGenerators blockModelGenerators, Block block) {
        MultiVariant flat = BlockModelGenerators.plainVariant(blockModelGenerators.createSuffixedVariant(block, "", ModelTemplates.RAIL_FLAT, TextureMapping::rail));
        MultiVariant risingNE = BlockModelGenerators.plainVariant(blockModelGenerators.createSuffixedVariant(block, "", ModelTemplates.RAIL_RAISED_NE, TextureMapping::rail));
        MultiVariant risingSW = BlockModelGenerators.plainVariant(blockModelGenerators.createSuffixedVariant(block, "", ModelTemplates.RAIL_RAISED_SW, TextureMapping::rail));
        MultiVariant flatOn = BlockModelGenerators.plainVariant(blockModelGenerators.createSuffixedVariant(block, "_on", ModelTemplates.RAIL_FLAT, TextureMapping::rail));
        MultiVariant risingNEOn = BlockModelGenerators.plainVariant(blockModelGenerators.createSuffixedVariant(block, "_on", ModelTemplates.RAIL_RAISED_NE, TextureMapping::rail));
        MultiVariant risingSWOn = BlockModelGenerators.plainVariant(blockModelGenerators.createSuffixedVariant(block, "_on", ModelTemplates.RAIL_RAISED_SW, TextureMapping::rail));
        MultiVariant risingNEFlip = BlockModelGenerators.plainVariant(blockModelGenerators.createSuffixedVariant(block, "", ModModelTemplates.RAIL_RAISED_NE_FLIPPED, TextureMapping::rail));
        MultiVariant risingSWFlip = BlockModelGenerators.plainVariant(blockModelGenerators.createSuffixedVariant(block, "", ModModelTemplates.RAIL_RAISED_SW_FLIPPED, TextureMapping::rail));
        MultiVariant risingNEOnFlip = BlockModelGenerators.plainVariant(blockModelGenerators.createSuffixedVariant(block, "_on", ModModelTemplates.RAIL_RAISED_NE_FLIPPED, TextureMapping::rail));
        MultiVariant risingSWOnFlip = BlockModelGenerators.plainVariant(blockModelGenerators.createSuffixedVariant(block, "_on", ModModelTemplates.RAIL_RAISED_SW_FLIPPED, TextureMapping::rail));

        blockModelGenerators.registerSimpleFlatItemModel(block);
        blockModelGenerators.blockStateOutput
                .accept(
                        MultiVariantGenerator.dispatch(block)
                                .with(PropertyDispatch.initial(
                                        BlockStateProperties.POWERED,
                                        BlockStateProperties.RAIL_SHAPE_STRAIGHT,
                                        IDirectionalRailBlock.FACING
                                ).generate((powered, railShape, facing) -> {
                                    boolean flip = switch (railShape) {
                                        case NORTH_SOUTH, ASCENDING_NORTH, ASCENDING_SOUTH -> facing == Direction.SOUTH;
                                        default -> facing == Direction.WEST;
                                    };

                                    MultiVariant ne = powered ? (flip ? risingNEOnFlip : risingNEOn) : (flip ? risingNEFlip : risingNE);
                                    MultiVariant sw = powered ? (flip ? risingSWOnFlip : risingSWOn) : (flip ? risingSWFlip : risingSW);

                                    return switch (railShape) {
                                        case NORTH_SOUTH, EAST_WEST -> rotate(powered ? flatOn : flat, facing);
                                        case ASCENDING_NORTH -> ne;
                                        case ASCENDING_SOUTH -> sw;
                                        case ASCENDING_EAST -> ne.with(BlockModelGenerators.Y_ROT_90);
                                        case ASCENDING_WEST -> sw.with(BlockModelGenerators.Y_ROT_90);
                                        default -> throw new UnsupportedOperationException("Fix you generator!");
                                    };
                                }))
                );
    }

    private static void createConveyorRail(BlockModelGenerators blockModelGenerators, Block block) {
        blockModelGenerators.registerSimpleItemModel(block, blockModelGenerators.createFlatItemModel(block.asItem()));

        Map<Integer, Map<DirectionalRailStates, MultiVariant>> speedVariants = new HashMap<>();

        for (Integer speed : ConveyorRailBlock.SPEED.getPossibleValues()) {
            Map<DirectionalRailStates, MultiVariant> variantMap = new HashMap<>();

            variantMap.put(DirectionalRailStates.FLAT, getConveyorRailVariant(blockModelGenerators, block, ModModelTemplates.CONVEYOR_RAIL_FLAT, speed));
            variantMap.put(DirectionalRailStates.RISING_NE, getConveyorRailVariant(blockModelGenerators, block, ModModelTemplates.CONVEYOR_RAIL_RAISED_NE, speed));
            variantMap.put(DirectionalRailStates.RISING_SW, getConveyorRailVariant(blockModelGenerators, block, ModModelTemplates.CONVEYOR_RAIL_RAISED_SW, speed));
            variantMap.put(DirectionalRailStates.RISING_NE_FLIPPED, getConveyorRailVariant(blockModelGenerators, block, ModModelTemplates.CONVEYOR_RAIL_RAISED_NE_FLIPPED, speed));
            variantMap.put(DirectionalRailStates.RISING_SW_FLIPPED, getConveyorRailVariant(blockModelGenerators, block, ModModelTemplates.CONVEYOR_RAIL_RAISED_SW_FLIPPED, speed));

            speedVariants.put(speed, variantMap);
        }

        blockModelGenerators.blockStateOutput
                .accept(
                        MultiVariantGenerator.dispatch(block)
                                .with(PropertyDispatch.initial(
                                        ConveyorRailBlock.SPEED,
                                        BlockStateProperties.RAIL_SHAPE_STRAIGHT,
                                        IDirectionalRailBlock.FACING
                                ).generate((speed, railShape, facing) -> {
                                    Map<DirectionalRailStates, MultiVariant> variantMap = speedVariants.get(speed);
                                    MultiVariant flat = variantMap.get(DirectionalRailStates.FLAT);
                                    MultiVariant risingNE = variantMap.get(DirectionalRailStates.RISING_NE);
                                    MultiVariant risingSW = variantMap.get(DirectionalRailStates.RISING_SW);
                                    MultiVariant risingNEFlip = variantMap.get(DirectionalRailStates.RISING_NE_FLIPPED);
                                    MultiVariant risingSWFlip = variantMap.get(DirectionalRailStates.RISING_SW_FLIPPED);

                                    boolean flip = switch (railShape) {
                                        case NORTH_SOUTH, ASCENDING_NORTH, ASCENDING_SOUTH -> facing == Direction.SOUTH;
                                        default -> facing == Direction.WEST;
                                    };

                                    MultiVariant ne = flip ? risingNEFlip : risingNE;
                                    MultiVariant sw = flip ? risingSWFlip : risingSW;

                                    return switch (railShape) {
                                        case NORTH_SOUTH, EAST_WEST -> rotate(flat, facing);
                                        case ASCENDING_NORTH -> ne;
                                        case ASCENDING_SOUTH -> sw;
                                        case ASCENDING_EAST -> ne.with(BlockModelGenerators.Y_ROT_90);
                                        case ASCENDING_WEST -> sw.with(BlockModelGenerators.Y_ROT_90);
                                        default -> throw new UnsupportedOperationException("Fix you generator!");
                                    };
                                }))
                );
    }

    private static MultiVariant rotate(MultiVariant model, Direction facing) {
        return switch (facing) {
            case EAST -> model.with(BlockModelGenerators.Y_ROT_90);
            case SOUTH -> model.with(BlockModelGenerators.Y_ROT_180);
            case WEST -> model.with(BlockModelGenerators.Y_ROT_270);
            default -> model;
        };
    }

    private static MultiVariant getConveyorRailVariant(BlockModelGenerators blockModelGenerators, Block block, ModelTemplate template, int speed) {
        return BlockModelGenerators.plainVariant(blockModelGenerators.createSuffixedVariant(
                block,
                "_" + speed,
                template,
                material ->
                        new TextureMapping()
                                .put(ModTextureSlots.RAIL_WOOD, new Material(WhatWeMissed.idOf("block/conveyor_rail_%s_wood".formatted(speed <= 0 ? "off" : "on"))))
                                .put(ModTextureSlots.RAIL_CHAIN, new Material(WhatWeMissed.idOf("block/conveyor_rail_chain_" + speed)))
        ));
    }

    private static void createMinecartCopperChestItem(ItemModelGenerators itemModelGenerators, Item item) {
        ItemModel.Unbaked base = ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(item, ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked exposed = ItemModelUtils.plainModel(createFlatItemModelWithPrefix(itemModelGenerators, item, "exposed_", ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked weathered = ItemModelUtils.plainModel(createFlatItemModelWithPrefix(itemModelGenerators, item, "weathered_", ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked oxidized = ItemModelUtils.plainModel(createFlatItemModelWithPrefix(itemModelGenerators, item, "oxidized_", ModelTemplates.FLAT_ITEM));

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

    public static Identifier createFlatItemModelWithPrefix(ItemModelGenerators itemModelGenerators, final Item item, final String prefix, final ModelTemplate template) {
        return template.create(
                getItemModelLocationWithPrefix(item, prefix), TextureMapping.layer0(getItemTextureWithPrefix(item, prefix)), itemModelGenerators.modelOutput
        );
    }

    public static Identifier getItemModelLocationWithPrefix(final Item item, final String prefix) {
        Identifier key = BuiltInRegistries.ITEM.getKey(item);
        return key.withPath(path -> "item/" + prefix + path);
    }

    public static Material getItemTextureWithPrefix(final Item item, final String prefix) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        return new Material(id.withPath(path -> "item/" + prefix + path));
    }

    public static void createPistonVariant(BlockModelGenerators blockModelGenerators, final Block block, final String suffix) {
        TextureMapping commonMapping = new TextureMapping()
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(Blocks.PISTON, "_bottom"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.PISTON, "_side"));

        Material top = new Material(WhatWeMissed.idOf("block/piston_top" + suffix));
        TextureMapping textures = commonMapping.copyAndUpdate(TextureSlot.PLATFORM, top);
        MultiVariant extendedPiston = BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(Blocks.PISTON, "_base"));
        MultiVariant retracted = BlockModelGenerators.plainVariant(ModelTemplates.PISTON.create(block, textures, blockModelGenerators.modelOutput));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(BlockModelGenerators.createBooleanModelDispatch(BlockStateProperties.EXTENDED, extendedPiston, retracted)).with(BlockModelGenerators.ROTATION_FACING));

        Identifier inventory = ModelTemplates.CUBE_BOTTOM_TOP.createWithSuffix(block, "_inventory", commonMapping.copyAndUpdate(TextureSlot.TOP, top), blockModelGenerators.modelOutput);
        blockModelGenerators.registerSimpleItemModel(block, inventory);
    }

    private void createPistonHeads(BlockModelGenerators blockModelGenerators, List<PistonHeadType> types) {
        TextureMapping commonMapping = new TextureMapping()
                .put(TextureSlot.UNSTICKY, TextureMapping.getBlockTexture(Blocks.PISTON, "_top"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.PISTON, "_side"));

        PropertyDispatch.C2<MultiVariant, Boolean, PistonType> dispatch = PropertyDispatch.initial(BlockStateProperties.SHORT, BlockStateProperties.PISTON_TYPE);

        for (PistonHeadType pistonHeadType : types) {
            TextureMapping textures = commonMapping.copyAndUpdate(TextureSlot.PLATFORM, pistonHeadType.createMaterial());
            dispatch.select(
                    false,
                    pistonHeadType.pistonType(),
                    BlockModelGenerators.plainVariant(ModelTemplates.PISTON_HEAD.createWithSuffix(
                            Blocks.PISTON,
                            "_head" + pistonHeadType.suffix(),
                            textures,
                            blockModelGenerators.modelOutput
                    ))
            );
            dispatch.select(
                    true,
                    pistonHeadType.pistonType(),
                    BlockModelGenerators.plainVariant(ModelTemplates.PISTON_HEAD.createWithSuffix(
                            Blocks.PISTON,
                            "_head_short" + pistonHeadType.suffix(),
                            textures,
                            blockModelGenerators.modelOutput
                    ))
            );
        }

        blockModelGenerators.blockStateOutput
                .accept(
                        MultiVariantGenerator.dispatch(Blocks.PISTON_HEAD)
                                .with(dispatch)
                                .with(BlockModelGenerators.ROTATION_FACING)
                );
    }

    private record PistonHeadType(PistonType pistonType, String suffix, boolean vanilla) {
        public Material createMaterial() {
            Identifier id = BuiltInRegistries.BLOCK.getKey(Blocks.PISTON);
            String path = "block/" + id.getPath() + "_top" + suffix;
            return new Material(vanilla ? Identifier.withDefaultNamespace(path) : WhatWeMissed.idOf(path));
        }

        public static PistonHeadType of(PistonType pistonType, String suffix) {
            return new PistonHeadType(pistonType, suffix, false);
        }

        public static PistonHeadType ofVanilla(PistonType pistonType, String suffix) {
            return new PistonHeadType(pistonType, suffix, true);
        }
    }

    private enum DirectionalRailStates {
        FLAT,
        RISING_NE,
        RISING_SW,
        RISING_NE_FLIPPED,
        RISING_SW_FLIPPED
    }
}
