package it.hurts.sskirillss.relics.utils.data;

import org.joml.Matrix4f;

import it.hurts.sskirillss.relics.client.compat.RenderSystem;
import it.hurts.sskirillss.relics.client.compat.Window;

public class GUIScissors {
    public static void begin(int x, int y, int width, int height) {
        var window = Window.get();

        float scaledWidth = window.getGuiScaledWidth();
        float scaledHeight = window.getGuiScaledHeight();

        int realWidth = window.getWidth();
        int realHeight = window.getHeight();

        int scissorX = (int) (realWidth * (x / scaledWidth));
        int scissorY = (int) (realHeight * (1 - (y + height) / scaledHeight));
        int scissorWidth = (int) (realWidth * (width / scaledWidth));
        int scissorHeight = (int) (realHeight * (height / scaledHeight));

        RenderSystem.enableScissor(scissorX, scissorY, scissorWidth, scissorHeight);

        active = true;
        top = y;
        bottom = y + height;
    }

    public static void end() {
        RenderSystem.disableScissor();

        active = false;
    }

    // The open scissor's rows, in GUI coordinates (render thread only).
    private static boolean active;
    private static int top;
    private static int bottom;

    /**
     * Whether a row drawn with the given pose, from {@code minY} to {@code maxY} at {@code x}, can show through the open
     * scissor. Long scrolled texts draw one call per word, and most of their lines are cut away: they skip those.
     * True when no scissor is open.
     */
    public static boolean isRowVisible(Matrix4f pose, float x, float minY, float maxY) {
        if (!active)
            return true;

        var from = pose.m01() * x + pose.m11() * minY + pose.m31();
        var to = pose.m01() * x + pose.m11() * maxY + pose.m31();

        return Math.max(from, to) >= top && Math.min(from, to) <= bottom;
    }
}