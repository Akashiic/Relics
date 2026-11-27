package it.hurts.sskirillss.relics.client.compat;

import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

/**
 * Modern {@code Tesselator.getInstance().begin(mode, format)} returning a {@link BufferBuilder}.
 */
public final class Tesselator {
    private static final Tesselator INSTANCE = new Tesselator();

    private Tesselator() {
    }

    public static Tesselator getInstance() {
        return INSTANCE;
    }

    public BufferBuilder begin(VertexFormat.Mode mode, VertexFormat format) {
        var tessellator = Tessellator.instance;

        tessellator.startDrawing(mode.glMode);

        if (format == VertexFormat.POSITION_COLOR || format == VertexFormat.POSITION)
            GL11.glDisable(GL11.GL_TEXTURE_2D);

        return new BufferBuilder(tessellator, format);
    }
}
