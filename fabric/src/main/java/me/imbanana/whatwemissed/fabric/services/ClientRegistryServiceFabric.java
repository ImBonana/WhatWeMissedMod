package me.imbanana.whatwemissed.fabric.services;

import com.mojang.blaze3d.pipeline.PipelineCache;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import me.imbanana.whatwemissed.WhatWeMissed;
import me.imbanana.whatwemissed.services.ClientRegistryService;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.fabric.api.resource.v1.reloader.ResourceReloaderKeys;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ClientRegistryServiceFabric implements ClientRegistryService {
    private static final Identifier PIPELINE_WARMUP = WhatWeMissed.idOf("pipeline_warmup");
    private static final List<PipelineCache.Key> STATIC_PIPELINES = new ArrayList<>();

    static {
        ResourceLoader resourceLoader = ResourceLoader.get(PackType.CLIENT_RESOURCES);
        resourceLoader.registerReloadListener(PIPELINE_WARMUP, (ResourceManagerReloadListener) resourceManager ->
                STATIC_PIPELINES.forEach(key -> RenderSystem.getCompiledPipeline(key.pipeline(), key.subpass()))
        );
        resourceLoader.addListenerOrdering(ResourceReloaderKeys.Client.SHADERS, PIPELINE_WARMUP);
    }

    @Override
    public void registerEntityModelLayer(ModelLayerLocation layerLocation, Supplier<LayerDefinition> definitionSupplier) {
        ModelLayerRegistry.registerModelLayer(layerLocation, definitionSupplier::get);
    }

    @Override
    public void registerStaticRenderPipeline(RenderPipeline pipeline, RenderPassLayout firstRenderPassLayout, RenderPassLayout... renderPassLayouts) {
        STATIC_PIPELINES.add(new PipelineCache.Key(pipeline, firstRenderPassLayout.subpass(0)));
        for (RenderPassLayout renderPassLayout : renderPassLayouts) {
            STATIC_PIPELINES.add(new PipelineCache.Key(pipeline, renderPassLayout.subpass(0)));
        }
    }

    @Override
    public void registerBuiltInResourcepack(String packId, Component displayName, boolean required, boolean enabledByDefault) {
        ResourceLoader.registerBuiltinPack(
                WhatWeMissed.idOf(packId),
                FabricLoader.getInstance().getModContainer(WhatWeMissed.MOD_ID).orElseThrow(),
                displayName,
                required
                        ? PackActivationType.ALWAYS_ENABLED
                        : (enabledByDefault
                            ? PackActivationType.DEFAULT_ENABLED
                            : PackActivationType.NORMAL
                        )
        );
    }
}
