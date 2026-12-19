package net.valhelsia.valhelsia_core.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.valhelsia.valhelsia_core.ValhelsiaCoreFabric;
import net.valhelsia.valhelsia_core.api.client.block.pattern.MultiblockHintManager;
import net.valhelsia.valhelsia_core.api.client.fabric.FabricClientSetupHelper;
import net.valhelsia.valhelsia_core.api.common.block.pattern.MultiblockHints;

/**
 * @author Valhelsia Team - stal111
 * @since 2023-06-13
 */
public class ValhelsiaCoreFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MultiblockHintManager manager = MultiblockHintManager.getInstance();
        MultiblockHints.setRenderer(manager);
        ClientTickEvents.END_CLIENT_TICK.register(manager::tick);

        FabricClientSetupHelper helper = new FabricClientSetupHelper();

        ValhelsiaCoreFabric.runClientInit(setup -> setup.get().accept(helper));
    }
}
