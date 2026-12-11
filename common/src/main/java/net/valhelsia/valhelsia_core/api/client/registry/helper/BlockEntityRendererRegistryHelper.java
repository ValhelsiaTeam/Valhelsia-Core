package net.valhelsia.valhelsia_core.api.client.registry.helper;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;

/**
 * Type-safe {@link DependentRegistryHelper} for registering {@link BlockEntityRendererProvider}s.
 *
 * @author Valhelsia Team
 */
public class BlockEntityRendererRegistryHelper extends DependentRegistryHelper<BlockEntityType<?>, BlockEntityRendererProvider<?, ?>> {

    public BlockEntityRendererRegistryHelper(ResourceKey<? extends Registry<BlockEntityRendererProvider<?, ?>>> registry, String modId, ImmutableList<Class<?>> registryClasses) {
        super(registry, modId, registryClasses);
    }

    public <B extends BlockEntity, S extends BlockEntityRenderState> RegistryEntry<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<B, S>> register(
            RegistryEntry<BlockEntityType<?>, ? extends BlockEntityType<? extends B>> blockEntityType,
            BlockEntityRendererProvider<B, S> provider
    ) {
        return super.register(blockEntityType, () -> provider);
    }
}
