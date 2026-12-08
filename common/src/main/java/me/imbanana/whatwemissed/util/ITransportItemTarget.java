package me.imbanana.whatwemissed.util;

import net.minecraft.world.Container;

public interface ITransportItemTarget {
    default void what_we_missed$setContainer(Container container) { }
}
