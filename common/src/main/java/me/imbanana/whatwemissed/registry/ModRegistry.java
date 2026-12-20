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

    /**
     * Sets the service to use. Called once by {@link me.imbanana.whatwemissed.WhatWeMissed#init()}.
     */
    public static void loadService(RegistryService service) {
        ModRegistry.service = service;
    }

    /**
     * Registers the value made by {@code factory} under {@code id}.
     * The returned supplier gives the value once it is registered.
     */
    public static <T, R extends T> Supplier<R> register(Registry<T> registry, Identifier id, Supplier<R> factory) {
        return service.register(registry, id, factory);
    }

    /**
     * Same as {@link #register(Registry, Identifier, Supplier)}, but uses a {@link ResourceKey} instead of an id.
     */
    public static <T, R extends T> Supplier<R> register(Registry<T> registry, ResourceKey<T> key, Supplier<R> factory) {
        return service.register(registry, key, factory);
    }

    /**
     * Runs {@code action} when the registry for {@code key} is ready for new entries.
     * On Fabric it runs right away, on NeoForge it waits for the registry event.
     */
    public static void whenRegistering(ResourceKey<? extends Registry<?>> key, Runnable action) {
        service.whenRegistering(key, action);
    }
}
