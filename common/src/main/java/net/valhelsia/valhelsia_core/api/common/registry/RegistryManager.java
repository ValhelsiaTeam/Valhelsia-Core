package net.valhelsia.valhelsia_core.api.common.registry;

import com.google.errorprone.annotations.DoNotCall;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;
import net.valhelsia.valhelsia_core.api.common.registry.helper.block.BlockRegistryHelper;
import net.valhelsia.valhelsia_core.api.common.registry.helper.item.ItemRegistryHelper;
import net.valhelsia.valhelsia_core.api.common.util.ResourceKeyHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Manages {@link RegistryHelper} instances for a mod and coordinates loading and registering their entries.
 *
 * @author Valhelsia Team
 * @since 2020-11-18
 */
public class RegistryManager {

    private final String modId;
    private final Map<ResourceKey<? extends Registry<?>>, RegistryHelper<?>> registryHelpers = new LinkedHashMap<>();
    private final Set<ResourceKey<? extends Registry<?>>> registeredHelpers = new HashSet<>();

    public RegistryManager(String modId) {
        this.modId = modId;
    }

    public RegistryManager(RegistryCollector collector) {
        this(collector.getModId());
        this.addCollector(collector);
    }

    public String getModId() {
        return this.modId;
    }

    public Map<ResourceKey<? extends Registry<?>>, RegistryHelper<?>> getHelpers() {
        return Collections.unmodifiableMap(this.registryHelpers);
    }

    public void addCollector(RegistryCollector collector) {
        if (!this.modId.equals(collector.getModId())) {
            throw new IllegalArgumentException("Collector modId '" + collector.getModId() + "' does not match RegistryManager modId '" + this.modId + "'");
        }

        collector.getHelpers().forEach((key, helper) -> {
            if (this.registryHelpers.containsKey(key)) {
                throw new IllegalStateException("Registry Manager for '" + this.modId + "' already has a Helper for registry: " + key.identifier());
            }

            this.registryHelpers.put(key, helper);
        });
    }

    public <T> boolean hasHelper(ResourceKey<Registry<T>> registryResourceKey) {
        return this.registryHelpers.containsKey(registryResourceKey);
    }

    @SuppressWarnings("unchecked")
    public <T, H extends RegistryHelper<T>> H getHelper(ResourceKey<Registry<T>> registryResourceKey) {
        if (!this.hasHelper(registryResourceKey)) {
            throw new IllegalStateException("Registry Manager for '" + this.modId + "' has no Helper for registry: " + registryResourceKey.identifier());
        }

        return (H) this.registryHelpers.get(registryResourceKey);
    }

    public BlockRegistryHelper getBlockHelper() {
        return this.getHelper(Registries.BLOCK);
    }

    public ItemRegistryHelper getItemHelper() {
        return this.getHelper(Registries.ITEM);
    }

    /**
     * Loads all pending registry classes and registers the underlying {@link ValhelsiaRegistry} for any
     * {@link RegistryHelper}s that have not yet been registered.
     * You will never need to call this method yourself.
     */
    @DoNotCall
    public void register() {
        List<Map.Entry<ResourceKey<? extends Registry<?>>, RegistryHelper<?>>> pending = new ArrayList<>();

        for (var entry : this.registryHelpers.entrySet()) {
            if (this.registeredHelpers.add(entry.getKey())) {
                pending.add(entry);
            }
        }

        if (pending.isEmpty()) {
            return;
        }

        for (var entry : pending) {
            entry.getValue().getRegistryClasses().forEach(registryClass -> {
                try {
                    Class.forName(registryClass.getName(), true, registryClass.getClassLoader());
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }
            });
        }

        if (this.hasHelper(Registries.ITEM) && this.hasHelper(Registries.BLOCK)) {
            this.getItemHelper().registerBlockItems(this.getBlockHelper());
        }

        for (var entry : pending) {
            entry.getValue().internalRegister();
        }
    }

    public <T> ResourceKeyHelper<T> createKeyHelper(ResourceKey<? extends Registry<T>> registry) {
        return new ResourceKeyHelper<>(registry, this.modId);
    }
}
