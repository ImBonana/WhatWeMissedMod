package me.imbanana.whatwemissed.util;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum ChainType implements StringRepresentable {
    IRON("iron", 0, Items.IRON_CHAIN, 2.2),
    COPPER("copper", 1, Items.COPPER_CHAIN.weathering().unaffected(), 3.2),
    COPPER_EXPOSED("exposed_copper", 2, Items.COPPER_CHAIN.weathering().exposed(), 2.7),
    COPPER_WEATHERED("weathered_copper", 3, Items.COPPER_CHAIN.weathering().weathered(), 1.7),
    COPPER_OXIDIZED("oxidized_copper", 4, Items.COPPER_CHAIN.weathering().oxidized(), 1.2);

    public static final Codec<ChainType> CODEC = StringRepresentable.fromEnum(ChainType::values);
    public static final StreamCodec<ByteBuf, ChainType> STREAM_CODEC = ByteBufCodecs.idMapper(
            ByIdMap.continuous(
                    ChainType::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO
            ),
            ChainType::getId
    );

    private final String name;
    private final int id;
    private final Item dropItem;
    private final double spacing;

    ChainType(String name, int id, Item dropItem, double spacing) {
        this.name = name;
        this.id = id;
        this.dropItem = dropItem;
        this.spacing = spacing;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public Item getDropItem() {
        return dropItem;
    }

    public int getId() {
        return id;
    }

    public double getSpacing() {
        return spacing;
    }
}
