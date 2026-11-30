package me.imbanana.whatwemissed.fabric.datagen.model.util;

import me.imbanana.whatwemissed.WhatWeMissed;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.block.dispatch.multipart.CombinedCondition;
import net.minecraft.client.renderer.block.dispatch.multipart.Condition;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ModelProviderHelper {
    public static MultiVariant rotate(MultiVariant model, Direction facing) {
        return switch (facing) {
            case EAST -> model.with(BlockModelGenerators.Y_ROT_90);
            case SOUTH -> model.with(BlockModelGenerators.Y_ROT_180);
            case WEST -> model.with(BlockModelGenerators.Y_ROT_270);
            case UP -> model.with(BlockModelGenerators.X_ROT_270);
            case DOWN -> model.with(BlockModelGenerators.X_ROT_90);
            default -> model;
        };
    }

    public static MultiVariant rotateUpright(MultiVariant model, Direction facing) {
        return switch (facing) {
            case NORTH -> model.with(BlockModelGenerators.X_ROT_90);
            case EAST -> model.with(BlockModelGenerators.X_ROT_90).with(BlockModelGenerators.Y_ROT_90);
            case SOUTH -> model.with(BlockModelGenerators.X_ROT_90).with(BlockModelGenerators.Y_ROT_180);
            case WEST -> model.with(BlockModelGenerators.X_ROT_90).with(BlockModelGenerators.Y_ROT_270);
            case DOWN -> model.with(BlockModelGenerators.X_ROT_180);
            default -> model;
        };
    }

    public static Identifier createFlatItemModelWithPrefix(ItemModelGenerators itemModelGenerators, final Item item, final String prefix, final ModelTemplate template) {
        return template.create(
                getItemModelLocationWithPrefix(item, prefix), TextureMapping.layer0(getItemTextureWithPrefix(item, prefix)), itemModelGenerators.modelOutput
        );
    }

    public static Identifier getItemModelLocationWithPrefix(final Item item, final String prefix) {
        Identifier key = BuiltInRegistries.ITEM.getKey(item);
        return key.withPath(path -> "item/" + prefix + path);
    }

    public static Material getItemTextureWithPrefix(final Item item, final String prefix) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        return new Material(id.withPath(path -> "item/" + prefix + path));
    }

    public static Identifier wrapWithModIdIf(final Identifier identifier, final String suffix, Supplier<Boolean> cond) {
        return cond.get() ? WhatWeMissed.idOf(identifier.getPath() + suffix) : identifier;
    }

    public static Condition allOf(List<Condition> conditions, Condition condition) {
        List<Condition> terms = new ArrayList<>(conditions);
        terms.add(condition);
        return new CombinedCondition(CombinedCondition.Operation.AND, terms);
    }
}
