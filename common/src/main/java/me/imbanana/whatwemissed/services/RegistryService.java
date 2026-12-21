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
     *
     * @param registry the registry to add the value to
     * @param id the id to register the value under
     * @param factory a supplier that creates the value
     * @param <T> the type of the registry
     * @param <R> the type of the value
     * @return a supplier that gives the value once it is registered
     */
    <T, R extends T> Supplier<R> register(Registry<T> registry, Identifier id, Supplier<R> factory);

    /**
     * Same as {@link #register(Registry, Identifier, Supplier)}, but uses a {@link ResourceKey} instead of an id.
     *
     * @param registry the registry to add the value to
     * @param key the key to register the value under
     * @param factory a supplier that creates the value
     * @param <T> the type of the registry
     * @param <R> the type of the value
     * @return a supplier that gives the value once it is registered
     */
    <T, R extends T> Supplier<R> register(Registry<T> registry, ResourceKey<T> key, Supplier<R> factory);

    /**
     * Runs {@code action} when the registry for {@code registryKey} is ready for new entries.
     * On Fabric it runs right away, on NeoForge it waits for the registry event.
     *
     * @param registryKey the key of the registry to wait for
     * @param action the code to run
     */
    void whenRegistering(ResourceKey<? extends Registry<?>> registryKey, Runnable action);
}
