package net.valhelsia.valhelsia_core.client;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.valhelsia.valhelsia_core.api.client.neoforge.NeoForgeClientSetupHelper;
import net.valhelsia.valhelsia_core.client.event.ClientEvents;

/**
 * @author Valhelsia Team - stal111
 * @since 2023-08-03
 */
public class ModClientSetup {

    public ModClientSetup(String modId, NeoForgeClientSetupHelper helper) {
        ModList.get().getModContainerById(modId)
                .map(ModContainer::getEventBus)
                .ifPresentOrElse(eventBus -> eventBus.register(new ClientEvents(modId, helper)), () -> {
                    throw new IllegalStateException("Could not find event bus for mod '" + modId + "'");
                });
    }
}
