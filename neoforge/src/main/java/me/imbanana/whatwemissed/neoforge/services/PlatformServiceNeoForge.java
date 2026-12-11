package me.imbanana.whatwemissed.neoforge.services;

import me.imbanana.whatwemissed.services.PlatformService;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class PlatformServiceNeoForge implements PlatformService {
    @Override
    public Path getConfigDir() {
        Path configDir = FMLPaths.CONFIGDIR.get();

        if (!Files.exists(configDir)) {
            try {
                Files.createDirectories(configDir);
            } catch (IOException e) {
                throw new RuntimeException("Creating config directory", e);
            }
        }

        return FMLPaths.CONFIGDIR.get();
    }
}
