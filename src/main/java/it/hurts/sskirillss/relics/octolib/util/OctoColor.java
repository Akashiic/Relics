package it.hurts.sskirillss.relics.octolib.util;

/**
 * Immutable RGBA color with float channels (OctoLib {@code OctoColor}).
 */
public record OctoColor(float r, float g, float b, float a) {
    public static final OctoColor WHITE = new OctoColor(1F, 1F, 1F, 1F);
    public static final OctoColor BLACK = new OctoColor(0F, 0F, 0F, 1F);
    public static final OctoColor TRANSPARENT = new OctoColor(1F, 1F, 1F, 0F);
    public static final OctoColor RED = new OctoColor(1F, 0F, 0F, 1F);
    public static final OctoColor BLUE = new OctoColor(0F, 0F, 1F, 1F);

    public OctoColor(int argb) {
        this((argb >> 16 & 255) / 255F, (argb >> 8 & 255) / 255F, (argb & 255) / 255F, (argb >>> 24) / 255F);
    }

    /** OctoLib's name for {@link #toARGB()}. */
    public int getARGB() {
        return toARGB();
    }

    public int toARGB() {
        return (int) (a * 255F) << 24 | (int) (r * 255F) << 16 | (int) (g * 255F) << 8 | (int) (b * 255F);
    }

    public int getRGB() {
        return toARGB();
    }

    public OctoColor withAlpha(float alpha) {
        return new OctoColor(r, g, b, alpha);
    }

    public static OctoColor lerp(OctoColor from, OctoColor to, float t) {
        return new OctoColor(from.r + (to.r - from.r) * t, from.g + (to.g - from.g) * t, from.b + (to.b - from.b) * t, from.a + (to.a - from.a) * t);
    }

    public OctoColor lerp(OctoColor to, float t) {
        return lerp(this, to, t);
    }

    /**
     * Color at {@code t} (0..1) along evenly spaced stops.
     */
    public static OctoColor gradient(OctoColor[] stops, float t) {
        if (stops.length == 0)
            return WHITE;

        if (stops.length == 1)
            return stops[0];

        float scaled = Math.max(0F, Math.min(1F, t)) * (stops.length - 1);
        int index = Math.min((int) scaled, stops.length - 2);

        return lerp(stops[index], stops[index + 1], scaled - index);
    }
}
