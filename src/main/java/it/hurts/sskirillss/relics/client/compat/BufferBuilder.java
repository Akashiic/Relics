package it.hurts.sskirillss.relics.client.compat;

import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

/**
 * A started Tessellator batch (modern {@code BufferBuilder}); draw it with {@link BufferUploader#drawWithShader}
 * or {@link #draw()}.
 */
public final class BufferBuilder {
    private final Tessellator tessellator;
    private final VertexFormat format;
    private final VertexConsumer consumer;

    BufferBuilder(Tessellator tessellator, VertexFormat format) {
        this.tessellator = tessellator;
        this.format = format;
        this.consumer = new VertexConsumer(tessellator);
    }

    public VertexConsumer addVertex(float x, float y, float z) {
        return consumer.addVertex(x, y, z);
    }

    public VertexConsumer addVertex(org.joml.Matrix4f matrix, float x, float y, float z) {
        return consumer.addVertex(matrix, x, y, z);
    }

    public VertexConsumer addVertex(PoseStack.Pose pose, float x, float y, float z) {
        return consumer.addVertex(pose, x, y, z);
    }

    public VertexConsumer consumer() {
        return consumer;
    }

    public BufferBuilder buildOrThrow() {
        return this;
    }

    public BufferBuilder build() {
        return this;
    }

    public void draw() {
        consumer.flush();
        tessellator.draw();

        if (format == VertexFormat.POSITION_COLOR || format == VertexFormat.POSITION)
            GL11.glEnable(GL11.GL_TEXTURE_2D);
    }
}
