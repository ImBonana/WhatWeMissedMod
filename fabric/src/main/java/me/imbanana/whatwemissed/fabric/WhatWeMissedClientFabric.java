package me.imbanana.whatwemissed.fabric;

import me.imbanana.whatwemissed.WhatWeMissedClient;
import me.imbanana.whatwemissed.fabric.event.ModClientEventsFabric;
import net.fabricmc.api.ClientModInitializer;

public final class WhatWeMissedClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WhatWeMissedClient.init();

        ModClientEventsFabric.init();
    }
}
