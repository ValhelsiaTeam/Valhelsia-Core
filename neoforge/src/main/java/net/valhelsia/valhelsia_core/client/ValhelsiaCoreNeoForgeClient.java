package net.valhelsia.valhelsia_core.client;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.valhelsia.valhelsia_core.api.client.block.pattern.MultiblockHintManager;
import net.valhelsia.valhelsia_core.api.common.block.pattern.MultiblockHints;

public final class ValhelsiaCoreNeoForgeClient {

    private ValhelsiaCoreNeoForgeClient() {
    }

    public static void registerGameEvents(IEventBus gameEventBus) {
        MultiblockHintManager manager = MultiblockHintManager.getInstance();
        MultiblockHints.setRenderer(manager);
        gameEventBus.addListener((ClientTickEvent.Post _) -> manager.tick(Minecraft.getInstance()));
    }
}
