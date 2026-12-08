package me.imbanana.whatwemissed.registry;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import me.imbanana.whatwemissed.services.ClientRegistryService;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public class ModClientRegistry {
    private static ClientRegistryService service;

    public static void loadService(ClientRegistryService service) {
        ModClientRegistry.service = service;
    }

    public static void registerEntityModelLayer(ModelLayerLocation layerLocation, Supplier<LayerDefinition> definitionSupplier) {
        service.registerEntityModelLayer(layerLocation, definitionSupplier);
    }

    public static RenderPipeline registerStaticRenderPipeline(RenderPipeline pipeline, RenderPassLayout firstRenderPassLayout, RenderPassLayout... renderPassLayouts) {
        service.registerStaticRenderPipeline(pipeline, firstRenderPassLayout, renderPassLayouts);
        return pipeline;
    }

    public static void registerBuiltInResourcepack(String packId, Component displayName, boolean required, boolean enabledByDefault) {
        service.registerBuiltInResourcepack(packId, displayName, required, enabledByDefault);
    }
}
