package me.imbanana.whatwemissed.fabric.event;

import me.imbanana.whatwemissed.block.ModBlocks;
import me.imbanana.whatwemissed.event.ModEvents;
import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;

public class ModEventsFabric {
    public static void init() {
        DefaultItemComponentEvents.MODIFY.register(context -> ModEvents.modifyDefaultItemComponents((item, modifyConsumer) -> context.modify(item, modifyConsumer::modify)));

        OxidizableBlocksRegistry.registerWeatheringCopperBlocks(ModBlocks.COPPER_RAIL);
        OxidizableBlocksRegistry.registerWeatheringCopperBlocks(ModBlocks.COPPER_PIPE);

        BlockTransformerHelper.registerStripping(ModBlocks.OAK_BEAM, ModBlocks.STRIPPED_OAK_BEAM);
        BlockTransformerHelper.registerStripping(ModBlocks.SPRUCE_BEAM, ModBlocks.STRIPPED_SPRUCE_BEAM);
        BlockTransformerHelper.registerStripping(ModBlocks.BIRCH_BEAM, ModBlocks.STRIPPED_BIRCH_BEAM);
        BlockTransformerHelper.registerStripping(ModBlocks.JUNGLE_BEAM, ModBlocks.STRIPPED_JUNGLE_BEAM);
        BlockTransformerHelper.registerStripping(ModBlocks.ACACIA_BEAM, ModBlocks.STRIPPED_ACACIA_BEAM);
        BlockTransformerHelper.registerStripping(ModBlocks.DARK_OAK_BEAM, ModBlocks.STRIPPED_DARK_OAK_BEAM);
        BlockTransformerHelper.registerStripping(ModBlocks.MANGROVE_BEAM, ModBlocks.STRIPPED_MANGROVE_BEAM);
        BlockTransformerHelper.registerStripping(ModBlocks.CHERRY_BEAM, ModBlocks.STRIPPED_CHERRY_BEAM);
        BlockTransformerHelper.registerStripping(ModBlocks.PALE_OAK_BEAM, ModBlocks.STRIPPED_PALE_OAK_BEAM);
        BlockTransformerHelper.registerStripping(ModBlocks.POPLAR_BEAM, ModBlocks.STRIPPED_POPLAR_BEAM);
        BlockTransformerHelper.registerStripping(ModBlocks.BAMBOO_BEAM, ModBlocks.STRIPPED_BAMBOO_BEAM);
        BlockTransformerHelper.registerStripping(ModBlocks.CRIMSON_STEM_BEAM, ModBlocks.STRIPPED_CRIMSON_STEM_BEAM);
        BlockTransformerHelper.registerStripping(ModBlocks.WARPED_STEM_BEAM, ModBlocks.STRIPPED_WARPED_STEM_BEAM);
    }
}
