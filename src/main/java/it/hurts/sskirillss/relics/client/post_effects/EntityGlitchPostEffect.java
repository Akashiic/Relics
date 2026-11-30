package it.hurts.sskirillss.relics.client.post_effects;

import it.hurts.sskirillss.relics.client.post_effects.misc.EntityGlitchMask;
import it.hurts.sskirillss.relics.client.shader.GlslProgram;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;

/**
 * Glitches the mobs that have the Glitch effect, through their mask.
 */
public class EntityGlitchPostEffect extends PostEffect {
    private static final Minecraft MC = Minecraft.getMinecraft();

    @Override
    public String getShader() {
        return "entity_glitch";
    }

    @Override
    public void construct(GlslProgram program, float partialTicks) {
        if (MC.thePlayer != null)
            program.set("time", MC.thePlayer.ticksExisted + partialTicks);

        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit + 1);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, EntityGlitchMask.getTarget().framebufferTexture);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);

        program.set("MaskSampler", 1);
    }

    @Override
    public void cleanup() {
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit + 1);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }

    @Override
    public boolean shouldRender() {
        return MC.thePlayer != null && EntityGlitchMask.hasRenderedThisFrame();
    }

    @Override
    public Stage getStage() {
        return Stage.LEVEL;
    }
}
