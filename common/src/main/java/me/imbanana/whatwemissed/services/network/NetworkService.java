package me.imbanana.whatwemissed.services.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.BiConsumer;

/**
 * Registers packets and sends them from the server, for the current mod loader.
 */
public interface NetworkService {
    /**
     * Registers a packet sent from client to server, and the code that handles it on the server.
     */
    <T extends CustomPacketPayload> void registerC2S(CustomPacketPayload.Type<T> payload, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler);

    /**
     * Registers a packet sent from server to client.
     * Its client code is set with {@link ClientNetworkService#registerS2CHandler}.
     */
    <T extends CustomPacketPayload> void registerS2C(CustomPacketPayload.Type<T> payload, StreamCodec<? super RegistryFriendlyByteBuf, T> codec);

    /**
     * Sends a packet to {@code player}.
     */
    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);
}
