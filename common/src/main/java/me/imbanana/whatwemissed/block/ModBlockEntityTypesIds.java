package me.imbanana.whatwemissed.block;

import me.imbanana.whatwemissed.WhatWeMissed;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntityTypesIds {
    public static final ResourceKey<BlockEntityType<?>> COPPER_PIPE = create("copper_pipe");

    private static ResourceKey<BlockEntityType<?>> create(final String name) {
        return ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, WhatWeMissed.idOf(name));
    }
}
