package net.valhelsia.valhelsia_core.api.client.registry.neoforge;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.valhelsia.valhelsia_core.api.client.CustomRenderBoundingBox;
import org.jspecify.annotations.Nullable;

/**
 * Delegating {@link BlockEntityRenderer} that bridges {@link CustomRenderBoundingBox} to NeoForge's
 * {@link net.neoforged.neoforge.client.extensions.IBlockEntityRendererExtension#getRenderBoundingBox(BlockEntity)}.
 *
 * @author Valhelsia Team
 */
public class CustomBoundingBoxBlockEntityRenderer<T extends BlockEntity, S extends BlockEntityRenderState> implements BlockEntityRenderer<T, S> {

    private final BlockEntityRenderer<T, S> delegate;
    private final CustomRenderBoundingBox<T> boundingBox;

    public CustomBoundingBoxBlockEntityRenderer(BlockEntityRenderer<T, S> delegate, CustomRenderBoundingBox<T> boundingBox) {
        this.delegate = delegate;
        this.boundingBox = boundingBox;
    }

    @Override
    public S createRenderState() {
        return this.delegate.createRenderState();
    }

    @Override
    public void extractRenderState(
            T blockEntity,
            S state,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        this.delegate.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
    }

    @Override
    public void submit(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        this.delegate.submit(state, poseStack, submitNodeCollector, camera);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return this.delegate.shouldRenderOffScreen();
    }

    @Override
    public int getViewDistance() {
        return this.delegate.getViewDistance();
    }

    @Override
    public boolean shouldRender(T blockEntity, Vec3 cameraPosition) {
        return this.delegate.shouldRender(blockEntity, cameraPosition);
    }

    @Override
    public AABB getRenderBoundingBox(T blockEntity) {
        return this.boundingBox.getRenderBoundingBox(blockEntity);
    }
}
