package it.hurts.sskirillss.relics.client.astral;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.shader.GlslProgram;
import it.hurts.sskirillss.relics.items.AstralSatchelItem;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;

/**
 * The nebula dome around the camera, with the satchel's grid shell traced in the same shader.
 *
 * <p>1.7.10 adaptation: the dome is drawn by a GLSL 1.20 copy of the shader under the fixed-function matrices; the
 * view is multiplied onto the current model-view. Without shaders the cleared background stands in for it.
 */
public class AstralDomeRenderer {
    private static final float DOME_RADIUS = 40F;
    private static final int BASE_RINGS = 9;
    private static final int BASE_MERIDIANS = 16;
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

    private static GlslProgram shader;
    private static boolean loaded;

    private static GlslProgram shader() {
        if (!loaded) {
            loaded = true;
            shader = GlslProgram.load(new ResourceLocation(Relics.MODID, "shaders/legacy/position_direction.vsh"), new ResourceLocation(Relics.MODID, "shaders/legacy/astral_nebula.fsh"));
        }

        return shader;
    }

    public static void render(Matrix4f view, float time, Vec3 camera, float hurtIntensity, float radius, AstralPalette palette) {
        var shader = shader();

        if (shader == null)
            return;

        GL11.glPushMatrix();

        MATRIX.clear();
        view.get(MATRIX);
        GL11.glMultMatrix(MATRIX);

        shader.use();

        var density = radius / AstralSatchelItem.DEFAULT_RADIUS;
        var rings = Mth.clamp((int) Math.round(BASE_RINGS * density), 5, 41) | 1;
        var meridians = Mth.clamp((int) Math.round(BASE_MERIDIANS * density), 8, 64);

        shader.set("Radius", radius);
        shader.set2("GridStep", Mth.TWO_PI / meridians, Mth.PI / (rings + 1));
        shader.set("Time", time);
        shader.set("Offset", (float) camera.x, (float) camera.y, (float) camera.z);
        shader.set("HurtIntensity", hurtIntensity);

        palette.applyDome(shader);

        GL11.glDisable(GL11.GL_TEXTURE_2D);

        var builder = Tessellator.instance;
        var stacks = 14;
        var slices = 28;

        builder.startDrawingQuads();

        for (var i = 0; i < stacks; i++) {
            var lat1 = (float) Math.PI * i / stacks - (float) Math.PI / 2F;
            var lat2 = (float) Math.PI * (i + 1) / stacks - (float) Math.PI / 2F;

            for (var j = 0; j < slices; j++) {
                var lon1 = (float) Math.PI * 2F * j / slices;
                var lon2 = (float) Math.PI * 2F * (j + 1) / slices;

                vertex(builder, lat1, lon1);
                vertex(builder, lat1, lon2);
                vertex(builder, lat2, lon2);
                vertex(builder, lat2, lon1);
            }
        }

        builder.draw();

        GlslProgram.release();

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glPopMatrix();
    }

    private static void vertex(Tessellator builder, float latitude, float longitude) {
        builder.addVertex(Mth.cos(latitude) * Mth.cos(longitude) * DOME_RADIUS, Mth.sin(latitude) * DOME_RADIUS, Mth.cos(latitude) * Mth.sin(longitude) * DOME_RADIUS);
    }
}
