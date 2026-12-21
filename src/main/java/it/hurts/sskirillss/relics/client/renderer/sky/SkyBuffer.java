package it.hurts.sskirillss.relics.client.renderer.sky;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

/**
 * A quad batch on the 1.7.10 {@link Tessellator} that reads like a modern {@code BufferBuilder}: vertices are added
 * with a pose matrix ({@code addVertex(matrix, x, y, z).setUv(u, v).setColor(...)}), transformed on the CPU, and the
 * tessellator gets each one once its UV and color are known. Lets the 0.12.14 sky and astral renderers be ported
 * nearly line for line. A batch without texture draws with {@code GL_TEXTURE_2D} off, like the position-color shader.
 */
public final class SkyBuffer {
    private final Tessellator tessellator = Tessellator.instance;
    private final boolean textured;
    private final Vector3f scratch = new Vector3f();

    private boolean pending;
    private float x;
    private float y;
    private float z;
    private float u;
    private float v;
    private int red = 255;
    private int green = 255;
    private int blue = 255;
    private int alpha = 255;

    private SkyBuffer(boolean textured) {
        this.textured = textured;

        if (!textured)
            GL11.glDisable(GL11.GL_TEXTURE_2D);

        tessellator.startDrawingQuads();
    }

    public static SkyBuffer begin(ResourceLocation texture) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);

        return new SkyBuffer(true);
    }

    public static SkyBuffer beginColor() {
        return new SkyBuffer(false);
    }

    public SkyBuffer addVertex(Matrix4f matrix, float x, float y, float z) {
        flush();

        if ((matrix.properties() & Matrix4f.PROPERTY_IDENTITY) == 0) {
            matrix.transformPosition(x, y, z, scratch);

            x = scratch.x;
            y = scratch.y;
            z = scratch.z;
        }

        this.x = x;
        this.y = y;
        this.z = z;
        this.pending = true;

        return this;
    }

    public SkyBuffer setUv(float u, float v) {
        this.u = u;
        this.v = v;

        return this;
    }

    public SkyBuffer setColor(int red, int green, int blue, int alpha) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.alpha = alpha;

        return this;
    }

    public SkyBuffer setColor(float red, float green, float blue, float alpha) {
        return setColor(channel(red), channel(green), channel(blue), channel(alpha));
    }

    public SkyBuffer setColor(int argb) {
        return setColor(argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >>> 24);
    }

    public void end() {
        flush();

        tessellator.draw();

        if (!textured)
            GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    private void flush() {
        if (!pending)
            return;

        pending = false;

        tessellator.setColorRGBA(red, green, blue, alpha);

        if (textured)
            tessellator.addVertexWithUV(x, y, z, u, v);
        else
            tessellator.addVertex(x, y, z);
    }

    private static int channel(float value) {
        return Math.max(0, Math.min(255, (int) (value * 255F)));
    }
}
