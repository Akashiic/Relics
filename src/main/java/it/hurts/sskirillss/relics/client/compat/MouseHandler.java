package it.hurts.sskirillss.relics.client.compat;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;

/**
 * Modern {@code MouseHandler#xpos()/ypos()}: a cursor position that keeps moving while the mouse is grabbed, built
 * from the deltas the game reads each frame to turn the camera (Y grows downwards, like GLFW).
 */
public final class MouseHandler {
    private static double xpos;
    private static double ypos;

    private MouseHandler() {
    }

    public static double xpos() {
        return xpos;
    }

    public static double ypos() {
        return ypos;
    }

    public static class Events {
        @SubscribeEvent
        public void onRenderTick(TickEvent.RenderTickEvent event) {
            var mc = Minecraft.getMinecraft();

            // EntityRenderer reads Mouse.getDX/DY into mouseHelper during the frame; collect them once it is done.
            if (event.phase == TickEvent.Phase.END && mc.inGameHasFocus) {
                xpos += mc.mouseHelper.deltaX;
                ypos -= mc.mouseHelper.deltaY;
            }
        }
    }
}
