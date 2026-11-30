package it.hurts.sskirillss.relics.client.post_effects;

import it.hurts.sskirillss.relics.client.shader.GlslProgram;
import it.hurts.sskirillss.relics.dev.chromatic_aberration.ChromaticAberrationManager;
import net.minecraft.client.Minecraft;

public class ChromaticAberrationPostEffect extends PostEffect {
    private static final Minecraft MC = Minecraft.getMinecraft();

    @Override
    public String getShader() {
        return "chromatic_aberration";
    }

    @Override
    public void construct(GlslProgram program, float partialTicks) {
        var player = MC.thePlayer;

        if (player == null)
            return;

        var totalStrength = 0F;

        for (var chromaticAberration : ChromaticAberrationManager.CHROMATIC_ABERRATIONS.values()) {
            var strength = chromaticAberration.getStrength(player);

            if (strength > 0F)
                totalStrength += strength;
        }

        program.set("Strength", totalStrength);
    }

    @Override
    public boolean shouldRender() {
        return MC.thePlayer != null && !ChromaticAberrationManager.CHROMATIC_ABERRATIONS.isEmpty();
    }

    @Override
    public Stage getStage() {
        return Stage.LEVEL;
    }
}
