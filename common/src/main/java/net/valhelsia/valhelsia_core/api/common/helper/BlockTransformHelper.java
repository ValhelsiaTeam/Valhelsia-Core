package net.valhelsia.valhelsia_core.api.common.helper;

import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;
import net.minecraft.world.level.storage.loot.LootTable;

import net.valhelsia.valhelsia_core.ValhelsiaCore;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Common API for registering {@link BlockTransformer} entries across loaders.
 *
 * @author Valhelsia Team
 * @since 2026-11-30
 */
public final class BlockTransformHelper {

    private static final List<BlockTransformEntry> BLOCK_TRANSFORMS = new CopyOnWriteArrayList<>();
    private static final List<TransformerAppendEntry> TRANSFORMER_APPENDERS = new CopyOnWriteArrayList<>();

    private BlockTransformHelper() {
    }

    /**
     * Registers a block-specific transform entry targeting a single {@link Block}.
     */
    public static void register(Supplier<? extends Block> block, ResourceKey<BlockTransformer> transformer, Supplier<BlockTransformer.BlockTransformData> transformData) {
        Objects.requireNonNull(block, "block");
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(transformData, "transformData");

        BLOCK_TRANSFORMS.add(new BlockTransformEntry(block, transformer, transformData));
        ValhelsiaCore.INSTANCE.registerBlockTransform(transformer, transformData);
    }

    /**
     * Registers a block-specific transform entry targeting a single {@link Block}.
     */
    public static void register(Block block, ResourceKey<BlockTransformer> transformer, BlockTransformer.BlockTransformData transformData) {
        Objects.requireNonNull(block, "block");
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(transformData, "transformData");

        BLOCK_TRANSFORMS.add(new BlockTransformEntry(() -> block, transformer, () -> transformData));
        ValhelsiaCore.INSTANCE.registerBlockTransform(transformer, transformData);
    }

    /**
     * Registers a general transform entry (e.g. tag or predicate-based) to append to a {@link BlockTransformer}.
     */
    public static void register(ResourceKey<BlockTransformer> transformer, Supplier<BlockTransformer.BlockTransformData> transformData) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(transformData, "transformData");

