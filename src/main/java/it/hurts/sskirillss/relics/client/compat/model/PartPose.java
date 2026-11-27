package it.hurts.sskirillss.relics.client.compat.model;

/**
 * Modern {@code PartPose}: a part's pivot (in pixels) and rotation (in radians).
 */
public final class PartPose {
    public static final PartPose ZERO = new PartPose(0F, 0F, 0F, 0F, 0F, 0F);

    public final float x;
    public final float y;
    public final float z;
    public final float xRot;
    public final float yRot;
    public final float zRot;

    private PartPose(float x, float y, float z, float xRot, float yRot, float zRot) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.xRot = xRot;
        this.yRot = yRot;
        this.zRot = zRot;
    }

    public static PartPose offset(float x, float y, float z) {
        return new PartPose(x, y, z, 0F, 0F, 0F);
    }

    public static PartPose rotation(float xRot, float yRot, float zRot) {
        return new PartPose(0F, 0F, 0F, xRot, yRot, zRot);
    }

    public static PartPose offsetAndRotation(float x, float y, float z, float xRot, float yRot, float zRot) {
        return new PartPose(x, y, z, xRot, yRot, zRot);
    }
}
