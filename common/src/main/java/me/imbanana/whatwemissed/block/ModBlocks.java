package me.imbanana.whatwemissed.block;

import me.imbanana.whatwemissed.block.custom.*;
import me.imbanana.whatwemissed.registry.ModRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class ModBlocks {
    private static final Map<Block, Block> WOOD_BEAMS = new LinkedHashMap<>();

    public static final Block DEBUG_REDSTONE_SIGNAL = registerWithItem(ModBlockItemIds.DEBUG_REDSTONE_SIGNAL, RedstoneSignalBlock::new, BlockBehaviour.Properties.of()
            .mapColor(MapColor.FIRE)
            .strength(5.0F, 6.0F)
            .sound(BlockSoundSets.METAL)
            .isRedstoneConductor((state, level, pos) -> false)
    );

    public static final WeatheringCopperCollection<Block> COPPER_RAIL = WeatheringCopperCollection.registerBlocks(
            ModBlockItemIds.COPPER_RAIL, ModBlocks::registerWithItem, CopperRailBlock::new, WeatheringCopperRailBlock::new, state -> {
                BlockBehaviour.Properties properties = BlockBehaviour.Properties.of();
                MapColor mapColor = switch (state) {
                    case UNAFFECTED -> MapColor.COLOR_ORANGE;
                    case EXPOSED -> MapColor.TERRACOTTA_LIGHT_GRAY;
                    case WEATHERED -> MapColor.WARPED_STEM;
                    case OXIDIZED -> MapColor.WARPED_NYLIUM;
                };

                return properties
                        .mapColor(mapColor)
                        .noCollision()
                        .strength(0.7f)
                        .sound(BlockSoundSets.COPPER);
            }
    );
    public static final WeatheringCopperCollection<Block> COPPER_PIPE = WeatheringCopperCollection.registerBlocks(
            ModBlockItemIds.COPPER_PIPE, ModBlocks::registerWithItem, CopperPipeBlock::new, WeatheringCopperPipeBlock::new, state -> {
                BlockBehaviour.Properties properties = BlockBehaviour.Properties.of();
                MapColor mapColor = switch (state) {
                    case UNAFFECTED -> MapColor.COLOR_ORANGE;
                    case EXPOSED -> MapColor.TERRACOTTA_LIGHT_GRAY;
                    case WEATHERED -> MapColor.WARPED_STEM;
                    case OXIDIZED -> MapColor.WARPED_NYLIUM;
                };

                return properties
                        .mapColor(mapColor)
                        .requiresCorrectToolForDrops()
                        .strength(3.0F, 6.0F)
                        .sound(BlockSoundSets.COPPER);
            }
    );
    public static final Block RAIL_JUNCTION = registerWithItem(
            ModBlockItemIds.RAIL_JUNCTION, RailJunctionBlock::new, BlockBehaviour.Properties.of().noCollision().strength(0.7F).sound(BlockSoundSets.METAL)
    );
    public static final Block DIRECTOR_RAIL = registerWithItem(
            ModBlockItemIds.DIRECTOR_RAIL, DirectorRailBlock::new, BlockBehaviour.Properties.of().noCollision().strength(0.7F).sound(BlockSoundSets.METAL)
    );
    public static final Block CONVEYOR_RAIL = registerWithItem(
            ModBlockItemIds.CONVEYOR_RAIL, ConveyorRailBlock::new, BlockBehaviour.Properties.of().noCollision().strength(0.7F).sound(BlockSoundSets.METAL)
    );
    public static final Block TACKY_PISTON = registerWithItem(ModBlockItemIds.TACKY_PISTON, TackyPistonBlock::new, Blocks.pistonProperties());
    public static final Block OAK_BEAM = registerWoodBeam(ModBlockItemIds.OAK_BEAM, Blocks.OAK_LOG);
    public static final Block STRIPPED_OAK_BEAM = registerWoodBeam(ModBlockItemIds.STRIPPED_OAK_BEAM, Blocks.STRIPPED_OAK_LOG);
    public static final Block SPRUCE_BEAM = registerWoodBeam(ModBlockItemIds.SPRUCE_BEAM, Blocks.SPRUCE_LOG);
    public static final Block STRIPPED_SPRUCE_BEAM = registerWoodBeam(ModBlockItemIds.STRIPPED_SPRUCE_BEAM, Blocks.STRIPPED_SPRUCE_LOG);
    public static final Block BIRCH_BEAM = registerWoodBeam(ModBlockItemIds.BIRCH_BEAM, Blocks.BIRCH_LOG);
    public static final Block STRIPPED_BIRCH_BEAM = registerWoodBeam(ModBlockItemIds.STRIPPED_BIRCH_BEAM, Blocks.STRIPPED_BIRCH_LOG);
    public static final Block JUNGLE_BEAM = registerWoodBeam(ModBlockItemIds.JUNGLE_BEAM, Blocks.JUNGLE_LOG);
    public static final Block STRIPPED_JUNGLE_BEAM = registerWoodBeam(ModBlockItemIds.STRIPPED_JUNGLE_BEAM, Blocks.STRIPPED_JUNGLE_LOG);
    public static final Block ACACIA_BEAM = registerWoodBeam(ModBlockItemIds.ACACIA_BEAM, Blocks.ACACIA_LOG);
    public static final Block STRIPPED_ACACIA_BEAM = registerWoodBeam(ModBlockItemIds.STRIPPED_ACACIA_BEAM, Blocks.STRIPPED_ACACIA_LOG);
    public static final Block DARK_OAK_BEAM = registerWoodBeam(ModBlockItemIds.DARK_OAK_BEAM, Blocks.DARK_OAK_LOG);
    public static final Block STRIPPED_DARK_OAK_BEAM = registerWoodBeam(ModBlockItemIds.STRIPPED_DARK_OAK_BEAM, Blocks.STRIPPED_DARK_OAK_LOG);
    public static final Block MANGROVE_BEAM = registerWoodBeam(ModBlockItemIds.MANGROVE_BEAM, Blocks.MANGROVE_LOG);
    public static final Block STRIPPED_MANGROVE_BEAM = registerWoodBeam(ModBlockItemIds.STRIPPED_MANGROVE_BEAM, Blocks.STRIPPED_MANGROVE_LOG);
    public static final Block CHERRY_BEAM = registerWoodBeam(ModBlockItemIds.CHERRY_BEAM, Blocks.CHERRY_LOG);
    public static final Block STRIPPED_CHERRY_BEAM = registerWoodBeam(ModBlockItemIds.STRIPPED_CHERRY_BEAM, Blocks.STRIPPED_CHERRY_LOG);
    public static final Block PALE_OAK_BEAM = registerWoodBeam(ModBlockItemIds.PALE_OAK_BEAM, Blocks.PALE_OAK_LOG);
    public static final Block STRIPPED_PALE_OAK_BEAM = registerWoodBeam(ModBlockItemIds.STRIPPED_PALE_OAK_BEAM, Blocks.STRIPPED_PALE_OAK_LOG);
    public static final Block POPLAR_BEAM = registerWoodBeam(ModBlockItemIds.POPLAR_BEAM, Blocks.POPLAR_LOG);
    public static final Block STRIPPED_POPLAR_BEAM = registerWoodBeam(ModBlockItemIds.STRIPPED_POPLAR_BEAM, Blocks.STRIPPED_POPLAR_LOG);
    public static final Block BAMBOO_BEAM = registerWoodBeam(ModBlockItemIds.BAMBOO_BEAM, Blocks.BAMBOO_BLOCK);
    public static final Block STRIPPED_BAMBOO_BEAM = registerWoodBeam(ModBlockItemIds.STRIPPED_BAMBOO_BEAM, Blocks.STRIPPED_BAMBOO_BLOCK);
    public static final Block CRIMSON_STEM_BEAM = registerWoodBeam(ModBlockItemIds.CRIMSON_STEM_BEAM, Blocks.CRIMSON_STEM);
    public static final Block STRIPPED_CRIMSON_STEM_BEAM = registerWoodBeam(ModBlockItemIds.STRIPPED_CRIMSON_STEM_BEAM, Blocks.STRIPPED_CRIMSON_STEM);
    public static final Block WARPED_STEM_BEAM = registerWoodBeam(ModBlockItemIds.WARPED_STEM_BEAM, Blocks.WARPED_STEM);
    public static final Block STRIPPED_WARPED_STEM_BEAM = registerWoodBeam(ModBlockItemIds.STRIPPED_WARPED_STEM_BEAM, Blocks.STRIPPED_WARPED_STEM);


    private static Supplier<Block> register(ResourceKey<Block> id, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        return ModRegistry.register(BuiltInRegistries.BLOCK, id, () -> factory.apply(properties.setId(id)));
    }

    private static Block registerWithItem(BlockItemId id, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        Block block = factory.apply(properties.setId(id.block()));

        ModRegistry.register(BuiltInRegistries.BLOCK, id.block(), () -> block);
        ModRegistry.register(BuiltInRegistries.ITEM, id.item(), () ->
                new BlockItem(
                        block,
                        new Item.Properties()
                                .useBlockDescriptionPrefix()
                                .setId(id.item())
                )
        );

        return block;
    }

    private static Block registerWoodBeam(final BlockItemId id, final Block base) {
        Block wall = registerBeam(id, base);
        WOOD_BEAMS.put(wall, base);
        return wall;
    }

    private static Block registerBeam(final BlockItemId id, final Block base) {
        return registerWithItem(id, BeamBlock::new, BlockBehaviour.Properties.ofFullCopy(base).mapColor(base.defaultMapColor()).forceSolidOn());
    }

    public static Map<Block, Block> woodWalls() {
        return Collections.unmodifiableMap(WOOD_BEAMS);
    }

    public static void init() { }
}
