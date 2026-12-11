package me.imbanana.whatwemissed;

import me.imbanana.whatwemissed.block.ModBlockEntityTypes;
import me.imbanana.whatwemissed.block.ModBlocks;
import me.imbanana.whatwemissed.config.ModConfig;
import me.imbanana.whatwemissed.dataattachment.ModAttachments;
import me.imbanana.whatwemissed.dataattachment.ModDataAttachmentTypes;
import me.imbanana.whatwemissed.entity.ModEntityTypes;
import me.imbanana.whatwemissed.item.ModCreativeTabs;
import me.imbanana.whatwemissed.item.ModDataComponents;
import me.imbanana.whatwemissed.item.ModItems;
import me.imbanana.whatwemissed.network.ModNetwork;
import me.imbanana.whatwemissed.registry.ModRegistry;
import me.imbanana.whatwemissed.screen.ModMenuTypes;
import me.imbanana.whatwemissed.services.PlatformBootstrap;
import me.imbanana.whatwemissed.services.PlatformService;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ServiceLoader;

public final class WhatWeMissed {
    public static final String MOD_ID = "what_we_missed";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static PlatformService platformService = null;

    public static void init() {
        PlatformBootstrap services = ServiceLoader.load(PlatformBootstrap.class)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No PlatformBootstrap service file found"));

        platformService = services.platform();
        ModConfig.HANDLER.load();

        ModNetwork.loadService(services.network());
        ModRegistry.loadService(services.registry());
        ModAttachments.loadService(services.dataAttachment());

        ModNetwork.registerPayloads();
        ModDataAttachmentTypes.init();

        ModRegistry.whenRegistering(Registries.MENU, ModMenuTypes::init);
        ModRegistry.whenRegistering(Registries.DATA_COMPONENT_TYPE, ModDataComponents::init);
        ModRegistry.whenRegistering(Registries.ENTITY_TYPE, ModEntityTypes::init);
        ModRegistry.whenRegistering(Registries.ITEM, ModItems::init);
        ModRegistry.whenRegistering(Registries.BLOCK, ModBlocks::init);
        ModRegistry.whenRegistering(Registries.BLOCK_ENTITY_TYPE, ModBlockEntityTypes::init);
        ModRegistry.whenRegistering(Registries.CREATIVE_MODE_TAB, ModCreativeTabs::init);
    }

    public static Identifier idOf(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static PlatformService platform() {
        return platformService;
    }
}
