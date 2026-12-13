package net.valhelsia.valhelsia_core.api.common.platform.fabric;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.valhelsia.valhelsia_core.api.common.platform.ValhelsiaPlatform;

import java.nio.file.Path;

/**
 * Fabric implementation of {@link ValhelsiaPlatform}.
 *
 * @author Valhelsia Team
 */
public final class FabricPlatform implements ValhelsiaPlatform {

    public static final FabricPlatform INSTANCE = new FabricPlatform();

    private FabricPlatform() {
    }

    @Override
    public Loader getLoader() {
        return Loader.FABRIC;
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public Environment getEnvironment() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT ? Environment.CLIENT : Environment.SERVER;
    }

    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }
}
