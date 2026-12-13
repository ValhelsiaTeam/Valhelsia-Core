package net.valhelsia.valhelsia_core.api.common.platform;

import net.valhelsia.valhelsia_core.ValhelsiaCore;

import java.nio.file.Path;

/**
 * Cross-loader platform and environment helper.
 *
 * @author Valhelsia Team
 */
public interface ValhelsiaPlatform {

    static ValhelsiaPlatform get() {
        return ValhelsiaCore.INSTANCE.getPlatform();
    }

    Loader getLoader();

    boolean isModLoaded(String modId);

    Environment getEnvironment();

    default boolean isClient() {
        return this.getEnvironment() == Environment.CLIENT;
    }

    default boolean isServer() {
        return this.getEnvironment() == Environment.SERVER;
    }

    Path getConfigDir();

    boolean isDevelopmentEnvironment();

    enum Environment {
        CLIENT,
        SERVER
    }

    enum Loader {
        NEOFORGE,
        FABRIC
    }
}
