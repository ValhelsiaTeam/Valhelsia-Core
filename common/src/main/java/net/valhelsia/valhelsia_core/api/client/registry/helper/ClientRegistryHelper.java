package net.valhelsia.valhelsia_core.api.client.registry.helper;

import com.google.common.collect.ImmutableList;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.valhelsia.valhelsia_core.ValhelsiaCore;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;

/**
 * Client-only {@link RegistryHelper} backed by {@link ValhelsiaCore#createClientRegistry(ResourceKey, String)}.
 *
 * @author Valhelsia Team
 */
public class ClientRegistryHelper<T> extends RegistryHelper<T> {

    public ClientRegistryHelper(ResourceKey<? extends Registry<T>> registry, String modId, ImmutableList<Class<?>> registryClasses) {
        super(registry, modId, registryClasses, ValhelsiaCore.INSTANCE.createClientRegistry(registry, modId));
    }
}
