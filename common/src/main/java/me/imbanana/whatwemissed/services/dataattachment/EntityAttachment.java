package me.imbanana.whatwemissed.services.dataattachment;

import net.minecraft.world.entity.Entity;

/**
 * One kind of data stored on entities, made by {@link DataAttachmentService#registerEntity}.
 */
public interface EntityAttachment<T> {
    /**
     * Returns the data on {@code entity}, or {@code null} if it has none.
     */
    T get(Entity entity);

    /**
     * Returns the data on {@code entity}, or {@code data} if it has none.
     */
    T getOrElse(Entity entity, T data);

    /**
     * Returns the data on {@code entity}, adding the default value first if it has none.
     */
    T getOrCreate(Entity entity);

    /**
     * Sets the data on {@code entity} and returns the old value, or {@code null} if there was none.
     */
    T set(Entity entity, T value);

    /**
     * Returns {@code true} if {@code entity} has this data.
     */
    boolean has(Entity entity);

    /**
     * Removes this data from {@code entity}.
     */
    void remove(Entity entity);
}
