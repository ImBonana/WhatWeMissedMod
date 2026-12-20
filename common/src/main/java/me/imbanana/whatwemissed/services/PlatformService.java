package me.imbanana.whatwemissed.services;

import java.nio.file.Path;

/**
 * Gives info about the current mod loader.
 */
public interface PlatformService {
    /**
     * Returns the folder where config files are saved.
     */
    Path getConfigDir();
}
