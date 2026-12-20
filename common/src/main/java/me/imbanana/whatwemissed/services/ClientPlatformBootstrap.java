package me.imbanana.whatwemissed.services;

import me.imbanana.whatwemissed.services.network.ClientNetworkService;

/**
 * Gives the client services for the current mod loader.
 * Each loader has its own version, loaded by {@link me.imbanana.whatwemissed.WhatWeMissedClient#init()}.
 */
public interface ClientPlatformBootstrap {
    /**
     * Client packet service used by {@link me.imbanana.whatwemissed.network.ModClientNetwork}.
     */
    ClientNetworkService network();

    /**
     * Client registry service used by {@link me.imbanana.whatwemissed.registry.ModClientRegistry}.
     */
    ClientRegistryService registry();
}
