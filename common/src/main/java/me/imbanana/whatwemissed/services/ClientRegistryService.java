package me.imbanana.whatwemissed.services;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

/**
 * Registers client-only content, like model layers and render pipelines, for the current mod loader.
 */
public interface ClientRegistryService {
    /**
     * Registers the model for an entity model layer.
     */
    void registerEntityModelLayer(ModelLayerLocation layerLocation, Supplier<LayerDefinition> definitionSupplier);

    /**
     * Registers a render pipeline to be compiled early, once for each render pass layout given.
     */
    void registerStaticRenderPipeline(RenderPipeline pipeline, RenderPassLayout firstRenderPassLayout, RenderPassLayout... renderPassLayouts);

    /**
     * Adds a resource pack that ships inside the mod, from the {@code resourcepacks/<packId>} folder.
     */
    void registerBuiltInResourcepack(String packId, Component displayName, boolean required, boolean enabledByDefault);
}
