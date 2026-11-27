package it.hurts.sskirillss.relics.client.compat.model;

/**
 * Modern hurt/white overlay values. 1.7.10 tints hurt entities itself, so the overlay is ignored when drawing.
 */
public final class OverlayTexture {
    public static final int NO_WHITE_U = 0;
    public static final int RED_OVERLAY_V = 3;
    public static final int WHITE_OVERLAY_V = 10;
    public static final int NO_OVERLAY = pack(NO_WHITE_U, WHITE_OVERLAY_V);

    private OverlayTexture() {
    }

    public static int pack(int u, int v) {
        return u | v << 16;
    }
}
