package it.hurts.sskirillss.relics.client.astral;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.shader.GlslProgram;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * The void that sweeps over the world when entering or leaving the satchel: the buffered astral scene, cut by a
 * noisy edge that grows with the coverage.
 */
public class AstralVoidOverlay {
    private static final Minecraft MC = Minecraft.getMinecraft();

    private static GlslProgram shader;
    private static boolean loaded;

    public static GlslProgram shader() {
        if (!loaded) {
            loaded = true;
            shader = GlslProgram.load(new ResourceLocation(Relics.MODID, "shaders/legacy/position_tex.vsh"), new ResourceLocation(Relics.MODID, "shaders/legacy/astral_void.fsh"));
        }

        return shader;
    }

    /**
     * Whether the sweep can be drawn; without it the scene cuts in at half coverage.
     */
    public static boolean isSupported() {
        return AstralSceneBuffer.isSupported() && shader() != null;
    }

    public static void render() {
        var coverage = AstralSpace.getCoverage();
        var program = shader();

        if (coverage <= 0.001F || program == null || AstralSceneBuffer.getTexture() == 0)
            return;

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, AstralSceneBuffer.getTexture());

        program.use();
        program.set("Sampler0", 0);
        program.set("Coverage", coverage);
        program.set("Time", AstralSpace.getTime());
        program.set("Aspect", (float) MC.displayWidth / Math.max(1, MC.displayHeight));

        var builder = Tessellator.instance;

        builder.startDrawingQuads();
        builder.addVertexWithUV(-1D, -1D, 0D, 0D, 0D);
        builder.addVertexWithUV(1D, -1D, 0D, 1D, 0D);
        builder.addVertexWithUV(1D, 1D, 0D, 1D, 1D);
        builder.addVertexWithUV(-1D, 1D, 0D, 0D, 1D);
        builder.draw();

        GlslProgram.release();

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();

        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_BLEND);
    }
}
