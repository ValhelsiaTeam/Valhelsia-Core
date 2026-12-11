package net.valhelsia.valhelsia_core.api.client.neoforge;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.SkullBlock;
import net.valhelsia.valhelsia_core.api.client.ClientSetupHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * @author Valhelsia Team - stal111
 * @since 2023-06-22
 */
public class NeoForgeClientSetupHelper implements ClientSetupHelper {

    private final List<SkullModelDefinition> skullModels = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void registerSkullModel(SkullBlock.Type type, Function<EntityModelSet, SkullModelBase> model, @Nullable Identifier skullTexture) {
        this.skullModels.add(new SkullModelDefinition(type, model, skullTexture));
    }

    public List<SkullModelDefinition> getSkullModels() {
        return this.skullModels;
    }

    public record SkullModelDefinition(
            SkullBlock.Type type,
            Function<EntityModelSet, SkullModelBase> model,
            Identifier skullTexture
    ) {
    }
}
