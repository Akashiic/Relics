package it.hurts.sskirillss.relics.client.gui.layers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.client.handlers.ActiveAbilitiesClientHandler;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

/**
 * Draws the active abilities list over the HUD (a GUI layer upstream).
 */
public class ActiveAbilitiesLayer {
    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL)
            return;

        ActiveAbilitiesClientHandler.render(new GuiGraphics(Minecraft.getMinecraft()), event.partialTicks);
    }
}
