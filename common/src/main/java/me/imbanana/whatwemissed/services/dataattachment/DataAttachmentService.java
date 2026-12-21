package me.imbanana.whatwemissed.services.dataattachment;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Lets the mod store its own data on entities, for the current mod loader.
 */
public interface DataAttachmentService {
    /**
     * Registers data that is saved on entities.
     *
     * @param id the id of the data
     * @param codec the codec used to save and load the data
     * @param streamCodec the codec used to sync the data between the server and the client, or {@code null} to not sync it
     * @param defaultValue a supplier of the starting value
     * @param <T> the type of the data
     * @return a handle to read and change the data on entities
     */
    <T> EntityAttachment<T> registerEntity(Identifier id, Codec<T> codec, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, Supplier<T> defaultValue);
}
