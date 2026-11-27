package it.hurts.sskirillss.relics.client.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

/**
 * Modern {@code Window} sizes (framebuffer and GUI-scaled) on 1.7.10.
 */
public final class Window {
    private static final Window INSTANCE = new Window();

    private Window() {
    }

    public static Window get() {
        return INSTANCE;
    }

    private static ScaledResolution resolution() {
        var mc = Minecraft.getMinecraft();

        return new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
    }

    public int getGuiScaledWidth() {
        return resolution().getScaledWidth();
    }

    public int getGuiScaledHeight() {
        return resolution().getScaledHeight();
    }

    public double getGuiScale() {
        return resolution().getScaleFactor();
    }

    public int getWidth() {
        return Minecraft.getMinecraft().displayWidth;
    }

    public int getHeight() {
        return Minecraft.getMinecraft().displayHeight;
    }

    public int getScreenWidth() {
        return getWidth();
    }

    public int getScreenHeight() {
        return getHeight();
    }
}
