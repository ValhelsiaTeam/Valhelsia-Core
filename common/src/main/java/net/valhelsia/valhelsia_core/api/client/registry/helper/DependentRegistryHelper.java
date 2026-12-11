package net.valhelsia.valhelsia_core.api.client.registry.helper;

import com.google.common.collect.ImmutableList;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;

import java.util.function.Supplier;

/**
 * Specialized {@link ClientRegistryHelper} for client registries whose entries are paired by {@link Identifier}
 * with entries from a common registry.
 *
 * @param <A> the type of the paired common registry
 * @param <B> the type of the client registry
 * @author Valhelsia Team
 */
public class DependentRegistryHelper<A, B> extends ClientRegistryHelper<B> {

    public DependentRegistryHelper(ResourceKey<? extends Registry<B>> registry, String modId, ImmutableList<Class<?>> registryClasses) {
        super(registry, modId, registryClasses);
    }

    public <O extends B> RegistryEntry<B, O> register(Holder<A> holder, Supplier<O> supplier) {
        ResourceKey<A> key = holder.unwrapKey()
                .orElseThrow(() -> new IllegalArgumentException("Holder does not have a ResourceKey: " + holder));

        return this.register(key, supplier);
    }

    public <O extends B> RegistryEntry<B, O> register(ResourceKey<A> key, Supplier<O> supplier) {
        return super.register(this.resolveName(key), supplier);
    }

    private String resolveName(ResourceKey<A> key) {
        Identifier identifier = key.identifier();

        if (!identifier.getNamespace().equals(this.getModId())) {
            throw new IllegalArgumentException("Common entry namespace '" + identifier.getNamespace() + "' does not match registry namespace '" + this.getModId() + "'");
        }

        return identifier.getPath();
    }
}
