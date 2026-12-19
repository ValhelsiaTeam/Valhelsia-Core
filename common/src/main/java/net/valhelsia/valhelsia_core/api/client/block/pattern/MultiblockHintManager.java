package net.valhelsia.valhelsia_core.api.client.block.pattern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.valhelsia.valhelsia_core.api.common.block.pattern.MultiblockHints;
import net.valhelsia.valhelsia_core.api.common.block.pattern.UpwardsBlockPattern;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class MultiblockHintManager implements MultiblockHints.Renderer, MultiblockHintQuery {

    private static final MultiblockHintManager INSTANCE = new MultiblockHintManager();

    private final Map<Identifier, MultiblockHintEffects> effectsById = new ConcurrentHashMap<>();
    @Nullable
    private PinnedMultiblock pinned;
    private int scanRingGeneration;

    private MultiblockHintManager() {
    }

    public static MultiblockHintManager getInstance() {
        return INSTANCE;
    }

    public void registerEffects(Identifier id, MultiblockHintEffects effects) {
        this.effectsById.put(id, effects);
    }

    @Override
    public void togglePin(Level level, UpwardsBlockPattern pattern, BlockPos originPos, BlockPos anchorPos, @Nullable Direction preferredForwards) {
        if (this.pinned != null && this.pinned.isSameTarget(level.dimension(), pattern, originPos)) {
            this.clear();
            return;
        }

        Optional<PinnedMultiblock> next = PinnedMultiblock.create(level, pattern, originPos, anchorPos, preferredForwards, this.effectsFor(pattern));

        if (next.isEmpty()) {
            this.clear();
            return;
        }

        this.pinned = next.get();
        this.emitScanEffect(this.pinned);
    }

    @Override
    public void clear() {
        this.pinned = null;
        this.scanRingGeneration++;
    }

    public void tick(Minecraft minecraft) {
        PinnedMultiblock blueprint = this.pinned;
        if (blueprint == null) {
            return;
        }

        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;

        if (level == null || player == null || !blueprint.isValid(level, player)) {
            this.clear();
            return;
        }

        if (!blueprint.refresh(level)) {
            this.emitScanEffect(blueprint);
            this.pinned = null;
            return;
        }

        this.renderMismatches(blueprint, player);
    }

    @Override
    public Optional<UpwardsBlockPattern.Mismatch> findAimedMismatch(LocalPlayer player, @Nullable HitResult hitResult) {
        return this.pinned != null ? this.pinned.findAimedMismatch(player, hitResult) : Optional.empty();
    }

    private MultiblockHintEffects effectsFor(UpwardsBlockPattern pattern) {
        Identifier id = pattern.getHintEffectsId();
        return id != null ? this.effectsById.getOrDefault(id, MultiblockHintEffects.DEFAULT) : MultiblockHintEffects.DEFAULT;
    }

    private void renderMismatches(PinnedMultiblock blueprint, LocalPlayer player) {
        BlockState focusedBlock = blueprint.resolveFocusedBlock(player);
        MultiblockHintGizmo.CellDecorator cellDecorator = blueprint.effects().cellDecorator();

        for (UpwardsBlockPattern.Mismatch mismatch : blueprint.mismatches()) {
            MultiblockHintGizmo.submit(
                    mismatch.pos(),
                    mismatch.style(),
                    mismatch.occupied(),
                    blueprint.pinnedAtMillis(),
                    blueprint.rippleDelayFor(mismatch.pos()),
                    blueprint.focusFor(mismatch, focusedBlock),
                    cellDecorator
            );
        }
    }

    private void emitScanEffect(PinnedMultiblock blueprint) {
        int generation = ++this.scanRingGeneration;
        blueprint.effects().scanEffect().emit(blueprint.scanOriginPos(), blueprint.scanRadius(), () -> this.scanRingGeneration == generation);
    }
}
