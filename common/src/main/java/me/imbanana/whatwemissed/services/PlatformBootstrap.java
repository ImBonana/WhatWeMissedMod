package me.imbanana.whatwemissed.services;

import me.imbanana.whatwemissed.services.dataattachment.DataAttachmentService;
import me.imbanana.whatwemissed.services.network.NetworkService;

/**
 * Gives the common services for the current mod loader.
 * Each loader has its own version, loaded by {@link me.imbanana.whatwemissed.WhatWeMissed#init()}.
 */
public interface PlatformBootstrap {
    /**
     * Packet service used by {@link me.imbanana.whatwemissed.network.ModNetwork}.
     */
    NetworkService network();

    /**
     * Registry service used by {@link me.imbanana.whatwemissed.registry.ModRegistry}.
     */
    RegistryService registry();

    /**
     * Entity data service used by {@link me.imbanana.whatwemissed.dataattachment.ModAttachments}.
     */
    DataAttachmentService dataAttachment();

    /**
     * Gives info about the mod loader, like the config folder.
     */
    PlatformService platform();
}
