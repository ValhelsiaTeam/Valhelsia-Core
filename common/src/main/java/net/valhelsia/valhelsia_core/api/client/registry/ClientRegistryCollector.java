package net.valhelsia.valhelsia_core.api.client.registry;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.valhelsia.valhelsia_core.api.client.registry.helper.BlockEntityRendererRegistryHelper;
import net.valhelsia.valhelsia_core.api.client.registry.helper.ClientRegistryHelper;
import net.valhelsia.valhelsia_core.api.client.registry.helper.EntityRendererRegistryHelper;
import net.valhelsia.valhelsia_core.api.client.registry.helper.MenuScreenRegistryHelper;
import net.valhelsia.valhelsia_core.api.client.registry.helper.ParticleProviderRegistryHelper;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryCollector;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;

/**
 * Client-only {@link RegistryCollector} for Minecraft's {@link ClientRegistries} and modded client registries.
 *
 * @author Valhelsia Team
 */
public abstract class ClientRegistryCollector extends RegistryCollector {

    public ClientRegistryCollector(String modId) {
        super(modId);
    }

    @Override
    protected <T> RegistryHelper<T> createHelper(ResourceKey<Registry<T>> key, ImmutableList<Class<?>> registryClasses) {
        return new ClientRegistryHelper<>(key, this.getModId(), registryClasses);
    }

    public final void addEntityRendererHelper(Class<?>... registryClasses) {
        this.addHelper(ClientRegistries.ENTITY_RENDERER, EntityRendererRegistryHelper::new, registryClasses);
    }

    public final void addBlockEntityRendererHelper(Class<?>... registryClasses) {
        this.addHelper(ClientRegistries.BLOCK_ENTITY_RENDERER, BlockEntityRendererRegistryHelper::new, registryClasses);
    }

    public final void addMenuScreenHelper(Class<?>... registryClasses) {
        this.addHelper(ClientRegistries.MENU_SCREEN, MenuScreenRegistryHelper::new, registryClasses);
    }

    public final void addParticleProviderHelper(Class<?>... registryClasses) {
        this.addHelper(ClientRegistries.PARTICLE_PROVIDER, ParticleProviderRegistryHelper::new, registryClasses);
    }
}
