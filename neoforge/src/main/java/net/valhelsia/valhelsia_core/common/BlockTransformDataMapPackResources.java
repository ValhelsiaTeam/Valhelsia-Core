package net.valhelsia.valhelsia_core.common;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import net.minecraft.SharedConstants;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.conditions.WithConditions;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.registries.DataMapLoader;
import net.neoforged.neoforge.registries.datamaps.DataMapEntry;
import net.neoforged.neoforge.registries.datamaps.DataMapFile;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.builtin.BlockTransformAppender;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import net.neoforged.neoforge.registries.datamaps.builtin.Transformable;
import net.valhelsia.valhelsia_core.ValhelsiaCore;
import net.valhelsia.valhelsia_core.api.common.helper.BlockTransformHelper;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Hidden built-in virtual datapack supplying NeoForge {@link NeoForgeDataMaps#TRANSFORMABLES}
 * and {@link NeoForgeDataMaps#BLOCK_TRANSFORM_APPENDERS} entries registered via {@link BlockTransformHelper}.
 *
 * @author Valhelsia Team
 * @since 2026-11-30
 */
public final class BlockTransformDataMapPackResources implements PackResources {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();
    private static final String NAMESPACE = NeoForgeMod.MOD_ID;
    private static final String TRANSFORMABLES_PATH = DataMapLoader.PATH + "/block/transformables.json";
    private static final String APPENDERS_PATH = DataMapLoader.PATH + "/block_transformer/block_transform_appenders.json";
    private static final Identifier TRANSFORMABLES_LOCATION = Identifier.fromNamespaceAndPath(NAMESPACE, TRANSFORMABLES_PATH);
    private static final Identifier APPENDERS_LOCATION = Identifier.fromNamespaceAndPath(NAMESPACE, APPENDERS_PATH);

    private final PackLocationInfo location;

    private BlockTransformDataMapPackResources(PackLocationInfo location) {
        this.location = location;
    }

    public static void addPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA || event.isTrusted()) {
            return;
        }

        PackLocationInfo locationInfo = new PackLocationInfo(
                ValhelsiaCore.MOD_ID + ":block_transforms",
                Component.literal("Valhelsia Core Block Transforms"),
                PackSource.BUILT_IN,
                Optional.empty()
        );

        Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
            @Override
            public PackResources openMetadata(PackLocationInfo location) {
                return new BlockTransformDataMapPackResources(location);
            }

            @Override
            public Stream<PackResources> openResources(PackLocationInfo location, Pack.Metadata metadata) {
                return Stream.of(new BlockTransformDataMapPackResources(location));
            }
        };

        Pack pack = Pack.readMetaAndCreate(
                locationInfo,
                supplier,
                PackType.SERVER_DATA,
                new PackSelectionConfig(true, Pack.Position.BOTTOM, false)
        );

        if (pack != null) {
            Pack hiddenPack = pack.hidden();
            event.addRepositorySource(consumer -> consumer.accept(hiddenPack));
        }
    }

    @Override
    public PackLocationInfo location() {
        return this.location;
    }

    @Override
    public @Nullable IoSupplier<InputStream> getRootResource(String... path) {
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> @Nullable T getMetadataSection(MetadataSectionType<T> metadataSerializer) {
        if (metadataSerializer == PackMetadataSection.SERVER_TYPE || metadataSerializer == PackMetadataSection.FALLBACK_TYPE) {
            return (T) new PackMetadataSection(
                    Component.literal("Valhelsia Core Generated Block Transforms"),
                    SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA).minorRange()
            );
        }
        return null;
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == PackType.SERVER_DATA ? Set.of(NAMESPACE) : Set.of();
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier location) {
        if (type != PackType.SERVER_DATA) {
            return null;
        }

        if (TRANSFORMABLES_LOCATION.equals(location) && !BlockTransformHelper.getBlockTransforms().isEmpty()) {
            return BlockTransformDataMapPackResources::encodeTransformables;
        }

        if (APPENDERS_LOCATION.equals(location) && !BlockTransformHelper.getTransformerAppenders().isEmpty()) {
            return BlockTransformDataMapPackResources::encodeAppenders;
        }

        return null;
    }

    @Override
    public void listResources(PackType type, String namespace, String directory, ResourceOutput output) {
        if (type != PackType.SERVER_DATA || !NAMESPACE.equals(namespace)) {
            return;
        }

        if (!BlockTransformHelper.getBlockTransforms().isEmpty() && matchesDirectory(directory, TRANSFORMABLES_PATH)) {
            output.accept(TRANSFORMABLES_LOCATION, BlockTransformDataMapPackResources::encodeTransformables);
        }

        if (!BlockTransformHelper.getTransformerAppenders().isEmpty() && matchesDirectory(directory, APPENDERS_PATH)) {
            output.accept(APPENDERS_LOCATION, BlockTransformDataMapPackResources::encodeAppenders);
        }
    }

    @Override
    public void close() {
    }

    private static boolean matchesDirectory(String directory, String resourcePath) {
        return directory.isEmpty() || resourcePath.startsWith(directory + "/");
    }

    private static InputStream encodeTransformables() {
        Map<ResourceKey<Block>, Map<ResourceKey<BlockTransformer>, BlockTransformer.BlockTransformData>> grouped = new LinkedHashMap<>();

        for (BlockTransformHelper.BlockTransformEntry entry : BlockTransformHelper.getBlockTransforms()) {
            Block block = entry.block().get();
            if (block == null) {
                LOGGER.warn("Skipping block transform for {} because block supplier returned null", entry.transformer().identifier());
                continue;
            }

            Optional<ResourceKey<Block>> keyOpt = BuiltInRegistries.BLOCK.getResourceKey(block);
            if (keyOpt.isEmpty()) {
                LOGGER.warn("Skipping block transform for unregistered block {} targeting {}", block, entry.transformer().identifier());
                continue;
            }

            BlockTransformer.BlockTransformData data = entry.transformData().get();
            if (data == null) {
                LOGGER.warn("Skipping block transform for {} targeting {} because transform data supplier returned null", keyOpt.get().identifier(), entry.transformer().identifier());
                continue;
            }

            ResourceKey<Block> blockKey = keyOpt.get();
            Map<ResourceKey<BlockTransformer>, BlockTransformer.BlockTransformData> perBlock = grouped.computeIfAbsent(blockKey, _ -> new LinkedHashMap<>());
            BlockTransformer.BlockTransformData previous = perBlock.put(entry.transformer(), data);
            if (previous != null) {
                LOGGER.warn("Duplicate block transform registered for block {} and transformer {}; overwriting previous entry", blockKey.identifier(), entry.transformer().identifier());
            }
        }

        Map<Either<TagKey<Block>, ResourceKey<Block>>, Optional<WithConditions<DataMapEntry<Transformable>>>> values = new LinkedHashMap<>();
        for (Map.Entry<ResourceKey<Block>, Map<ResourceKey<BlockTransformer>, BlockTransformer.BlockTransformData>> entry : grouped.entrySet()) {
            Transformable transformable = new Transformable(Map.copyOf(entry.getValue()));
            values.put(Either.right(entry.getKey()), Optional.of(new WithConditions<>(new DataMapEntry<>(transformable, false))));
        }

        return encodeDataMapFile(Registries.BLOCK, NeoForgeDataMaps.TRANSFORMABLES, values);
    }

    private static InputStream encodeAppenders() {
        Map<ResourceKey<BlockTransformer>, List<BlockTransformer.BlockTransformData>> grouped = new LinkedHashMap<>();

        for (BlockTransformHelper.TransformerAppendEntry entry : BlockTransformHelper.getTransformerAppenders()) {
            BlockTransformer.BlockTransformData data = entry.transformData().get();
            if (data == null) {
                LOGGER.warn("Skipping block transform appender for {} because transform data supplier returned null", entry.transformer().identifier());
                continue;
            }

            grouped.computeIfAbsent(entry.transformer(), _ -> new ArrayList<>()).add(data);
        }

        Map<Either<TagKey<BlockTransformer>, ResourceKey<BlockTransformer>>, Optional<WithConditions<DataMapEntry<BlockTransformAppender>>>> values = new LinkedHashMap<>();
        for (Map.Entry<ResourceKey<BlockTransformer>, List<BlockTransformer.BlockTransformData>> entry : grouped.entrySet()) {
            BlockTransformAppender appender = new BlockTransformAppender(List.copyOf(entry.getValue()));
            values.put(Either.right(entry.getKey()), Optional.of(new WithConditions<>(new DataMapEntry<>(appender, false))));
        }

        return encodeDataMapFile(Registries.BLOCK_TRANSFORMER, NeoForgeDataMaps.BLOCK_TRANSFORM_APPENDERS, values);
    }

    private static <T, R> InputStream encodeDataMapFile(
            ResourceKey<Registry<R>> registryKey,
            DataMapType<R, T> dataMapType,
            Map<Either<TagKey<R>, ResourceKey<R>>, Optional<WithConditions<DataMapEntry<T>>>> values
    ) {
        RegistryOps<JsonElement> ops = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY).createSerializationContext(JsonOps.INSTANCE);
        DataMapFile<T, R> file = new DataMapFile<>(false, values, List.of());
        JsonElement json = DataMapFile.codec(registryKey, dataMapType)
                .encodeStart(ops, file)
                .getOrThrow(error -> new IllegalStateException("Failed to encode virtual data map " + dataMapType.id() + ": " + error));

        return new ByteArrayInputStream(GSON.toJson(json).getBytes(StandardCharsets.UTF_8));
    }
}
