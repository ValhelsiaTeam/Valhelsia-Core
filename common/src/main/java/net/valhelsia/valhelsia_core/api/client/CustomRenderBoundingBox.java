package net.valhelsia.valhelsia_core.api.client;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/**
 * Implemented by a {@link net.minecraft.client.renderer.blockentity.BlockEntityRenderer} to specify a custom
 * frustum-culling bounding box across loaders.
 * <p>
 * On NeoForge, renderers registered through
 * {@link net.valhelsia.valhelsia_core.api.client.registry.helper.BlockEntityRendererRegistryHelper} that implement
 * this interface are automatically wrapped to override {@code getRenderBoundingBox}.
 *
 * @param <T> the block entity type
 * @author Valhelsia Team
 */
@FunctionalInterface
public interface CustomRenderBoundingBox<T extends BlockEntity> {

    AABB getRenderBoundingBox(T blockEntity);
}
