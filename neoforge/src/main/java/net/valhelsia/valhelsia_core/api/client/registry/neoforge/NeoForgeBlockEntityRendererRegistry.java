package net.valhelsia.valhelsia_core.api.client.registry.neoforge;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.valhelsia.valhelsia_core.api.client.CustomRenderBoundingBox;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;
import net.valhelsia.valhelsia_core.api.common.registry.neoforge.ValhelsiaRegistryImpl;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * NeoForge {@link ValhelsiaRegistryImpl} for {@link BlockEntityRendererProvider}s that automatically wraps renderers
 * implementing {@link CustomRenderBoundingBox}.
 *
 * @author Valhelsia Team
 */
public class NeoForgeBlockEntityRendererRegistry extends ValhelsiaRegistryImpl<BlockEntityRendererProvider<?, ?>> {

    public NeoForgeBlockEntityRendererRegistry(String modId, ResourceKey<? extends Registry<BlockEntityRendererProvider<?, ?>>> registryKey) {
        super(modId, registryKey);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <O extends BlockEntityRendererProvider<?, ?>> RegistryEntry<BlockEntityRendererProvider<?, ?>, O> register(
            String name,
            Supplier<O> supplier,
            Function<Holder<BlockEntityRendererProvider<?, ?>>, RegistryEntry<BlockEntityRendererProvider<?, ?>, O>> function
    ) {
        return super.register(name, () -> (O) wrapProvider((BlockEntityRendererProvider<?, ?>) supplier.get()), function);
    }

    @SuppressWarnings("unchecked")
    private static <B extends BlockEntity, S extends BlockEntityRenderState> BlockEntityRendererProvider<B, S> wrapProvider(
            BlockEntityRendererProvider<B, S> provider
    ) {
        return context -> {
            BlockEntityRenderer<B, S> renderer = provider.create(context);

            if (renderer instanceof CustomRenderBoundingBox<?>) {
                return new CustomBoundingBoxBlockEntityRenderer<>(renderer, (CustomRenderBoundingBox<B>) renderer);
            }

            return renderer;
        };
    }
}
