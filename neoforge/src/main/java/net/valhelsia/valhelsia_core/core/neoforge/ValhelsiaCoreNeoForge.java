package net.valhelsia.valhelsia_core.core.neoforge;

import net.minecraft.core.Registry;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.valhelsia.valhelsia_core.ValhelsiaCore;
import net.valhelsia.valhelsia_core.api.client.ClientSetupHelper;
import net.valhelsia.valhelsia_core.api.client.neoforge.NeoForgeClientSetupHelper;
import net.valhelsia.valhelsia_core.api.client.registry.neoforge.NeoForgeClientRegistries;
import net.valhelsia.valhelsia_core.api.common.platform.ValhelsiaPlatform;
import net.valhelsia.valhelsia_core.api.common.platform.neoforge.NeoForgePlatform;
import net.valhelsia.valhelsia_core.api.common.registry.ValhelsiaRegistry;
import net.valhelsia.valhelsia_core.api.common.registry.neoforge.ValhelsiaRegistryImpl;
import net.valhelsia.valhelsia_core.client.ModClientSetup;
import net.valhelsia.valhelsia_core.common.BlockTransformDataMapPackResources;
import net.valhelsia.valhelsia_core.common.CommonSetup;
import net.valhelsia.valhelsia_core.core.ModDefinition;
import net.valhelsia.valhelsia_core.core.registry.neoforge.ModNeoForgeRegistryCollector;

import java.util.function.Consumer;
import java.util.function.Supplier;

@Mod(ValhelsiaCore.MOD_ID)
public class ValhelsiaCoreNeoForge extends ValhelsiaCore {

    public ValhelsiaCoreNeoForge(IEventBus modEventBus) {
        this.init();

        ModDefinition.of(ValhelsiaCore.MOD_ID)
                .configure()
                .addRegistryCollector(ModNeoForgeRegistryCollector::new)
                .addEventHandler(new ModEventHandler(modEventBus))
                .register();
    }

    @Override
    public ValhelsiaPlatform getPlatform() {
        return NeoForgePlatform.INSTANCE;
    }

    @Override
    public void scheduleCommonSetup(String modId, Runnable commonSetup) {
        ModList.get().getModContainerById(modId)
                .map(ModContainer::getEventBus)
                .ifPresentOrElse(eventBus -> eventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(commonSetup)), () -> {
                    throw new IllegalStateException("Could not find event bus for mod '" + modId + "'");
                });
    }

    @Override
    public void scheduleClientSetup(String modId, Supplier<Consumer<ClientSetupHelper>> clientSetup) {
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            NeoForgeClientSetupHelper helper = new NeoForgeClientSetupHelper();

            clientSetup.get().accept(helper);

            new ModClientSetup(modId, helper);
        }
    }

    @Override
    public void scheduleClientRegistry(String modId, Runnable clientRegistryTask) {
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            clientRegistryTask.run();
        }
    }

    @Override
    public <T> ValhelsiaRegistry<T> createRegistry(ResourceKey<? extends Registry<T>> key, String modId) {
        return new ValhelsiaRegistryImpl<>(modId, key);
    }

    @Override
    public <T> ValhelsiaRegistry<T> createClientRegistry(ResourceKey<? extends Registry<T>> key, String modId) {
        return NeoForgeClientRegistries.create(key, modId);
    }

    @Override
    public Supplier<CreativeModeTab> createCreativeTab(Consumer<CreativeModeTab.Builder> consumer) {
        var builder = CreativeModeTab.builder();

        consumer.accept(builder);

        return builder::build;
    }

    @Override
    public void registerBlockTransform(ResourceKey<BlockTransformer> transformer, Supplier<BlockTransformer.BlockTransformData> transformData) {
    }

    public static class ModEventHandler extends ValhelsiaNeoForgeEventHandler {

        public ModEventHandler(IEventBus modEventBus) {
            super(modEventBus);
        }

        @Override
        public void registerModEvents(IEventBus modEventBus) {
            modEventBus.register(new CommonSetup());
            modEventBus.addListener(BlockTransformDataMapPackResources::addPackFinders);
        }

        @Override
        public void registerGameEvents(IEventBus gameEventBus) {
        }
    }
}
