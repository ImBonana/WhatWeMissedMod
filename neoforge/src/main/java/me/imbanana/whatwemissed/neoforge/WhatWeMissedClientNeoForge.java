package me.imbanana.whatwemissed.neoforge;

import me.imbanana.whatwemissed.WhatWeMissed;
import me.imbanana.whatwemissed.WhatWeMissedClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = WhatWeMissed.MOD_ID, dist = Dist.CLIENT)
public class WhatWeMissedClientNeoForge {
    public WhatWeMissedClientNeoForge(IEventBus modBus) {
        WhatWeMissedClient.init();
    }
}
