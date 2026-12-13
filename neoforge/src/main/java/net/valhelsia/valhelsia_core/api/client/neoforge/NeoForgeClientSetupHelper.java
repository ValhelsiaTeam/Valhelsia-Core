package net.valhelsia.valhelsia_core.api.client.neoforge;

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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @author Valhelsia Team - stal111
 * @since 2023-06-22
 */
public class NeoForgeClientSetupHelper implements ClientSetupHelper {

    private final List<SkullModelDefinition> skullModels = Collections.synchronizedList(new ArrayList<>());
    private final List<LayerDefinitionRegistration> layerDefinitions = Collections.synchronizedList(new ArrayList<>());
    private final List<BlockTintSourcesDefinition> blockTintSources = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void registerSkullModel(SkullBlock.Type type, Function<EntityModelSet, SkullModelBase> model, @Nullable Identifier skullTexture) {
        this.skullModels.add(new SkullModelDefinition(type, model, skullTexture));
    }

    @Override
    public void registerLayerDefinition(ModelLayerLocation layerLocation, Supplier<LayerDefinition> supplier) {
        this.layerDefinitions.add(new LayerDefinitionRegistration(layerLocation, supplier));
    }

    @Override
    public void registerBlockTintSources(List<BlockTintSource> tintSources, List<? extends Supplier<? extends Block>> blocks) {
        this.blockTintSources.add(new BlockTintSourcesDefinition(List.copyOf(tintSources), List.copyOf(blocks)));
    }

    public List<SkullModelDefinition> getSkullModels() {
        return this.skullModels;
    }

    public List<LayerDefinitionRegistration> getLayerDefinitions() {
        return this.layerDefinitions;
    }

    public List<BlockTintSourcesDefinition> getBlockTintSources() {
        return this.blockTintSources;
    }

    public record SkullModelDefinition(
            SkullBlock.Type type,
            Function<EntityModelSet, SkullModelBase> model,
            Identifier skullTexture
    ) {
    }

    public record LayerDefinitionRegistration(
            ModelLayerLocation layerLocation,
            Supplier<LayerDefinition> supplier
    ) {
    }

    public record BlockTintSourcesDefinition(
            List<BlockTintSource> tintSources,
            List<Supplier<? extends Block>> blocks
    ) {
    }
}
