package net.valhelsia.valhelsia_core.core;

import net.valhelsia.valhelsia_core.ValhelsiaCore;
import net.valhelsia.valhelsia_core.api.client.ClientSetupHelper;
import net.valhelsia.valhelsia_core.api.client.registry.ClientRegistryCollector;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryCollector;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryManager;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Central mod definition handle managing a mod's common registries, client registries,
 * event handlers, and client setup callbacks across loaders.
 *
 * @author Valhelsia Team
 * @since 2022-11-02
 */
public final class ModDefinition {

    private final String modId;
    private final RegistryManager registryManager;
    private volatile @Nullable RegistryManager clientRegistryManager;
    private final List<ValhelsiaEventHandler> eventHandlers = new CopyOnWriteArrayList<>();

    private ModDefinition(String modId) {
        this.modId = modId;
        this.registryManager = new RegistryManager(modId);
    }

    public static ModDefinition of(String modId) {
        return ValhelsiaCore.getOrCreateModDefinition(modId, ModDefinition::new);
    }

    public String getModId() {
        return this.modId;
    }

    public RegistryManager getRegistryManager() {
        return this.registryManager;
    }

    public RegistryManager getClientRegistryManager() {
        RegistryManager manager = this.clientRegistryManager;

        if (manager == null) {
            throw new IllegalStateException("Client RegistryManager for '" + this.modId + "' is not initialized (either running on a dedicated server or accessed before client registry initialization)");
        }

        return manager;
    }

    public List<ValhelsiaEventHandler> getEventHandlers() {
        return Collections.unmodifiableList(this.eventHandlers);
    }

    public Configurator configure() {
        return new Configurator(this);
    }

    private synchronized RegistryManager getOrCreateClientRegistryManager() {
        if (this.clientRegistryManager == null) {
            this.clientRegistryManager = new RegistryManager(this.modId);
        }

        return this.clientRegistryManager;
    }

    public static final class Configurator {

        private final ModDefinition definition;
        private final List<Function<String, ? extends RegistryCollector>> registryCollectors = new ArrayList<>();
        private final List<Supplier<Function<String, ? extends ClientRegistryCollector>>> clientRegistryCollectors = new ArrayList<>();
        private final List<ValhelsiaEventHandler> eventHandlers = new ArrayList<>();
        private final List<Runnable> commonSetups = new ArrayList<>();
        private final List<Supplier<Consumer<ClientSetupHelper>>> clientSetups = new ArrayList<>();

        private Configurator(ModDefinition definition) {
            this.definition = definition;
        }

        public Configurator addRegistryCollector(Function<String, ? extends RegistryCollector> collectorFactory) {
            this.registryCollectors.add(collectorFactory);

            return this;
        }

        public Configurator addClientRegistryCollector(Supplier<Function<String, ? extends ClientRegistryCollector>> collectorFactory) {
            this.clientRegistryCollectors.add(collectorFactory);

            return this;
        }

        public Configurator addEventHandler(ValhelsiaEventHandler eventHandler) {
            this.eventHandlers.add(eventHandler);

            return this;
        }

        public Configurator addCommonSetup(Runnable commonSetup) {
            this.commonSetups.add(commonSetup);

            return this;
        }

        public Configurator addClientSetup(Supplier<Consumer<ClientSetupHelper>> clientSetup) {
            this.clientSetups.add(clientSetup);

            return this;
        }

        public ModDefinition register() {
            if (!this.registryCollectors.isEmpty()) {
                for (var factory : this.registryCollectors) {
                    this.definition.registryManager.addCollector(factory.apply(this.definition.modId));
                }

                this.definition.registryManager.register();
            }

            for (Runnable commonSetup : this.commonSetups) {
                ValhelsiaCore.INSTANCE.scheduleCommonSetup(this.definition.modId, commonSetup);
            }

            for (ValhelsiaEventHandler handler : this.eventHandlers) {
                this.definition.eventHandlers.add(handler);
                handler.register();
            }

            if (!this.clientRegistryCollectors.isEmpty()) {
                List<Supplier<Function<String, ? extends ClientRegistryCollector>>> collectors = List.copyOf(this.clientRegistryCollectors);

                ValhelsiaCore.INSTANCE.scheduleClientRegistry(this.definition.modId, () -> {
                    RegistryManager clientManager = this.definition.getOrCreateClientRegistryManager();

                    for (var supplier : collectors) {
                        clientManager.addCollector(supplier.get().apply(this.definition.modId));
                    }

                    clientManager.register();
                });
            }

            for (var clientSetup : this.clientSetups) {
                ValhelsiaCore.INSTANCE.scheduleClientSetup(this.definition.modId, clientSetup);
            }

            return this.definition;
        }
    }
}
