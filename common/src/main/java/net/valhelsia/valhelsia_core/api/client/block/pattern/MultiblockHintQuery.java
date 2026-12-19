package net.valhelsia.valhelsia_core.api.client.block.pattern;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;
import net.valhelsia.valhelsia_core.api.common.block.pattern.UpwardsBlockPattern;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

@FunctionalInterface
public interface MultiblockHintQuery {

    Optional<UpwardsBlockPattern.Mismatch> findAimedMismatch(LocalPlayer player, @Nullable HitResult hitResult);
}
