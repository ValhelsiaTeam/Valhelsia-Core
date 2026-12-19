package net.valhelsia.valhelsia_core.api.client.block.pattern;

public record MultiblockHintEffects(
        MultiblockScanEffect scanEffect,
        MultiblockHintGizmo.CellDecorator cellDecorator
) {

    public static final MultiblockHintEffects DEFAULT = new MultiblockHintEffects(
            MultiblockScanEffect.NONE,
            MultiblockHintGizmo.CellDecorator.NONE
    );
}
