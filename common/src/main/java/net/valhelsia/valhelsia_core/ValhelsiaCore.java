package net.valhelsia.valhelsia_core;

import net.minecraft.core.Registry;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.CreativeModeTab;
import net.valhelsia.valhelsia_core.api.client.ClientSetupHelper;
import net.valhelsia.valhelsia_core.api.common.platform.ValhelsiaPlatform;
import net.valhelsia.valhelsia_core.api.common.registry.ValhelsiaRegistry;
import net.valhelsia.valhelsia_core.core.ModDefinition;
import net.valhelsia.valhelsia_core.core.registry.ModRegistryCollector;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public abstract class ValhelsiaCore {
    public static final String MOD_ID = "valhelsia_core";
    public static ValhelsiaCore INSTANCE;

    private static final Map<String, ModDefinition> VALHELSIA_MODS = new ConcurrentHashMap<>();

    public static final ModDefinition MOD = ModDefinition.of(MOD_ID);

    public ValhelsiaCore() {
        INSTANCE = this;
    }

    public void init() {
        MOD.configure()
                .addRegistryCollector(ModRegistryCollector::new)
                .register();
    }

    public static ModDefinition getOrCreateModDefinition(String modId, Function<String, ModDefinition> factory) {
        return VALHELSIA_MODS.computeIfAbsent(modId, factory);
    }

    public static Optional<ModDefinition> getModDefinition(String modId) {
        return Optional.ofNullable(VALHELSIA_MODS.get(modId));
    }

    public static Collection<ModDefinition> getModDefinitions() {
        return Collections.unmodifiableCollection(VALHELSIA_MODS.values());
    }

    public abstract ValhelsiaPlatform getPlatform();

    public abstract void scheduleCommonSetup(String modId, Runnable commonSetup);

    public abstract void scheduleClientSetup(String modId, Supplier<Consumer<ClientSetupHelper>> clientSetup);

    public abstract void scheduleClientRegistry(String modId, Runnable clientRegistryTask);

    public abstract void registerBuiltinPack(String modId, Identifier id, PackType packType, Component title, boolean alwaysEnabled, BooleanSupplier condition);

    public abstract <T> ValhelsiaRegistry<T> createRegistry(ResourceKey<? extends Registry<T>> key, String modId);

    public abstract <T> ValhelsiaRegistry<T> createClientRegistry(ResourceKey<? extends Registry<T>> key, String modId);

    public abstract <T> Registry<T> createCustomRegistry(String modId, ResourceKey<Registry<T>> key, boolean sync);

    public abstract Supplier<CreativeModeTab> createCreativeTab(Consumer<CreativeModeTab.Builder> consumer);

    public abstract void registerBlockTransform(ResourceKey<BlockTransformer> transformer, Supplier<BlockTransformer.BlockTransformData> transformData);

    public void registerBlockTransform(ResourceKey<BlockTransformer> transformer, BlockTransformer.BlockTransformData transformData) {
        this.registerBlockTransform(transformer, () -> transformData);
    }
}
