package me.imbanana.whatwemissed.services;

import java.nio.file.Path;

/**
 * Gives info about the current mod loader.
 */
public interface PlatformService {
    /**
     * Gets the folder where config files are saved.
     *
     * @return the config folder
     */
    Path getConfigDir();
}
