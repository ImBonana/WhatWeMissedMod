package me.imbanana.whatwemissed.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import me.imbanana.whatwemissed.WhatWeMissed;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ModConfigScreenFactory {
    public static Screen buildConfigScreen(Screen parentScreen) {
        return YetAnotherConfigLib.create(ModConfig.HANDLER, (defaults, config, builder) ->
                builder.title(text("title"))
                        .category(ConfigCategory.createBuilder()
                                .name(text("title"))
                                .build()
                        )
        ).generateScreen(parentScreen);
    }

    private static Component text(String path) {
        return Component.translatable("config." + WhatWeMissed.MOD_ID + "." + path);
    }
}
