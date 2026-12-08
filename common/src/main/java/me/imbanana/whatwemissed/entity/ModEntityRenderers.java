package me.imbanana.whatwemissed.entity;

import me.imbanana.whatwemissed.registry.ModRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class ModEntityRenderers {
    public static void init() {
        register(ModEntityTypes.COPPER_CHEST_MINECART, context -> new MinecartRenderer(context, ModEntityModelLayers.COPPER_CHEST_MINECART));
    }

    private static <E extends Entity> void register(EntityType<? extends E> entityType, EntityRendererProvider<E> rendererProvider) {
        ModRegistry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(entityType), () -> rendererProvider);
    }
}