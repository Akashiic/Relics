package it.hurts.sskirillss.relics.client.post_effects;

import it.hurts.sskirillss.relics.client.shader.GlslProgram;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import net.minecraft.client.Minecraft;

/**
 * The screen glitches while the player has the Glitch effect.
 */
public class GlitchPostEffect extends PostEffect {
    private static final Minecraft MC = Minecraft.getMinecraft();

    @Override
    public String getShader() {
        return "glitch";
    }

    @Override
    public void construct(GlslProgram program, float partialTicks) {
        if (MC.thePlayer != null)
            program.set("time", MC.thePlayer.ticksExisted + partialTicks);
    }

    @Override
    public boolean shouldRender() {
        return MC.thePlayer != null && Effects.has(MC.thePlayer, RelicsMobEffects.GLITCH);
    }
}
