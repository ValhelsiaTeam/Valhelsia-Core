package net.valhelsia.valhelsia_core.client.event;

import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.valhelsia.valhelsia_core.api.client.neoforge.NeoForgeClientSetupHelper;

import java.util.function.Supplier;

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

    @SubscribeEvent
    public void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        this.helper.getLayerDefinitions().forEach(definition -> {
            event.registerLayerDefinition(definition.layerLocation(), definition.supplier());
        });
    }

    @SubscribeEvent
    public void onRegisterBlockTintSources(RegisterColorHandlersEvent.BlockTintSources event) {
        this.helper.getBlockTintSources().forEach(definition -> {
            Block[] blocks = definition.blocks().stream()
                    .map(Supplier::get)
                    .toArray(Block[]::new);

            event.register(definition.tintSources(), blocks);
        });
    }
}
