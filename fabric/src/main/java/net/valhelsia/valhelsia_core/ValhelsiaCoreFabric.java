package net.valhelsia.valhelsia_core;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.BlockTransformerEvents;
import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import net.minecraft.core.Registry;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.component.BlockTransformers;
import net.valhelsia.valhelsia_core.api.client.ClientSetupHelper;
import net.valhelsia.valhelsia_core.api.client.registry.fabric.ValhelsiaClientRegistryImpl;
import net.valhelsia.valhelsia_core.api.common.helper.BlockTransformHelper;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryManager;
import net.valhelsia.valhelsia_core.api.common.registry.ValhelsiaRegistry;
import net.valhelsia.valhelsia_core.api.common.registry.fabric.ValhelsiaRegistryImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ValhelsiaCoreFabric extends ValhelsiaCore implements ModInitializer, PreLaunchEntrypoint {
    public static final List<Supplier<Consumer<ClientSetupHelper>>> CLIENT_SETUPS = new ArrayList<>();
    public static final List<Supplier<RegistryManager>> CLIENT_REGISTRIES = new ArrayList<>();
    private final List<BlockTransformHelper.TransformerAppendEntry> deferredBlockTransforms = new CopyOnWriteArrayList<>();

    @Override
    public void onPreLaunch() {
    }

    @Override
    public void onInitialize() {
        this.init();

        BlockTransformerEvents.MODIFY.register((key, transforms, _, _) -> {
            for (BlockTransformHelper.TransformerAppendEntry entry : this.deferredBlockTransforms) {
                if (entry.transformer().equals(key)) {
                    BlockTransformer.BlockTransformData data = entry.transformData().get();
                    if (data != null) {
                        transforms.add(data);
                    }
                }
            }
        });
    }

    @Override
    public void scheduleClientSetup(String modId, Supplier<Consumer<ClientSetupHelper>> clientSetup) {
        CLIENT_SETUPS.add(clientSetup);
    }

    @Override
    public void scheduleClientRegistry(String modId, Supplier<RegistryManager> clientRegistryManager) {
        CLIENT_REGISTRIES.add(clientRegistryManager);
    }

    @Override
    public <T> ValhelsiaRegistry<T> createRegistry(ResourceKey<? extends Registry<T>> key, String modId) {
        return new ValhelsiaRegistryImpl<>(modId, key);
    }

    @Override
    public <T> ValhelsiaRegistry<T> createClientRegistry(ResourceKey<? extends Registry<T>> key, String modId) {
        return new ValhelsiaClientRegistryImpl<>(modId, key);
    }

    @Override
    public Supplier<CreativeModeTab> createCreativeTab(Consumer<CreativeModeTab.Builder> consumer) {
        var builder = CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 1);

        consumer.accept(builder);

        return builder::build;
    }

    @Override
    public void registerBlockTransform(ResourceKey<BlockTransformer> transformer, Supplier<BlockTransformer.BlockTransformData> transformData) {
        this.deferredBlockTransforms.add(new BlockTransformHelper.TransformerAppendEntry(transformer, transformData));
    }

    @Override
    public void registerBlockTransform(ResourceKey<BlockTransformer> transformer, BlockTransformer.BlockTransformData transformData) {
        if (transformer.equals(BlockTransformers.AXE)) {
            BlockTransformerHelper.registerAxe(transformData);
        } else if (transformer.equals(BlockTransformers.HOE)) {
            BlockTransformerHelper.registerHoe(transformData);
        } else if (transformer.equals(BlockTransformers.SHOVEL)) {
            BlockTransformerHelper.registerShovel(transformData);
        } else {
            this.deferredBlockTransforms.add(new BlockTransformHelper.TransformerAppendEntry(transformer, () -> transformData));
        }
    }
}