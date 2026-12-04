package me.imbanana.whatwemissed.util;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.WallSide;

public enum BeamSide implements StringRepresentable {
    NONE("none"),
    CONNECTOR("connector"),
    LOW("low"),
    TALL("tall");

    private final String name;

    BeamSide(final String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return this.getSerializedName();
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
