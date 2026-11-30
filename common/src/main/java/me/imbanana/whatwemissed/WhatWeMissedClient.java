package me.imbanana.whatwemissed;

import me.imbanana.whatwemissed.entity.ModEntityModelLayers;
import me.imbanana.whatwemissed.entity.ModEntityRenderers;
import me.imbanana.whatwemissed.network.ModClientNetwork;
import me.imbanana.whatwemissed.registry.ModClientRegistry;
import me.imbanana.whatwemissed.render.ModRenderPipelines;
import me.imbanana.whatwemissed.services.ClientPlatformBootstrap;
import net.minecraft.network.chat.Component;

import java.util.ServiceLoader;

public class WhatWeMissedClient {
    public static void init() {
        ClientPlatformBootstrap services = ServiceLoader.load(ClientPlatformBootstrap.class)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No ClientPlatformBootstrap service file found"));

        ModClientNetwork.loadService(services.network());
        ModClientRegistry.loadService(services.registry());

        ModClientNetwork.registerClientHandlers();
        ModEntityModelLayers.registerModelLayers();
        ModRenderPipelines.init();
        ModClientRegistry.whenRegisteringEntityRenderers(ModEntityRenderers::registerRenderers);

        ModClientRegistry.registerBuiltInResourcepack(
                "wwm_visuals",
                Component.literal("What We Missed: Visuals"),
                false,
                false
        );
    }
}
