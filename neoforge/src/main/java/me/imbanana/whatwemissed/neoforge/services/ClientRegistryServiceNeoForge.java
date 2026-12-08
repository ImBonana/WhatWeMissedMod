package me.imbanana.whatwemissed.neoforge.services;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import me.imbanana.whatwemissed.WhatWeMissed;
import me.imbanana.whatwemissed.neoforge.util.RegistryManager;
import me.imbanana.whatwemissed.services.ClientRegistryService;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.util.function.Consumer;
import java.util.function.Supplier;

@EventBusSubscriber(modid = WhatWeMissed.MOD_ID, value = Dist.CLIENT)
public class ClientRegistryServiceNeoForge implements ClientRegistryService {
    private static final RegistryManager<EntityRenderersEvent.RegisterLayerDefinitions, Consumer<EntityRenderersEvent.RegisterLayerDefinitions>> ENTITY_MODEL_LAYERS_MANAGER = new RegistryManager<>();
    private static final RegistryManager<RegisterRenderPipelinesEvent, StaticRenderPipeLineEntry> STATIC_RENDER_PIPELINE_MANAGER = new RegistryManager<>();
    private static final RegistryManager<AddPackFindersEvent, Consumer<AddPackFindersEvent>> RESOURCE_PACKS_MANAGER = new RegistryManager<>();

    @Override
    public void registerEntityModelLayer(ModelLayerLocation layerLocation, Supplier<LayerDefinition> definitionSupplier) {
        ENTITY_MODEL_LAYERS_MANAGER.addToQueue(registerLayerDefinitions -> registerLayerDefinitions.registerLayerDefinition(layerLocation, definitionSupplier));
    }

    @Override
    public void registerStaticRenderPipeline(RenderPipeline pipeline, RenderPassLayout firstRenderPassLayout, RenderPassLayout... renderPassLayouts) {
        STATIC_RENDER_PIPELINE_MANAGER.addToQueue(new StaticRenderPipeLineEntry(pipeline, Lists.asList(firstRenderPassLayout, renderPassLayouts).toArray(RenderPassLayout[]::new)));
    }

    @Override
    public void registerBuiltInResourcepack(String packId, Component displayName, boolean required, boolean enabledByDefault) {
        RESOURCE_PACKS_MANAGER.addToQueue(addPackFinders -> addPackFinders.addPackFinders(
                WhatWeMissed.idOf("resourcepacks/" + packId),
                PackType.CLIENT_RESOURCES,
                displayName,
                PackSource.BUILT_IN,
                required,
                Pack.Position.TOP
        ));
    }

    @SubscribeEvent
    public static void registerLayerDefinition(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ENTITY_MODEL_LAYERS_MANAGER.processQueue(event);
    }

    @SubscribeEvent
    public static void registerRenderPipelines(RegisterRenderPipelinesEvent event) {
        STATIC_RENDER_PIPELINE_MANAGER.processRegistry(event);
    }

    @SubscribeEvent
    public static void registerBuiltInResourcepacks(AddPackFindersEvent event) {
        RESOURCE_PACKS_MANAGER.processRegistry(event);
    }

    record StaticRenderPipeLineEntry(RenderPipeline pipeline, RenderPassLayout... renderPassLayouts) implements Consumer<RegisterRenderPipelinesEvent> {
        @Override
        public void accept(RegisterRenderPipelinesEvent event) {
            event.registerStaticPipeline(this.pipeline, this.renderPassLayouts);
        }
    }
}
