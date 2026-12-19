package net.valhelsia.valhelsia_core.api.common.block.pattern;

/**
 * Visual hint style for a cell in a multiblock pattern.
 */
public record MultiblockHintStyle(int strokeColor, int fillColor, float xrayAlphaScale, Motif motif) {

    public static final float DEFAULT_XRAY_ALPHA = 0.26F;
    public static final float OBSTRUCTION_XRAY_ALPHA = 0.50F;

    public static final MultiblockHintStyle DEFAULT = of(0xE6A974FF, 0x24A974FF);
    public static final MultiblockHintStyle OBSTRUCTION = new MultiblockHintStyle(0xE6E84343, 0x28E84343, OBSTRUCTION_XRAY_ALPHA, Motif.CROSS);

    public static MultiblockHintStyle of(int strokeColor, int fillColor) {
        return new MultiblockHintStyle(strokeColor, fillColor, DEFAULT_XRAY_ALPHA, Motif.NONE);
    }

    public static MultiblockHintStyle of(int strokeColor, int fillColor, Motif motif) {
        return new MultiblockHintStyle(strokeColor, fillColor, DEFAULT_XRAY_ALPHA, motif);
    }

    public enum Motif {
        NONE,
        SQUARE,
        DIAMOND,
        CROSS
    }
}
