package it.hurts.sskirillss.relics.client.compat.model;

/**
 * Modern {@code CubeDeformation}: grows a box on each axis without changing its UV layout.
 */
public final class CubeDeformation {
    public static final CubeDeformation NONE = new CubeDeformation(0F);

    final float growX;
    final float growY;
    final float growZ;

    public CubeDeformation(float grow) {
        this(grow, grow, grow);
    }

    public CubeDeformation(float growX, float growY, float growZ) {
        this.growX = growX;
        this.growY = growY;
        this.growZ = growZ;
    }

    public CubeDeformation extend(float grow) {
        return new CubeDeformation(growX + grow, growY + grow, growZ + grow);
    }

    public CubeDeformation extend(float x, float y, float z) {
        return new CubeDeformation(growX + x, growY + y, growZ + z);
    }
}
