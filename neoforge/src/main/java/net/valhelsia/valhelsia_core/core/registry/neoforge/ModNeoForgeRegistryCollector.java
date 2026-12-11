package net.valhelsia.valhelsia_core.core.registry.neoforge;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryCollector;

/**
 * @author Valhelsia Team - stal111
 * @since 2023-08-09
 */
public class ModNeoForgeRegistryCollector extends RegistryCollector {

    public ModNeoForgeRegistryCollector(String modId) {
        super(modId);
    }

    @Override
    protected void collectHelpers() {
        this.addHelper(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, ValhelsiaBiomeModifiers.class);
    }
}
