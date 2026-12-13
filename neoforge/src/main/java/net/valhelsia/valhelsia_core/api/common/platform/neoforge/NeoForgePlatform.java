package net.valhelsia.valhelsia_core.api.common.platform.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.valhelsia.valhelsia_core.api.common.platform.ValhelsiaPlatform;

import java.nio.file.Path;

/**
 * NeoForge implementation of {@link ValhelsiaPlatform}.
 *
 * @author Valhelsia Team
 */
public final class NeoForgePlatform implements ValhelsiaPlatform {

    public static final NeoForgePlatform INSTANCE = new NeoForgePlatform();

    private NeoForgePlatform() {
    }

    @Override
    public Loader getLoader() {
        return Loader.NEOFORGE;
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public Environment getEnvironment() {
        return FMLEnvironment.getDist() == Dist.CLIENT ? Environment.CLIENT : Environment.SERVER;
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLEnvironment.isProduction();
    }
}
