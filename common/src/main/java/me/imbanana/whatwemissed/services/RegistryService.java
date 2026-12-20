package me.imbanana.whatwemissed.services;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

/**
 * Registers game content, like blocks and items, for the current mod loader.
 */
public interface RegistryService {
    /**
     * Registers the value made by {@code factory} under {@code id}.
     * The returned supplier gives the value once it is registered.
     */
    <T, R extends T> Supplier<R> register(Registry<T> registry, Identifier id, Supplier<R> factory);

    /**
     * Same as {@link #register(Registry, Identifier, Supplier)}, but uses a {@link ResourceKey} instead of an id.
     */
    <T, R extends T> Supplier<R> register(Registry<T> registry, ResourceKey<T> key, Supplier<R> factory);

    /**
     * Runs {@code action} when the registry for {@code registryKey} is ready for new entries.
     * On Fabric it runs right away, on NeoForge it waits for the registry event.
     */
    void whenRegistering(ResourceKey<? extends Registry<?>> registryKey, Runnable action);
}
