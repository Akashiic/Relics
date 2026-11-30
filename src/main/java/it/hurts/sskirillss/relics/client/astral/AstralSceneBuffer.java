package it.hurts.sskirillss.relics.client.astral;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;

/**
 * The off-screen target the astral scene is drawn into while the void sweeps in or out.
 */
public class AstralSceneBuffer {
    private static final Minecraft MC = Minecraft.getMinecraft();

    private static Framebuffer target;

    public static boolean isSupported() {
        return OpenGlHelper.isFramebufferEnabled();
    }

    public static void bind() {
        var width = Math.max(1, MC.displayWidth);
        var height = Math.max(1, MC.displayHeight);

        if (target == null) {
            target = new Framebuffer(width, height, true);
            target.setFramebufferColor(0F, 0F, 0F, 0F);
        } else if (target.framebufferWidth != width || target.framebufferHeight != height) {
            target.createBindFramebuffer(width, height);
        }

        target.bindFramebuffer(true);
    }

    public static void unbind() {
        MC.getFramebuffer().bindFramebuffer(true);
    }

    public static int getTexture() {
        return target == null ? 0 : target.framebufferTexture;
    }

    public static void release() {
        if (target == null)
            return;

        target.deleteFramebuffer();

        target = null;
    }
}
