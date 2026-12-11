package net.valhelsia.valhelsia_core.core.registry.neoforge;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.valhelsia.valhelsia_core.ValhelsiaCore;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;

/**
 * @author Valhelsia Team
 * @since 2022-11-01
 */
public class ValhelsiaBiomeModifiers {

    public static final RegistryHelper<MapCodec<? extends BiomeModifier>> HELPER = ValhelsiaCore.MOD.getRegistryManager().getHelper(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS);

}
