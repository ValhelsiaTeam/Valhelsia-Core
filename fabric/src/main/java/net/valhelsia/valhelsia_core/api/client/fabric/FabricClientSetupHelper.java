package net.valhelsia.valhelsia_core.api.client.fabric;

import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SkullBlock;
import net.valhelsia.valhelsia_core.api.client.ClientSetupHelper;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @author Valhelsia Team - stal111
 * @since 2023-06-22
 */
public class FabricClientSetupHelper implements ClientSetupHelper {

    private static final Set<Consumer<HashMap<SkullBlock.Type, SkullModelBase>>> SKULL_MODELS = ConcurrentHashMap.newKeySet();

    @Override
    public void registerSkullModel(SkullBlock.Type type, Function<EntityModelSet, SkullModelBase> model, @Nullable Identifier skullTexture) {
        SKULL_MODELS.add(map -> map.put(type, model.apply(Minecraft.getInstance().getEntityModels())));
    }

    @Override
    public void registerLayerDefinition(ModelLayerLocation layerLocation, Supplier<LayerDefinition> supplier) {
        ModelLayerRegistry.registerModelLayer(layerLocation, supplier::get);
    }

    @Override
    public void registerBlockTintSources(List<BlockTintSource> tintSources, List<? extends Supplier<? extends Block>> blocks) {
        Block[] resolvedBlocks = blocks.stream()
                .map(Supplier::get)
                .toArray(Block[]::new);

        BlockColorRegistry.register(List.copyOf(tintSources), resolvedBlocks);
    }

    public static Set<Consumer<HashMap<SkullBlock.Type, SkullModelBase>>> getSkullModels() {
        return SKULL_MODELS;
    }
}
