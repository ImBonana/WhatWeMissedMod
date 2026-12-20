package me.imbanana.whatwemissed.services.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.function.Consumer;

/**
 * Handles and sends packets on the client, for the current mod loader.
 */
public interface ClientNetworkService {
    /**
     * Sets the code that runs on the client when this server-to-client packet arrives.
     * The packet must also be registered with {@link NetworkService#registerS2C}.
     */
    <T extends CustomPacketPayload> void registerS2CHandler(CustomPacketPayload.Type<T> payload, Consumer<T> handler);

    /**
     * Sends a packet to the server.
     */
    void sendToServer(CustomPacketPayload payload);
}
