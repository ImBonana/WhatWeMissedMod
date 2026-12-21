package me.imbanana.whatwemissed.registry;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import me.imbanana.whatwemissed.services.ClientRegistryService;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

/**
 * Static helper for registering client-only content.
 * Calls the {@link ClientRegistryService} of the current mod loader.
 */
public class ModClientRegistry {
    private static ClientRegistryService service;

    public static void loadService(ClientRegistryService service) {
        ModClientRegistry.service = service;
    }

    /**
     * Registers the model for an entity model layer.
     *
     * @param layerLocation the model layer to register
     * @param definitionSupplier a supplier of the model for the layer
     */
    public static void registerEntityModelLayer(ModelLayerLocation layerLocation, Supplier<LayerDefinition> definitionSupplier) {
        service.registerEntityModelLayer(layerLocation, definitionSupplier);
    }

    /**
     * Registers a render pipeline to be compiled early, once for each render pass layout given.
     *
     * @param pipeline the pipeline to register
     * @param firstRenderPassLayout the first render pass layout to compile it for
     * @param renderPassLayouts more render pass layouts to compile it for
     * @return the same {@code pipeline}
     */
    public static RenderPipeline registerStaticRenderPipeline(RenderPipeline pipeline, RenderPassLayout firstRenderPassLayout, RenderPassLayout... renderPassLayouts) {
        service.registerStaticRenderPipeline(pipeline, firstRenderPassLayout, renderPassLayouts);
        return pipeline;
    }

    /**
     * Adds a resource pack that ships inside the mod, from the {@code resourcepacks/<packId>} folder.
     *
     * @param packId the name of the pack's folder
     * @param displayName the name shown in the resource pack menu
     * @param required whether the pack is always on and can't be turned off
     * @param enabledByDefault whether the pack starts turned on. Not supported on NeoForge
     */
    public static void registerBuiltInResourcepack(String packId, Component displayName, boolean required, boolean enabledByDefault) {
        service.registerBuiltInResourcepack(packId, displayName, required, enabledByDefault);
    }
}
