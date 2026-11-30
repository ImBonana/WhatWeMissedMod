package me.imbanana.whatwemissed.fabric.datagen.model;

import me.imbanana.whatwemissed.WhatWeMissed;
import me.imbanana.whatwemissed.fabric.datagen.model.util.ModelProviderHelper;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.PistonType;

import java.util.List;
import java.util.function.BiConsumer;

public class PistonModelProviderHelper {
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

    static void createPistonHeads(BlockModelGenerators blockModelGenerators, List<PistonHeadType> types) {
        TextureMapping commonMapping = new TextureMapping()
                .put(TextureSlot.UNSTICKY, TextureMapping.getBlockTexture(Blocks.PISTON, "_top"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.PISTON, "_side"));

        PropertyDispatch.C2<MultiVariant, Boolean, PistonType> dispatch = PropertyDispatch.initial(BlockStateProperties.SHORT, BlockStateProperties.PISTON_TYPE);

        for (PistonHeadType pistonHeadType : types) {
            TextureMapping textures = commonMapping.copyAndUpdate(TextureSlot.PLATFORM, pistonHeadType.createMaterial());
            BiConsumer<Identifier, ModelInstance> output = pistonHeadType.vanilla() ? (ignore, ignoreMeToo) -> {} : blockModelGenerators.modelOutput;

            dispatch.select(
                    false,
                    pistonHeadType.pistonType(),
                    BlockModelGenerators.plainVariant(pistonHeadType.createModel(
                            ModelTemplates.PISTON_HEAD,
                            "_head",
                            textures,
                            output
                    ))
            );
            dispatch.select(
                    true,
                    pistonHeadType.pistonType(),
                    BlockModelGenerators.plainVariant(pistonHeadType.createModel(
                            ModelTemplates.PISTON_HEAD,
                            "_head_short",
                            textures,
                            output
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

    record PistonHeadType(PistonType pistonType, String suffix, boolean vanilla) {
        public Material createMaterial() {
            Identifier id = BuiltInRegistries.BLOCK.getKey(Blocks.PISTON);
            String path = "block/" + id.getPath() + "_top" + suffix;
            return new Material(vanilla ? Identifier.withDefaultNamespace(path) : WhatWeMissed.idOf(path));
        }

        public Identifier createModel(ModelTemplate template, String name, TextureMapping textures, BiConsumer<Identifier, ModelInstance> output) {
            return wrapModelLocation(template.createWithSuffix(
                    Blocks.PISTON,
                    name + suffix,
                    textures,
                    (id, model) -> output.accept(wrapModelLocation(id), model)
            ));
        }

        private Identifier wrapModelLocation(Identifier id) {
            return ModelProviderHelper.wrapWithModIdIf(id, "", () -> !vanilla);
        }

        public static PistonHeadType of(PistonType pistonType, String suffix) {
            return new PistonHeadType(pistonType, suffix, false);
        }

        public static PistonHeadType ofVanilla(PistonType pistonType, String suffix) {
            return new PistonHeadType(pistonType, suffix, true);
        }
    }
}
