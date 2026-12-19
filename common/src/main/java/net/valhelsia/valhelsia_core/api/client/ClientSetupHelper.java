package net.valhelsia.valhelsia_core.api.client;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SkullBlock;
import net.valhelsia.valhelsia_core.api.client.block.pattern.MultiblockHintEffects;
import net.valhelsia.valhelsia_core.api.client.block.pattern.MultiblockHintManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @author Valhelsia Team - stal111
 * @since 2023-06-21
 */
public interface ClientSetupHelper {

    void registerSkullModel(SkullBlock.Type type, Function<EntityModelSet, SkullModelBase> model, @Nullable Identifier skullTexture);

    void registerLayerDefinition(ModelLayerLocation layerLocation, Supplier<LayerDefinition> supplier);

    void registerBlockTintSources(List<BlockTintSource> tintSources, List<? extends Supplier<? extends Block>> blocks);

    default void registerBlockTintSources(List<BlockTintSource> tintSources, Supplier<? extends Block> block) {
        this.registerBlockTintSources(tintSources, List.of(block));
    }

    default void registerBlockTintSource(BlockTintSource tintSource, Supplier<? extends Block> block) {
        this.registerBlockTintSources(List.of(tintSource), List.of(block));
    }

    default void registerBlockTintSource(BlockTintSource tintSource, List<? extends Supplier<? extends Block>> blocks) {
        this.registerBlockTintSources(List.of(tintSource), blocks);
    }

    default void registerMultiblockHintEffects(Identifier id, MultiblockHintEffects effects) {
        MultiblockHintManager.getInstance().registerEffects(id, effects);
    }

}
