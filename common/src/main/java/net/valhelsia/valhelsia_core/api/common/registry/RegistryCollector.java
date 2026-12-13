package net.valhelsia.valhelsia_core.api.common.registry;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.valhelsia.valhelsia_core.ValhelsiaCore;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;
import net.valhelsia.valhelsia_core.api.common.registry.helper.block.BlockRegistryHelper;
import net.valhelsia.valhelsia_core.api.common.registry.helper.item.ItemRegistryHelper;
import org.apache.commons.lang3.function.TriFunction;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author Valhelsia Team
 * @since 2022-12-17
 */
public abstract class RegistryCollector {

    private final Map<ResourceKey<? extends Registry<?>>, RegistryHelper<?>> registryHelpers = new LinkedHashMap<>();

    private final String modId;

    public RegistryCollector(String modId) {
        this.modId = modId;

        this.collectHelpers();
    }

    /**
     * Register all {@link RegistryHelper}s here.
     */
    protected abstract void collectHelpers();

    public static <T> Registry<T> createRegistry(ResourceKey<Registry<T>> key) {
        return createRegistry(key, false);
    }

    public static <T> Registry<T> createRegistry(ResourceKey<Registry<T>> key, boolean sync) {
        return createRegistry(key.identifier().getNamespace(), key, sync);
    }

    public static <T> Registry<T> createRegistry(String modId, ResourceKey<Registry<T>> key, boolean sync) {
        return ValhelsiaCore.INSTANCE.createCustomRegistry(modId, key, sync);
    }

    public final void addBlockHelper(Class<?>... registryClasses) {
        this.addHelper(Registries.BLOCK, BlockRegistryHelper::new, registryClasses);
    }

    public final void addItemHelper(Class<?>... registryClasses) {
        this.addHelper(Registries.ITEM, ItemRegistryHelper::new, registryClasses);
    }

    public final <T> void addHelper(ResourceKey<Registry<T>> key, Class<?>... registryClasses) {
        this.registryHelpers.put(key, this.createHelper(key, ImmutableList.copyOf(registryClasses)));
    }

    protected <T> RegistryHelper<T> createHelper(ResourceKey<Registry<T>> key, ImmutableList<Class<?>> registryClasses) {
        return new RegistryHelper<>(key, this.modId, registryClasses);
    }

    public final <T> void addHelper(ResourceKey<Registry<T>> key, TriFunction<ResourceKey<Registry<T>>, String, ImmutableList<Class<?>>, RegistryHelper<T>> registryHelper, Class<?>... registryClasses) {
        this.registryHelpers.put(key, registryHelper.apply(key, this.modId, ImmutableList.copyOf(registryClasses)));
    }

    protected ImmutableMap<ResourceKey<? extends Registry<?>>, RegistryHelper<?>> getHelpers() {
        return ImmutableMap.copyOf(this.registryHelpers);
    }

    protected String getModId() {
        return this.modId;
    }
}
