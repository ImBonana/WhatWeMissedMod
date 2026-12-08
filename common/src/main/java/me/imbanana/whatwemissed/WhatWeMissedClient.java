package me.imbanana.whatwemissed;

import me.imbanana.whatwemissed.entity.ModEntityModelLayers;
import me.imbanana.whatwemissed.entity.ModEntityRenderers;
import me.imbanana.whatwemissed.network.ModClientNetwork;
import me.imbanana.whatwemissed.registry.ModClientRegistry;
import me.imbanana.whatwemissed.registry.ModRegistry;
import me.imbanana.whatwemissed.render.ModRenderPipelines;
import me.imbanana.whatwemissed.screen.ModScreens;
import me.imbanana.whatwemissed.services.ClientPlatformBootstrap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackResources;

import java.util.ServiceLoader;

public class WhatWeMissedClient {
    public static final String RESOURCE_PACK_ID = "wwm_visuals";

    public static void init() {
        ClientPlatformBootstrap services = ServiceLoader.load(ClientPlatformBootstrap.class)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No ClientPlatformBootstrap service file found"));

        ModClientNetwork.loadService(services.network());
        ModClientRegistry.loadService(services.registry());

        ModClientNetwork.registerClientHandlers();
        ModEntityModelLayers.registerModelLayers();
        ModRenderPipelines.init();

        // Service should be loaded
        ModRegistry.whenRegistering(ClientRegistries.MENU_SCREEN, ModScreens::init);
        ModRegistry.whenRegistering(ClientRegistries.ENTITY_RENDERER, ModEntityRenderers::init);

        ModClientRegistry.registerBuiltInResourcepack(
                RESOURCE_PACK_ID,
                Component.literal("What We Missed: Visuals"),
                false,
                true
        );
    }

    public static boolean isResourcePackLoaded() {
        return Minecraft.getInstance().getResourceManager().listPacks()
                .map(PackResources::packId)
                .anyMatch(id -> id.contains(WhatWeMissed.MOD_ID + ":") && id.endsWith(RESOURCE_PACK_ID));
    }
}
