package net.valhelsia.valhelsia_core;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.fabricmc.fabric.api.item.v1.BlockTransformerEvents;
import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import net.minecraft.core.Registry;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.component.BlockTransformers;
import net.valhelsia.valhelsia_core.api.client.ClientSetupHelper;
import net.valhelsia.valhelsia_core.api.client.registry.fabric.ValhelsiaClientRegistryImpl;
import net.valhelsia.valhelsia_core.api.common.helper.BlockTransformHelper;
import net.valhelsia.valhelsia_core.api.common.platform.ValhelsiaPlatform;
import net.valhelsia.valhelsia_core.api.common.platform.fabric.FabricPlatform;
import net.valhelsia.valhelsia_core.api.common.registry.ValhelsiaRegistry;
import net.valhelsia.valhelsia_core.api.common.registry.fabric.ValhelsiaRegistryImpl;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ValhelsiaCoreFabric extends ValhelsiaCore implements ModInitializer, PreLaunchEntrypoint {
    private static final Object CLIENT_INIT_LOCK = new Object();
    private static final Queue<Runnable> CLIENT_REGISTRIES = new ConcurrentLinkedQueue<>();
    private static final Queue<Supplier<Consumer<ClientSetupHelper>>> CLIENT_SETUPS = new ConcurrentLinkedQueue<>();
    private static volatile boolean clientInitialized;
    private static volatile Consumer<Supplier<Consumer<ClientSetupHelper>>> clientSetupExecutor;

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

    public static void runClientInit(Consumer<Supplier<Consumer<ClientSetupHelper>>> setupExecutor) {
        synchronized (CLIENT_INIT_LOCK) {
            clientSetupExecutor = setupExecutor;
            clientInitialized = true;

            Runnable registryTask;
            while ((registryTask = CLIENT_REGISTRIES.poll()) != null) {
                registryTask.run();
            }

            Supplier<Consumer<ClientSetupHelper>> clientSetup;
            while ((clientSetup = CLIENT_SETUPS.poll()) != null) {
                setupExecutor.accept(clientSetup);
            }
        }
    }

    @Override
    public ValhelsiaPlatform getPlatform() {
        return FabricPlatform.INSTANCE;
    }

    @Override
    public void scheduleCommonSetup(String modId, Runnable commonSetup) {
        commonSetup.run();
    }

    @Override
    public void scheduleClientSetup(String modId, Supplier<Consumer<ClientSetupHelper>> clientSetup) {
        synchronized (CLIENT_INIT_LOCK) {
            if (clientInitialized) {
                clientSetupExecutor.accept(clientSetup);
            } else {
                CLIENT_SETUPS.add(clientSetup);
            }
        }
    }

    @Override
    public void scheduleClientRegistry(String modId, Runnable clientRegistryTask) {
        synchronized (CLIENT_INIT_LOCK) {
            if (clientInitialized) {
                clientRegistryTask.run();
            } else {
                CLIENT_REGISTRIES.add(clientRegistryTask);
            }
        }
    }

    @Override
    public void registerBuiltinPack(String modId, Identifier id, PackType packType, Component title, boolean alwaysEnabled, BooleanSupplier condition) {
        if (!condition.getAsBoolean()) {
            return;
        }

        Identifier packId = id.getPath().startsWith("resourcepacks/")
                ? Identifier.fromNamespaceAndPath(id.getNamespace(), id.getPath().substring("resourcepacks/".length()))
                : id;

        FabricLoader.getInstance().getModContainer(modId).ifPresentOrElse(
                container -> ResourceLoader.registerBuiltinPack(
                        packId,
                        container,
                        title,
                        alwaysEnabled ? PackActivationType.ALWAYS_ENABLED : PackActivationType.NORMAL
                ),
                () -> {
                    throw new IllegalStateException("Could not find mod container for mod '" + modId + "'");
                }
        );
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
    public <T> Registry<T> createCustomRegistry(String modId, ResourceKey<Registry<T>> key, boolean sync) {
        var builder = FabricRegistryBuilder.create(key);

        if (sync) {
            builder.attribute(RegistryAttribute.SYNCED);
        }

        return builder.buildAndRegister();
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
