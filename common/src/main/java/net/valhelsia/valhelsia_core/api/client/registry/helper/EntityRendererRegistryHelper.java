package net.valhelsia.valhelsia_core.api.client.registry.helper;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;

/**
 * Type-safe {@link DependentRegistryHelper} for registering {@link EntityRendererProvider}s.
 *
 * @author Valhelsia Team
 */
public class EntityRendererRegistryHelper extends DependentRegistryHelper<EntityType<?>, EntityRendererProvider<?>> {

    public EntityRendererRegistryHelper(ResourceKey<? extends Registry<EntityRendererProvider<?>>> registry, String modId, ImmutableList<Class<?>> registryClasses) {
        super(registry, modId, registryClasses);
    }

    public <E extends Entity> RegistryEntry<EntityRendererProvider<?>, EntityRendererProvider<E>> register(
            RegistryEntry<EntityType<?>, ? extends EntityType<? extends E>> entityType,
            EntityRendererProvider<E> provider
    ) {
        return super.register(entityType, () -> provider);
    }
}
