package me.imbanana.whatwemissed.fabric.datagen.model.util;

import me.imbanana.whatwemissed.WhatWeMissed;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureSlot;

import java.util.Optional;

public class ModModelTemplates {
    public static final ModelTemplate RAIL_RAISED_NE_FLIPPED = createBlock("template_rail_raised_ne_flipped", "_raised_ne_flipped", TextureSlot.RAIL);
    public static final ModelTemplate RAIL_RAISED_SW_FLIPPED = createBlock("template_rail_raised_sw_flipped", "_raised_sw_flipped", TextureSlot.RAIL);
    public static final ModelTemplate CONVEYOR_RAIL_RAISED_NE_FLIPPED = createBlock("template_conveyor_rail_raised_ne_flipped", "_raised_ne_flipped", ModTextureSlots.RAIL_WOOD, ModTextureSlots.RAIL_CHAIN);
    public static final ModelTemplate CONVEYOR_RAIL_RAISED_SW_FLIPPED = createBlock("template_conveyor_rail_raised_sw_flipped", "_raised_sw_flipped", ModTextureSlots.RAIL_WOOD, ModTextureSlots.RAIL_CHAIN);
    public static final ModelTemplate CONVEYOR_RAIL_FLAT = createBlock("template_conveyor_rail_flat", ModTextureSlots.RAIL_WOOD, ModTextureSlots.RAIL_CHAIN);
    public static final ModelTemplate CONVEYOR_RAIL_RAISED_NE = createBlock("template_conveyor_rail_raised_ne", "_raised_ne", ModTextureSlots.RAIL_WOOD, ModTextureSlots.RAIL_CHAIN);
    public static final ModelTemplate CONVEYOR_RAIL_RAISED_SW = createBlock("template_conveyor_rail_raised_sw", "_raised_sw", ModTextureSlots.RAIL_WOOD, ModTextureSlots.RAIL_CHAIN);
    public static final ModelTemplate WALL_POST_HORIZONTAL = createBlock("template_wall_post_horizontal", TextureSlot.WALL);
    public static final ModelTemplate WALL_SIDE_BEAM = createBlock("template_wall_side_beam", "_side_beam", TextureSlot.WALL);
    public static final ModelTemplate PIPE_CORE = createBlock("template_pipe_core", "_core", ModTextureSlots.PIPE);
    public static final ModelTemplate PIPE_CONNECTOR = createBlock("template_pipe_connector", "_connector", ModTextureSlots.PIPE);
    public static final ModelTemplate PIPE_CONNECTOR_FLIPPED = createBlock("template_pipe_connector_flipped", "_connector_flipped", ModTextureSlots.PIPE);
    public static final ModelTemplate PIPE_MOUTH =createBlock("template_pipe_mouth", "_mouth", ModTextureSlots.PIPE);
    public static final ModelTemplate PIPE_INVENTORY = createBlock("template_pipe_inventory", "_inventory", ModTextureSlots.PIPE);

    private static ModelTemplate createBlock(final String id, final String suffix, final TextureSlot... slots) {
        return new ModelTemplate(Optional.of(WhatWeMissed.idOf("block/" + id)), Optional.of(suffix), slots);
    }

    private static ModelTemplate createBlock(final String id, final TextureSlot... slots) {
        return new ModelTemplate(Optional.of(WhatWeMissed.idOf("block/" + id)), Optional.empty(), slots);
    }
}
