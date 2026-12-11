package me.imbanana.whatwemissed.neoforge;

import me.imbanana.whatwemissed.WhatWeMissed;
import me.imbanana.whatwemissed.config.ModConfigScreenFactory;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(WhatWeMissed.MOD_ID)
public final class WhatWeMissedNeoForge {
    public WhatWeMissedNeoForge() {
        // Run our common setup.
        WhatWeMissed.init();

        ModLoadingContext.get().registerExtensionPoint(
                IConfigScreenFactory.class,
                () -> (client, screen) -> ModConfigScreenFactory.buildConfigScreen(screen)
        );
    }
}
