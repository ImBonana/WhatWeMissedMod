package me.imbanana.whatwemissed.registry;

import me.imbanana.whatwemissed.services.RegistryService;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

/**
 * Static helper for registering game content.
 * Calls the {@link RegistryService} of the current mod loader.
 */
public class ModRegistry {
    private static RegistryService service;

    public static void loadService(RegistryService service) {
        ModRegistry.service = service;
    }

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
    public static <T, R extends T> Supplier<R> register(Registry<T> registry, Identifier id, Supplier<R> factory) {
        return service.register(registry, id, factory);
    }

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
    public static <T, R extends T> Supplier<R> register(Registry<T> registry, ResourceKey<T> key, Supplier<R> factory) {
        return service.register(registry, key, factory);
    }

    /**
     * Runs {@code action} when the registry for {@code key} is ready for new entries.
     * On Fabric it runs right away, on NeoForge it waits for the registry event.
     *
     * @param key the key of the registry to wait for
     * @param action the code to run
     */
    public static void whenRegistering(ResourceKey<? extends Registry<?>> key, Runnable action) {
        service.whenRegistering(key, action);
    }
}
