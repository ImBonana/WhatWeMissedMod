package me.imbanana.whatwemissed.block;

import me.imbanana.whatwemissed.WhatWeMissed;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.WeatheringCopperCollection;

public class ModBlockItemIds {
    public static final BlockItemId DEBUG_REDSTONE_SIGNAL = create("redstone_signal");
    public static final WeatheringCopperCollection<BlockItemId> COPPER_RAIL = createSimpleCopper("copper_rail");
    public static final WeatheringCopperCollection<BlockItemId> COPPER_PIPE = createSimpleCopper("copper_pipe");
    public static final BlockItemId RAIL_JUNCTION = create("rail_junction");
    public static final BlockItemId DIRECTOR_RAIL = create("director_rail");
    public static final BlockItemId CONVEYOR_RAIL = create("conveyor_rail");
    public static final BlockItemId TACKY_PISTON = create("tacky_piston");
    public static final BlockItemId OAK_BEAM = create("oak_beam");
    public static final BlockItemId STRIPPED_OAK_BEAM = create("stripped_oak_beam");
    public static final BlockItemId SPRUCE_BEAM = create("spruce_beam");
    public static final BlockItemId STRIPPED_SPRUCE_BEAM = create("stripped_spruce_beam");
    public static final BlockItemId BIRCH_BEAM = create("birch_beam");
    public static final BlockItemId STRIPPED_BIRCH_BEAM = create("stripped_birch_beam");
    public static final BlockItemId JUNGLE_BEAM = create("jungle_beam");
    public static final BlockItemId STRIPPED_JUNGLE_BEAM = create("stripped_jungle_beam");
    public static final BlockItemId ACACIA_BEAM = create("acacia_beam");
    public static final BlockItemId STRIPPED_ACACIA_BEAM = create("stripped_acacia_beam");
    public static final BlockItemId DARK_OAK_BEAM = create("dark_oak_beam");
    public static final BlockItemId STRIPPED_DARK_OAK_BEAM = create("stripped_dark_oak_beam");
    public static final BlockItemId MANGROVE_BEAM = create("mangrove_beam");
    public static final BlockItemId STRIPPED_MANGROVE_BEAM = create("stripped_mangrove_beam");
    public static final BlockItemId CHERRY_BEAM = create("cherry_beam");
    public static final BlockItemId STRIPPED_CHERRY_BEAM = create("stripped_cherry_beam");
    public static final BlockItemId PALE_OAK_BEAM = create("pale_oak_beam");
    public static final BlockItemId STRIPPED_PALE_OAK_BEAM = create("stripped_pale_oak_beam");
    public static final BlockItemId POPLAR_BEAM = create("poplar_beam");
    public static final BlockItemId STRIPPED_POPLAR_BEAM = create("stripped_poplar_beam");
    public static final BlockItemId BAMBOO_BEAM = create("bamboo_beam");
    public static final BlockItemId STRIPPED_BAMBOO_BEAM = create("stripped_bamboo_beam");
    public static final BlockItemId CRIMSON_STEM_BEAM = create("crimson_stem_beam");
    public static final BlockItemId STRIPPED_CRIMSON_STEM_BEAM = create("stripped_crimson_stem_beam");
    public static final BlockItemId WARPED_STEM_BEAM = create("warped_stem_beam");
    public static final BlockItemId STRIPPED_WARPED_STEM_BEAM = create("stripped_warped_stem_beam");

    private static BlockItemId create(String name) {
        Identifier id = WhatWeMissed.idOf(name);
        return BlockItemId.create(id, id);
    }

    private static WeatheringCopperCollection<BlockItemId> createSimpleCopper(final String baseName) {
        return WeatheringCopperCollection.prefixWithState(WeatheringCopperCollection.create(baseName)).map(ModBlockItemIds::create);
    }
}
