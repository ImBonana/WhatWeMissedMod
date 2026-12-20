package me.imbanana.whatwemissed.network;

import me.imbanana.whatwemissed.services.network.ClientNetworkService;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Static helper for packets on the client.
 * Calls the {@link ClientNetworkService} of the current mod loader.
 */
public class ModClientNetwork {
    private static ClientNetworkService service;

    /**
     * Sets the client code for the mod's server-to-client packets.
     */
    public static void registerClientHandlers() {

    }

    /**
     * Sends a packet to the server.
     */
    public static void sendToServer(CustomPacketPayload payload) {
        service.sendToServer(payload);
    }

    /**
     * Sets the service to use. Called once by {@link me.imbanana.whatwemissed.WhatWeMissedClient#init()}.
     */
    public static void loadService(ClientNetworkService impl) {
        ModClientNetwork.service = impl;
    }
}
