package net.valhelsia.valhelsia_core.api.client.registry.neoforge;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.valhelsia.valhelsia_core.api.common.registry.ValhelsiaRegistry;
import net.valhelsia.valhelsia_core.api.common.registry.neoforge.ValhelsiaRegistryImpl;

/**
 * Client-only factory for NeoForge client {@link ValhelsiaRegistry} instances.
 *
 * @author Valhelsia Team
 */
public final class NeoForgeClientRegistries {

    private NeoForgeClientRegistries() {
    }

    @SuppressWarnings("unchecked")
    public static <T> ValhelsiaRegistry<T> create(ResourceKey<? extends Registry<T>> key, String modId) {
        if (ClientRegistries.BLOCK_ENTITY_RENDERER.equals(key)) {
            return (ValhelsiaRegistry<T>) new NeoForgeBlockEntityRendererRegistry(
                    modId,
                    (ResourceKey<? extends Registry<BlockEntityRendererProvider<?, ?>>>) key
            );
        }

        return new ValhelsiaRegistryImpl<>(modId, key);
    }
}