        TRANSFORMER_APPENDERS.add(new TransformerAppendEntry(transformer, transformData));
        ValhelsiaCore.INSTANCE.registerBlockTransform(transformer, transformData);
    }

    /**
     * Registers a general transform entry (e.g. tag or predicate-based) to append to a {@link BlockTransformer}.
     */
    public static void register(ResourceKey<BlockTransformer> transformer, BlockTransformer.BlockTransformData transformData) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(transformData, "transformData");

        TRANSFORMER_APPENDERS.add(new TransformerAppendEntry(transformer, () -> transformData));
        ValhelsiaCore.INSTANCE.registerBlockTransform(transformer, transformData);
    }

    public static void registerAxe(Supplier<BlockTransformer.BlockTransformData> transformData) {
        register(BlockTransformers.AXE, transformData);
    }

    public static void registerAxe(BlockTransformer.BlockTransformData transformData) {
        register(BlockTransformers.AXE, transformData);
    }

    public static void registerHoe(Supplier<BlockTransformer.BlockTransformData> transformData) {
        register(BlockTransformers.HOE, transformData);
    }

    public static void registerHoe(BlockTransformer.BlockTransformData transformData) {
        register(BlockTransformers.HOE, transformData);
    }

    public static void registerShovel(Supplier<BlockTransformer.BlockTransformData> transformData) {
        register(BlockTransformers.SHOVEL, transformData);
    }

    public static void registerShovel(BlockTransformer.BlockTransformData transformData) {
        register(BlockTransformers.SHOVEL, transformData);
    }

    public static void registerStripping(Supplier<? extends Block> original, Supplier<? extends Block> stripped) {
        registerSingleBlockTransform(original, stripped, BlockTransformers.AXE, BlockTransformHelper::createStripping);
    }

    public static void registerStripping(Block original, Block stripped) {
        Objects.requireNonNull(original, "original");
        Objects.requireNonNull(stripped, "stripped");

        register(original, BlockTransformers.AXE, createStripping(original, stripped));
    }

    public static void registerScraping(Supplier<? extends Block> original, Supplier<? extends Block> scraped) {
        registerSingleBlockTransform(original, scraped, BlockTransformers.AXE, BlockTransformHelper::createScraping);
    }

    public static void registerScraping(Block original, Block scraped) {
        Objects.requireNonNull(original, "original");
        Objects.requireNonNull(scraped, "scraped");

        register(original, BlockTransformers.AXE, createScraping(original, scraped));
    }

    public static void registerWaxOff(Supplier<? extends Block> original, Supplier<? extends Block> unwaxed) {
        registerSingleBlockTransform(original, unwaxed, BlockTransformers.AXE, BlockTransformHelper::createWaxOff);
    }

    public static void registerWaxOff(Block original, Block unwaxed) {
        Objects.requireNonNull(original, "original");
        Objects.requireNonNull(unwaxed, "unwaxed");

        register(original, BlockTransformers.AXE, createWaxOff(original, unwaxed));
    }

    public static void registerFlattening(Supplier<? extends Block> original, Supplier<? extends Block> flattened) {
        registerSingleBlockTransform(original, flattened, BlockTransformers.SHOVEL, BlockTransformHelper::createFlattening);
    }

    public static void registerFlattening(Block original, Block flattened) {
        Objects.requireNonNull(original, "original");
        Objects.requireNonNull(flattened, "flattened");

        register(original, BlockTransformers.SHOVEL, createFlattening(original, flattened));
    }

    public static void registerTilling(Supplier<? extends Block> original, Supplier<? extends Block> tilled) {
        registerSingleBlockTransform(original, tilled, BlockTransformers.HOE, BlockTransformHelper::createTilling);
    }

    public static void registerTilling(Block original, Block tilled) {
        Objects.requireNonNull(original, "original");
        Objects.requireNonNull(tilled, "tilled");

        register(original, BlockTransformers.HOE, createTilling(original, tilled));
    }

    public static void registerTilling(Supplier<? extends Block> original, Supplier<? extends Block> tilled, ResourceKey<LootTable> loot) {
        Objects.requireNonNull(loot, "loot");

        registerSingleBlockTransform(original, tilled, BlockTransformers.HOE, (orig, target) -> createTilling(orig, target, loot));
    }

    public static void registerTilling(Block original, Block tilled, ResourceKey<LootTable> loot) {
        Objects.requireNonNull(original, "original");
        Objects.requireNonNull(tilled, "tilled");
        Objects.requireNonNull(loot, "loot");

        register(original, BlockTransformers.HOE, createTilling(original, tilled, loot));
    }

    private static void registerSingleBlockTransform(
            Supplier<? extends Block> original,
            Supplier<? extends Block> target,
            ResourceKey<BlockTransformer> transformer,
            BiFunction<Block, Block, BlockTransformer.BlockTransformData> factory
    ) {
        Objects.requireNonNull(original, "original");
        Objects.requireNonNull(target, "target");

        register(original, transformer, () -> factory.apply(
                Objects.requireNonNull(original.get(), "original block supplier returned null"),
                Objects.requireNonNull(target.get(), "target block supplier returned null")
        ));
    }

    public static BlockTransformer.BlockTransformData createStripping(Block original, Block stripped) {
        return createCopyPropertiesAxeTransform(original, stripped, SoundEvents.AXE_STRIP, BlockTransformer.TransformParticle.NONE);
    }

    public static BlockTransformer.BlockTransformData createScraping(Block original, Block scraped) {
        return createCopyPropertiesAxeTransform(original, scraped, SoundEvents.AXE_SCRAPE, BlockTransformer.TransformParticle.SCRAPE);
    }

    public static BlockTransformer.BlockTransformData createWaxOff(Block original, Block unwaxed) {
        return createCopyPropertiesAxeTransform(original, unwaxed, SoundEvents.AXE_WAX_OFF, BlockTransformer.TransformParticle.WAX_OFF);
    }

    private static BlockTransformer.BlockTransformData createCopyPropertiesAxeTransform(
            Block original,
            Block target,
            Holder<SoundEvent> sound,
            BlockTransformer.TransformParticle particle
    ) {
        Objects.requireNonNull(original, "original");
        Objects.requireNonNull(target, "target");

        RuleBasedStateProvider provider = RuleBasedStateProvider.builder()
                .ifTrueThenProvide(BlockPredicate.matchesBlocks(original), new CopyPropertiesProvider(target))
                .build();

        return BlockTransformer.BlockTransformData.builder(provider)
                .sound(sound)
                .particle(particle)
                .build();
    }

    public static BlockTransformer.BlockTransformData createFlattening(Block original, Block flattened) {
        return createAirAboveToolTransform(original, flattened, SoundEvents.SHOVEL_FLATTEN);
    }

    public static BlockTransformer.BlockTransformData createTilling(Block original, Block tilled) {
        return createAirAboveToolTransform(original, tilled, SoundEvents.HOE_TILL);
    }

    private static BlockTransformer.BlockTransformData createAirAboveToolTransform(Block original, Block target, Holder<SoundEvent> sound) {
        Objects.requireNonNull(original, "original");
        Objects.requireNonNull(target, "target");

        BlockPredicate predicate = BlockPredicate.allOf(
                BlockPredicate.matchesBlocks(original),
                BlockPredicate.matchesTag(Direction.UP, BlockTags.AIR)
        );

        return BlockTransformer.BlockTransformData.builder(predicate, target)
                .sound(sound)
                .disallowedFaces(List.of(Direction.DOWN))
                .build();
    }

    public static BlockTransformer.BlockTransformData createTilling(Block original, Block tilled, ResourceKey<LootTable> loot) {
        Objects.requireNonNull(original, "original");
        Objects.requireNonNull(tilled, "tilled");
        Objects.requireNonNull(loot, "loot");

        return BlockTransformer.BlockTransformData.builder(BlockPredicate.matchesBlocks(original), tilled)
                .sound(SoundEvents.HOE_TILL)
                .loot(loot)
                .dropStrategy(BlockTransformer.DropStrategy.CLICKED_FACE)
                .build();
    }

    public static List<BlockTransformEntry> getBlockTransforms() {
        return Collections.unmodifiableList(BLOCK_TRANSFORMS);
    }

    public static List<TransformerAppendEntry> getTransformerAppenders() {
        return Collections.unmodifiableList(TRANSFORMER_APPENDERS);
    }

    public record BlockTransformEntry(
            Supplier<? extends Block> block,
            ResourceKey<BlockTransformer> transformer,
            Supplier<BlockTransformer.BlockTransformData> transformData
    ) {
    }

    public record TransformerAppendEntry(
            ResourceKey<BlockTransformer> transformer,
            Supplier<BlockTransformer.BlockTransformData> transformData
    ) {
    }
}
