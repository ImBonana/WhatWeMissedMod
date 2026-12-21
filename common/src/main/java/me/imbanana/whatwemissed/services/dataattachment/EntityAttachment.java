package me.imbanana.whatwemissed.services.dataattachment;

import net.minecraft.world.entity.Entity;

/**
 * One kind of data stored on entities, made by {@link DataAttachmentService#registerEntity}.
 *
 * @param <T> the type of the data
 */
public interface EntityAttachment<T> {
    /**
     * Gets the data on {@code entity}.
     *
     * @param entity the entity to read from
     * @return the data, or {@code null} if it has none
     */
    T get(Entity entity);

    /**
     * Gets the data on {@code entity}, or a fallback if it has none.
     *
     * @param entity the entity to read from
     * @param data the value to return if the entity has no data
     * @return the data, or {@code data} if it has none
     */
    T getOrElse(Entity entity, T data);

    /**
     * Gets the data on {@code entity}, adding the default value first if it has none.
     *
     * @param entity the entity to read from
     * @return the data
     */
    T getOrCreate(Entity entity);

    /**
     * Sets the data on {@code entity}.
     *
     * @param entity the entity to change
     * @param value the new data
     * @return the old data, or {@code null} if there was none
     */
    T set(Entity entity, T value);

    /**
     * Checks if {@code entity} has this data.
     *
     * @param entity the entity to check
     * @return {@code true} if the entity has this data
     */
    boolean has(Entity entity);

    /**
     * Removes this data from {@code entity}.
     *
     * @param entity the entity to change
     */
    void remove(Entity entity);
}
