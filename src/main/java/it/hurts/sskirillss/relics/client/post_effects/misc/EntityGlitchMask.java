package it.hurts.sskirillss.relics.client.post_effects.misc;

import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

/**
 * Where the glitched mobs are on screen (upstream's {@code EntityGlitchMask}): each living entity with the Glitch
 * effect is drawn a second time into this target, over a copy of the frame's depth so walls still hide it; the
 * entity glitch post effect then glitches only those pixels.
 *
 * <p>The depth is copied with {@code glBlitFramebuffer} (GL 3.0); without it the mask is not drawn.
 */
public final class EntityGlitchMask {
    private static final Minecraft MC = Minecraft.getMinecraft();

    private static Framebuffer target;
    private static boolean renderingMask;
    private static boolean depthCopied;
    private static boolean renderedThisFrame;
    private static Boolean supported;

    private EntityGlitchMask() {
    }

    public static boolean isSupported() {
        if (supported == null)
            supported = OpenGlHelper.isFramebufferEnabled() && GLContext.getCapabilities().OpenGL30;

        return supported;
    }

    public static Framebuffer getTarget() {
        var main = MC.getFramebuffer();

        if (target == null) {
            target = new Framebuffer(main.framebufferWidth, main.framebufferHeight, true);
            target.setFramebufferColor(0F, 0F, 0F, 0F);
        } else if (target.framebufferWidth != main.framebufferWidth || target.framebufferHeight != main.framebufferHeight) {
            target.createBindFramebuffer(main.framebufferWidth, main.framebufferHeight);
            target.setFramebufferColor(0F, 0F, 0F, 0F);
        }

        return target;
    }

    public static void beginFrame() {
        depthCopied = false;
        renderedThisFrame = false;
    }

    public static boolean hasRenderedThisFrame() {
        return renderedThisFrame;
    }

    public static boolean shouldRender(EntityLivingBase entity) {
        return !renderingMask && MC.thePlayer != null && entity.isEntityAlive() && Effects.has(entity, RelicsMobEffects.GLITCH);
    }

    /**
     * Draws the entity again, the same way, into the mask.
     */
    public static void render(RendererLivingEntity renderer, EntityLivingBase entity, double x, double y, double z, float yaw, float partialTicks) {
        if (!shouldRender(entity) || !isSupported())
            return;

        var main = MC.getFramebuffer();
        var mask = getTarget();

        renderingMask = true;

        try {
            if (!depthCopied) {
                mask.framebufferClear();

                OpenGlHelper.func_153171_g(GL30.GL_READ_FRAMEBUFFER, main.framebufferObject);
                OpenGlHelper.func_153171_g(GL30.GL_DRAW_FRAMEBUFFER, mask.framebufferObject);
                GL30.glBlitFramebuffer(0, 0, main.framebufferWidth, main.framebufferHeight, 0, 0, mask.framebufferWidth, mask.framebufferHeight, GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);

                depthCopied = true;
            }

            mask.bindFramebuffer(false);

            renderer.doRender(entity, x, y, z, yaw, partialTicks);

            renderedThisFrame = true;
        } finally {
            renderingMask = false;

            main.bindFramebuffer(false);
        }
    }
}
