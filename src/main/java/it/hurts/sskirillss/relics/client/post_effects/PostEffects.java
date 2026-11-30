package it.hurts.sskirillss.relics.client.post_effects;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.shader.GlslProgram;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs the post effects (upstream: {@code RelicsPostEffects} and {@code GameRendererMixin}). Each is upstream's
 * chain "effect into a swap target, blit back": the frame is drawn through the effect's shader into a swap
 * framebuffer, which is then copied over the frame. Without framebuffers or shaders nothing is drawn.
 */
public final class PostEffects {
    private static final Minecraft MC = Minecraft.getMinecraft();
    private static final List<PostEffect> EFFECTS = new ArrayList<>();
    private static final Map<PostEffect, GlslProgram> PROGRAMS = new HashMap<>();
    private static final Map<PostEffect, Boolean> FAILED = new HashMap<>();

    private static Framebuffer swap;

    private PostEffects() {
    }

    public static void register(PostEffect effect) {
        EFFECTS.add(effect);
    }

    public static void registerDefaults() {
        register(new ChromaticAberrationPostEffect());
        register(new SevenDeadlySinsPostEffect());
        register(new GlitchPostEffect());
        register(new EntityGlitchPostEffect());
    }

    private static GlslProgram program(PostEffect effect) {
        if (FAILED.containsKey(effect))
            return null;

        var program = PROGRAMS.get(effect);

        if (program == null) {
            program = GlslProgram.load(new ResourceLocation(Relics.MODID, "shaders/legacy/blit.vsh"), new ResourceLocation(Relics.MODID, "shaders/legacy/" + effect.getShader() + ".fsh"));

            if (program == null) {
                FAILED.put(effect, true);

                return null;
            }

            PROGRAMS.put(effect, program);
        }

        return program;
    }

    public static void render(PostEffect.Stage stage, float partialTicks) {
        if (!OpenGlHelper.isFramebufferEnabled() || !OpenGlHelper.shadersSupported || MC.theWorld == null)
            return;

        for (var effect : EFFECTS) {
            if (effect.getStage() != stage || !effect.shouldRender())
                continue;

            var program = program(effect);

            if (program != null)
                apply(effect, program, partialTicks);
        }
    }

    private static void apply(PostEffect effect, GlslProgram program, float partialTicks) {
        var main = MC.getFramebuffer();
        var width = main.framebufferWidth;
        var height = main.framebufferHeight;

        if (swap == null) {
            swap = new Framebuffer(width, height, false);
            swap.setFramebufferFilter(GL11.GL_NEAREST);
        } else if (swap.framebufferWidth != width || swap.framebufferHeight != height) {
            swap.createBindFramebuffer(width, height);
            swap.setFramebufferFilter(GL11.GL_NEAREST);
        }

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_VIEWPORT_BIT | GL11.GL_TRANSFORM_BIT);

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glOrtho(0D, 1D, 0D, 1D, -1D, 1D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        // The effect: frame -> swap.
        swap.bindFramebuffer(true);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, main.framebufferTexture);

        program.use();
        program.set("DiffuseSampler", 0);
        program.set2("ScreenSize", width, height);
        program.set2("OutSize", width, height);
        effect.construct(program, partialTicks);

        quad(main);

        GlslProgram.release();
        effect.cleanup();

        // The blit: swap -> frame.
        main.bindFramebuffer(true);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, swap.framebufferTexture);

        quad(swap);

        GL11.glDepthMask(true);

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();

        GL11.glPopAttrib();
    }

    /**
     * A full-target quad; a framebuffer's texture is sized to a power of two on old cards, so the coordinates are
     * scaled to the used part.
     */
    private static void quad(Framebuffer source) {
        var u = (double) source.framebufferWidth / source.framebufferTextureWidth;
        var v = (double) source.framebufferHeight / source.framebufferTextureHeight;
        var tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(0D, 0D, 0D, 0D, 0D);
        tessellator.addVertexWithUV(1D, 0D, 0D, u, 0D);
        tessellator.addVertexWithUV(1D, 1D, 0D, u, v);
        tessellator.addVertexWithUV(0D, 1D, 0D, 0D, v);
        tessellator.draw();
    }
}
