package it.hurts.sskirillss.relics.client.compat.model;

/**
 * Modern packed light values (block light in bits 4-7, sky light in bits 20-23), as 1.7.10 brightness values.
 */
public final class LightTexture {
    public static final int FULL_BRIGHT = 0xF000F0;
    public static final int FULL_SKY = 0xF00000;
    public static final int FULL_BLOCK = 0xF0;

    private LightTexture() {
    }

    public static int pack(int blockLight, int skyLight) {
        return blockLight << 4 | skyLight << 20;
    }

    public static int block(int packed) {
        return (packed & 0xFFFF) >> 4;
    }

    public static int sky(int packed) {
        return packed >> 20 & 0xFFFF;
    }
}
