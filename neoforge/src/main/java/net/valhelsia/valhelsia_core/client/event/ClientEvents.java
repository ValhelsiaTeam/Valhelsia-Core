package net.valhelsia.valhelsia_core.client.event;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.valhelsia.valhelsia_core.api.client.neoforge.NeoForgeClientSetupHelper;

/**
 * @author Valhelsia Team - stal111
 * @since 11.03.2024
 */
public class ClientEvents {

    private final String modId;
    private final NeoForgeClientSetupHelper helper;

    public ClientEvents(String modId, NeoForgeClientSetupHelper helper) {
        this.modId = modId;
        this.helper = helper;
    }

    @SubscribeEvent
    public void onRegisterRenderers(EntityRenderersEvent.CreateSkullModels event) {
        this.helper.getSkullModels().forEach(definition -> {
            event.registerSkullModel(definition.type(), definition.model(), definition.skullTexture());
        });
    }
}
