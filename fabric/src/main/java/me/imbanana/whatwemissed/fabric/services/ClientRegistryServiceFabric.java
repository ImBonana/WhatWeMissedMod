package me.imbanana.whatwemissed.fabric.services;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import me.imbanana.whatwemissed.WhatWeMissed;
import me.imbanana.whatwemissed.services.ClientRegistryService;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.function.Supplier;

public class ClientRegistryServiceFabric implements ClientRegistryService {
    @Override
    public void registerEntityModelLayer(ModelLayerLocation layerLocation, Supplier<LayerDefinition> definitionSupplier) {
        ModelLayerRegistry.registerModelLayer(layerLocation, definitionSupplier::get);
    }

    @Override
    public <E extends Entity> void registerEntityRenderer(EntityType<? extends E> entityType, EntityRendererProvider<E> rendererProvider) {
        EntityRenderers.register(entityType, rendererProvider);
    }

    @Override
    public void whenRegisteringEntityRenderers(Runnable action) {
        action.run();
    }

    @Override
    public void registerRenderPipeline(RenderPipeline pipeline) {
        RenderPipelines.register(pipeline);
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
