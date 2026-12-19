package it.hurts.sskirillss.relics.client.compat;

import org.lwjgl.opengl.GL11;

/**
 * Vertex formats as markers (the Tessellator decides its own layout); only texture enable/disable depends on them.
 */
public enum VertexFormat {
    POSITION,
    POSITION_COLOR,
    POSITION_TEX,
    POSITION_TEX_COLOR,
    POSITION_COLOR_TEX,
    POSITION_COLOR_TEX_LIGHTMAP,
    PARTICLE,
    NEW_ENTITY;

    public enum Mode {
        LINES(GL11.GL_LINES),
        LINE_STRIP(GL11.GL_LINE_STRIP),
        DEBUG_LINES(GL11.GL_LINES),
        TRIANGLES(GL11.GL_TRIANGLES),
        TRIANGLE_STRIP(GL11.GL_TRIANGLE_STRIP),
        TRIANGLE_FAN(GL11.GL_TRIANGLE_FAN),
        QUADS(GL11.GL_QUADS);

        final int glMode;

        Mode(int glMode) {
            this.glMode = glMode;
        }
    }
}
