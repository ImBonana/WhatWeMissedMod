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
     * If {@code streamCodec} is not {@code null}, the data is also sent to clients.
     */
    <T> EntityAttachment<T> registerEntity(Identifier id, Codec<T> codec, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, Supplier<T> defaultValue);
}
