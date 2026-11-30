package me.imbanana.whatwemissed.block;

import me.imbanana.whatwemissed.WhatWeMissed;
import me.imbanana.whatwemissed.block.blockentity.CopperPipeBlockEntity;
import me.imbanana.whatwemissed.registry.ModRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.List;
import java.util.Set;

public class ModBlockEntityTypes {
    public static final BlockEntityType<CopperPipeBlockEntity> COPPER_PIPE = register(ModBlockEntityTypesIds.COPPER_PIPE, CopperPipeBlockEntity::new, ModBlocks.COPPER_PIPE.asList());

    private static <T extends BlockEntity> BlockEntityType<T> register(final ResourceKey<BlockEntityType<?>> key, final BlockEntityType.BlockEntitySupplier<? extends T> factory, final Block... validBlocks) {
        Identifier id = key.identifier();
        if (validBlocks.length == 0) {
            WhatWeMissed.LOGGER.warn("Block entity type {} requires at least one valid block to be defined!", id);
        }

        BlockEntityType<T> blockEntityType = new BlockEntityType<>(factory, Set.of(validBlocks));
        ModRegistry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, key, () -> blockEntityType);
        return blockEntityType;
    }

    private static <T extends BlockEntity> BlockEntityType<T> register(ResourceKey<BlockEntityType<?>> key, BlockEntityType.BlockEntitySupplier<? extends T> factory, List<Block> validBlocks) {
        return register(key, factory, validBlocks.toArray(new Block[0]));
    }
    
    public static void init() { }
}
