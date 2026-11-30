package me.imbanana.whatwemissed.fabric.datagen.model;

import me.imbanana.whatwemissed.block.custom.CopperPipeBlock;
import me.imbanana.whatwemissed.fabric.datagen.model.util.ModModelTemplates;
import me.imbanana.whatwemissed.fabric.datagen.model.util.ModTextureSlots;
import me.imbanana.whatwemissed.fabric.datagen.model.util.ModelProviderHelper;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.block.dispatch.multipart.CombinedCondition;
import net.minecraft.client.renderer.block.dispatch.multipart.Condition;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PipeModelProviderHelper {
    private static final List<Direction> PIPE_CORE_DIRECTIONS = List.of(Direction.NORTH, Direction.EAST, Direction.UP);

    static void createPipe(BlockModelGenerators blockModelGenerators, Block block, Block textureProvider) {
        TextureMapping texture = TextureMapping.singleSlot(ModTextureSlots.PIPE, TextureMapping.getBlockTexture(textureProvider));
        MultiVariant core = BlockModelGenerators.plainVariant(ModModelTemplates.PIPE_CORE.create(block, texture, blockModelGenerators.modelOutput));
        MultiVariant connector = BlockModelGenerators.plainVariant(ModModelTemplates.PIPE_CONNECTOR.create(block, texture, blockModelGenerators.modelOutput));
        MultiVariant connectorFlipped = BlockModelGenerators.plainVariant(ModModelTemplates.PIPE_CONNECTOR_FLIPPED.create(block, texture, blockModelGenerators.modelOutput));
        MultiVariant mouth = BlockModelGenerators.plainVariant(ModModelTemplates.PIPE_MOUTH.create(block, texture, blockModelGenerators.modelOutput));

        blockModelGenerators.blockStateOutput.accept(createPipeDefinition(block, core, connector, connectorFlipped, mouth));
        blockModelGenerators.registerSimpleItemModel(block, ModModelTemplates.PIPE_INVENTORY.create(block, texture, blockModelGenerators.modelOutput));
    }

    private static BlockModelDefinitionGenerator createPipeDefinition(final Block block, final MultiVariant core, final MultiVariant connector, final MultiVariant connectorFlipped, final MultiVariant mouth) {
        MultiPartGenerator generator = withPipeCore(MultiPartGenerator.multiPart(block), core);

        for (Map.Entry<Direction, BooleanProperty> entry : CopperPipeBlock.PIPE_BY_DIRECTION.entrySet()) {
            CopperPipeBlock.PipeOpening pipeOpening = CopperPipeBlock.PipeOpening.fromDirection(entry.getKey());

            generator = generator.with(
                    BlockModelGenerators.condition()
                            .term(entry.getValue(), true)
                            .negatedTerm(CopperPipeBlock.OPENING, pipeOpening),
                    ModelProviderHelper.rotate(PIPE_CORE_DIRECTIONS.contains(entry.getKey()) ? connector : connectorFlipped, entry.getKey())
            ).with(
                    BlockModelGenerators.condition().term(CopperPipeBlock.OPENING, pipeOpening),
                    ModelProviderHelper.rotate(mouth, entry.getKey())
            );
        }

        return generator;
    }

    private static MultiPartGenerator withPipeCore(MultiPartGenerator generator, final MultiVariant core) {
        List<Condition> noPreviousMatch = new ArrayList<>();

        for (Direction direction : PIPE_CORE_DIRECTIONS) {
            BooleanProperty front = CopperPipeBlock.PIPE_BY_DIRECTION.get(direction);
            BooleanProperty back = CopperPipeBlock.PIPE_BY_DIRECTION.get(direction.getOpposite());

            generator = generator.with(
                    ModelProviderHelper.allOf(noPreviousMatch, BlockModelGenerators.condition().term(front, true).term(back, true).build()),
                    ModelProviderHelper.rotateUpright(core, direction)
            );
            noPreviousMatch.add(BlockModelGenerators.or(
                    BlockModelGenerators.condition().term(front, false),
                    BlockModelGenerators.condition().term(back, false)
            ));
        }

        for (Direction direction : PIPE_CORE_DIRECTIONS) {
            BooleanProperty front = CopperPipeBlock.PIPE_BY_DIRECTION.get(direction);
            BooleanProperty back = CopperPipeBlock.PIPE_BY_DIRECTION.get(direction.getOpposite());

            generator = generator.with(
                    ModelProviderHelper.allOf(noPreviousMatch, BlockModelGenerators.or(
                            BlockModelGenerators.condition().term(front, true),
                            BlockModelGenerators.condition().term(back, true)
                    )),
                    ModelProviderHelper.rotateUpright(core, direction)
            );
            noPreviousMatch.add(BlockModelGenerators.condition().term(front, false).term(back, false).build());
        }

        return generator.with(new CombinedCondition(CombinedCondition.Operation.AND, noPreviousMatch), core);
    }
}
