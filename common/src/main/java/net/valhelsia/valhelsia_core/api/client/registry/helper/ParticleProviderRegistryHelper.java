package net.valhelsia.valhelsia_core.api.client.registry.helper;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceKey;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;

import java.util.function.Supplier;

/**
 * Type-safe {@link DependentRegistryHelper} for registering {@link ParticleProvider}s.
 *
 * @author Valhelsia Team
 */
public class ParticleProviderRegistryHelper extends DependentRegistryHelper<ParticleType<?>, ParticleProvider<?>> {

    public ParticleProviderRegistryHelper(ResourceKey<? extends Registry<ParticleProvider<?>>> registry, String modId, ImmutableList<Class<?>> registryClasses) {
        super(registry, modId, registryClasses);
    }

    public <O extends ParticleOptions> RegistryEntry<ParticleProvider<?>, ParticleProvider<O>> register(
            RegistryEntry<ParticleType<?>, ? extends ParticleType<O>> particleType,
            Supplier<ParticleProvider<O>> provider
    ) {
        return super.register(particleType, provider);
    }

    public <O extends ParticleOptions> RegistryEntry<ParticleProvider<?>, ParticleProvider<O>> register(
            RegistryEntry<ParticleType<?>, ? extends ParticleType<O>> particleType,
            ParticleProvider<O> provider
    ) {
        return super.register(particleType, () -> provider);
    }
}
