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

    /**
     * Sets the service to use. Called once by {@link me.imbanana.whatwemissed.WhatWeMissedClient#init()}.
     */
    public static void loadService(ClientRegistryService service) {
        ModClientRegistry.service = service;
    }

    /**
     * Registers the model for an entity model layer.
     */
    public static void registerEntityModelLayer(ModelLayerLocation layerLocation, Supplier<LayerDefinition> definitionSupplier) {
        service.registerEntityModelLayer(layerLocation, definitionSupplier);
    }

    /**
     * Registers a render pipeline to be compiled early, once for each render pass layout given.
     * Returns the same {@code pipeline}.
     */
    public static RenderPipeline registerStaticRenderPipeline(RenderPipeline pipeline, RenderPassLayout firstRenderPassLayout, RenderPassLayout... renderPassLayouts) {
        service.registerStaticRenderPipeline(pipeline, firstRenderPassLayout, renderPassLayouts);
        return pipeline;
    }

    /**
     * Adds a resource pack that ships inside the mod, from the {@code resourcepacks/<packId>} folder.
     */
    public static void registerBuiltInResourcepack(String packId, Component displayName, boolean required, boolean enabledByDefault) {
        service.registerBuiltInResourcepack(packId, displayName, required, enabledByDefault);
    }
}
