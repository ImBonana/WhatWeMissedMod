package me.imbanana.whatwemissed.neoforge.services;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import me.imbanana.whatwemissed.WhatWeMissed;
import me.imbanana.whatwemissed.services.ClientRegistryService;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

@EventBusSubscriber(modid = WhatWeMissed.MOD_ID, value = Dist.CLIENT)
public class ClientRegistryServiceNeoForge implements ClientRegistryService {
    private static final List<Consumer<EntityRenderersEvent.RegisterLayerDefinitions>> PENDING_ENTITY_MODEL_LAYERS = new ArrayList<>();
    private static final List<Consumer<EntityRenderersEvent.RegisterRenderers>> PENDING_ENTITY_RENDERERS = new ArrayList<>();
    private static final List<Runnable> ENTITY_RENDERER_HOOKS = new ArrayList<>();
    private static final List<RenderPipeline> PENDING_RENDER_PIPELINES = new ArrayList<>();
    private static final List<Consumer<AddPackFindersEvent>> PENDING_RESOURCE_PACKS = new ArrayList<>();

    @Override
    public void registerEntityModelLayer(ModelLayerLocation layerLocation, Supplier<LayerDefinition> definitionSupplier) {
        PENDING_ENTITY_MODEL_LAYERS.add(registerLayerDefinitions -> registerLayerDefinitions.registerLayerDefinition(layerLocation, definitionSupplier));
    }

    @Override
    public <E extends Entity> void registerEntityRenderer(EntityType<? extends E> entityType, EntityRendererProvider<E> rendererProvider) {
        PENDING_ENTITY_RENDERERS.add(registerRenderers -> registerRenderers.registerEntityRenderer(entityType, rendererProvider));
    }

    @Override
    public void whenRegisteringEntityRenderers(Runnable action) {
        ENTITY_RENDERER_HOOKS.add(action);
    }

    @Override
    public void registerRenderPipeline(RenderPipeline pipeline) {
        PENDING_RENDER_PIPELINES.add(pipeline);
    }

    @Override
    public void registerBuiltInResourcepack(String packId, Component displayName, boolean required, boolean enabledByDefault) {
        PENDING_RESOURCE_PACKS.add(addPackFinders -> addPackFinders.addPackFinders(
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
        PENDING_ENTITY_MODEL_LAYERS.forEach(registerLayerDefinitionsConsumer -> registerLayerDefinitionsConsumer.accept(event));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        List<Runnable> hooks = List.copyOf(ENTITY_RENDERER_HOOKS);
        ENTITY_RENDERER_HOOKS.clear();
        hooks.forEach(Runnable::run);

        PENDING_ENTITY_RENDERERS.forEach(registerRenderersConsumer -> registerRenderersConsumer.accept(event));
    }

    @SubscribeEvent
    public static void registerRenderPipelines(RegisterRenderPipelinesEvent event) {
        PENDING_RENDER_PIPELINES.forEach(event::registerPipeline);
    }

    @SubscribeEvent
    public static void registerBuiltInResourcepacks(AddPackFindersEvent event) {
        PENDING_RESOURCE_PACKS.forEach(addPackFindersConsumer -> addPackFindersConsumer.accept(event));
    }
}
