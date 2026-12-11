package me.imbanana.whatwemissed.fabric.services;

import me.imbanana.whatwemissed.services.PlatformService;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public class PlatformServiceFabric implements PlatformService {
    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }
}
