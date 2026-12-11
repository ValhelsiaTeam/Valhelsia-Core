package net.valhelsia.valhelsia_core.api.client;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.SkullBlock;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

/**
 * @author Valhelsia Team - stal111
 * @since 2023-06-21
 */
public interface ClientSetupHelper {

    void registerSkullModel(SkullBlock.Type type, Function<EntityModelSet, SkullModelBase> model, @Nullable Identifier skullTexture);

}
