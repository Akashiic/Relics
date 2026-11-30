package it.hurts.sskirillss.relics.client.post_effects;

import it.hurts.sskirillss.relics.client.shader.GlslProgram;
import it.hurts.sskirillss.relics.items.relics.ring.RingOfTheSevenDeadlySinsItem;
import net.minecraft.client.Minecraft;

/**
 * The screen turns red and splits while the Ring of the Seven Deadly Sins hurts its wearer.
 */
public class SevenDeadlySinsPostEffect extends PostEffect {
    private static final Minecraft MC = Minecraft.getMinecraft();

    @Override
    public String getShader() {
        return "seven_deadly_sins";
    }

    @Override
    public void construct(GlslProgram program, float partialTicks) {
        if (MC.thePlayer != null)
            program.set("time", (float) RingOfTheSevenDeadlySinsItem.getHurtTimer(MC.thePlayer));
    }

    @Override
    public boolean shouldRender() {
        return MC.thePlayer != null && RingOfTheSevenDeadlySinsItem.getHurtTimer(MC.thePlayer) > 0;
    }
}
