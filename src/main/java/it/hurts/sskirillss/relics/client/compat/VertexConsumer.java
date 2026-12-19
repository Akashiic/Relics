package it.hurts.sskirillss.relics.client.compat;

import net.minecraft.client.renderer.Tessellator;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * Modern-style vertex builder over the 1.7.10 {@link Tessellator}. Attributes are buffered until the next
 * {@code addVertex}/{@link #endVertex()}, because the Tessellator takes color/UV/brightness before the position.
 */
public final class VertexConsumer {
    private final Tessellator tessellator;
    private final Vector4f scratch = new Vector4f();

    private boolean pending;
    private double x;
    private double y;
    private double z;
    private boolean hasUv;
    private double u;
    private double v;
    private boolean hasColor;
    private int color;
    private int light = -1;
    private boolean hasNormal;
    private float nx;
    private float ny;
    private float nz;

    VertexConsumer(Tessellator tessellator) {
        this.tessellator = tessellator;
    }

    /**
     * A consumer writing into the given Tessellator, which the caller starts and draws.
     */
    public static VertexConsumer of(Tessellator tessellator) {
        return new VertexConsumer(tessellator);
    }

    public VertexConsumer addVertex(float x, float y, float z) {
        flush();

        this.pending = true;
        this.x = x;
        this.y = y;
        this.z = z;

        return this;
    }

    public VertexConsumer addVertex(Matrix4f matrix, float x, float y, float z) {
        scratch.set(x, y, z, 1F);
        matrix.transform(scratch);

        return addVertex(scratch.x, scratch.y, scratch.z);
    }

    public VertexConsumer addVertex(PoseStack.Pose pose, float x, float y, float z) {
        return addVertex(pose.pose(), x, y, z);
    }

    public VertexConsumer setUv(float u, float v) {
        this.hasUv = true;
        this.u = u;
        this.v = v;

        return this;
    }

    public VertexConsumer setColor(int argb) {
        this.hasColor = true;
        this.color = argb;

        return this;
    }

    public VertexConsumer setColor(int r, int g, int b, int a) {
        return setColor((a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | (b & 255));
    }

    public VertexConsumer setColor(float r, float g, float b, float a) {
        return setColor((int) (r * 255F), (int) (g * 255F), (int) (b * 255F), (int) (a * 255F));
    }

    public VertexConsumer setLight(int packedLight) {
        this.light = packedLight;

        return this;
    }

    public VertexConsumer setUv2(int u, int v) {
        return setLight((v & 0xFFFF) << 16 | (u & 0xFFFF));
    }

    public VertexConsumer setOverlay(int overlay) {
        return this;
    }

    public VertexConsumer setNormal(float x, float y, float z) {
        this.hasNormal = true;
        this.nx = x;
        this.ny = y;
        this.nz = z;

        return this;
    }

    public VertexConsumer setNormal(PoseStack.Pose pose, float x, float y, float z) {
        var normal = new org.joml.Vector3f(x, y, z);

        pose.normal().transform(normal);

        return setNormal(normal.x, normal.y, normal.z);
    }

    /**
     * Emits the buffered vertex (called automatically by the next {@code addVertex} and by the draw).
     */
    public void endVertex() {
        flush();
    }

    void flush() {
        if (!pending)
            return;

        if (hasColor)
            tessellator.setColorRGBA(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24);

        if (light >= 0)
            tessellator.setBrightness(light);

        if (hasNormal)
            tessellator.setNormal(nx, ny, nz);

        if (hasUv)
            tessellator.addVertexWithUV(x, y, z, u, v);
        else
            tessellator.addVertex(x, y, z);

        pending = false;
        hasUv = false;
        hasColor = false;
        hasNormal = false;
        light = -1;
    }
}
