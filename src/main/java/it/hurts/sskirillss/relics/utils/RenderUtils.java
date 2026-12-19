package it.hurts.sskirillss.relics.utils;

import it.hurts.sskirillss.relics.client.compat.RenderSystem;
import it.hurts.sskirillss.relics.client.compat.*;
import it.hurts.sskirillss.relics.client.screen.utils.ScreenUtils;
import it.hurts.sskirillss.relics.utils.data.AnimationData;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.client.compat.Font;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import net.minecraft.client.multiplayer.WorldClient;
import it.hurts.sskirillss.relics.client.compat.model.RenderType;
import it.hurts.sskirillss.relics.utils.mc.Component.MutableComponent;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import org.apache.commons.lang3.tuple.Pair;
import org.joml.Matrix4f;

public class RenderUtils {
    public static float getPartialTick(boolean ignorePause) {
        var mc = Minecraft.getMinecraft();

        // 1.7.10 keeps the partial tick at its last value while paused; the timer's own value runs on.
        if (!ignorePause && mc.isGamePaused())
            return mc.timer.renderPartialTicks;

        return mc.timer.renderPartialTicks;
    }

    public static void drawOutlinedText(GuiGraphics guiGraphics, MutableComponent text, float x, float y, int textColor, int outlineColor) {
        Font font = Font.get();

        ScreenUtils.drawCenteredString(guiGraphics, font, text, x + 1, y, outlineColor, false);
        ScreenUtils.drawCenteredString(guiGraphics, font, text, x - 1, y, outlineColor, false);
        ScreenUtils.drawCenteredString(guiGraphics, font, text, x, y + 1, outlineColor, false);
        ScreenUtils.drawCenteredString(guiGraphics, font, text, x, y - 1, outlineColor, false);

        ScreenUtils.drawCenteredString(guiGraphics, font, text, x, y, textColor, false);
    }

    public static void renderAnimatedTextureFromCenter(PoseStack matrix, float centerX, float centerY, float texWidth, float texHeight, float patternWidth, float patternHeight, float scale, AnimationData animation) {
        WorldClient level = Minecraft.getMinecraft().theWorld;

        if (level == null)
            return;

        renderAnimatedTextureFromCenter(matrix, centerX, centerY, texWidth, texHeight, patternWidth, patternHeight, scale, animation, level.getTotalWorldTime());
    }

    public static void renderAnimatedTextureFromCenter(PoseStack matrix, float centerX, float centerY, float texWidth, float texHeight, float patternWidth, float patternHeight, float scale, AnimationData animation, long ticks) {
        Pair<Integer, Integer> pair = animation.getFrameByTime(ticks);

        renderTextureFromCenter(matrix, centerX, centerY, 0, patternHeight * pair.getKey(), texWidth, texHeight, patternWidth, patternHeight, scale);
    }

    public static void renderTextureFromCenter(PoseStack matrix, float centerX, float centerY, float width, float height, float scale) {
        renderTextureFromCenter(matrix, centerX, centerY, 0, 0, width, height, width, height, scale);
    }

    public static void renderTextureFromCenter(PoseStack matrix, float centerX, float centerY, float texOffX, float texOffY, float texWidth, float texHeight, float width, float height, float scale) {
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

        matrix.pushPose();

        matrix.translate(centerX, centerY, 0);
        matrix.scale(scale, scale, scale);

        Matrix4f m = matrix.last().pose();

        float u1 = texOffX / texWidth;
        float u2 = (texOffX + width) / texWidth;
        float v1 = texOffY / texHeight;
        float v2 = (texOffY + height) / texHeight;

        float w2 = width / 2F;
        float h2 = height / 2F;

        builder.addVertex(m, -w2, +h2, 0).setUv(u1, v2);
        builder.addVertex(m, +w2, +h2, 0).setUv(u2, v2);
        builder.addVertex(m, +w2, -h2, 0).setUv(u2, v1);
        builder.addVertex(m, -w2, -h2, 0).setUv(u1, v1);

        matrix.popPose();

        BufferUploader.drawWithShader(builder.buildOrThrow());
    }

    public static void renderFlatBeam(GuiGraphics guiGraphics, float partialTicks, float length, float width, int startColor, int endColor) {
        var buffers = it.hurts.sskirillss.relics.client.compat.model.MultiBufferSource.immediate();
        var builder = buffers.getBuffer(RenderType.dragonRays());
        var matrix4f = guiGraphics.pose().last().pose();

        int startRed = (startColor >> 16) & 0xFF;
        int startGreen = (startColor >> 8) & 0xFF;
        int startBlue = startColor & 0xFF;
        int startAlpha = Mth.clamp((int) (((startColor >> 24) & 0xFF) * (1F - partialTicks / 200F)), 0, 255);

        int endRed = (endColor >> 16) & 0xFF;
        int endGreen = (endColor >> 8) & 0xFF;
        int endBlue = endColor & 0xFF;
        int endAlpha = Mth.clamp((int) (((endColor >> 24) & 0xFF) * (1F - partialTicks / 200F)), 0, 255);

        builder.addVertex(matrix4f, 0F, 0F, 0F).setColor(startRed, startGreen, startBlue, startAlpha);
        builder.addVertex(matrix4f, width / 2F, length, 0F).setColor(endRed, endGreen, endBlue, endAlpha);
        builder.addVertex(matrix4f, -width / 2F, length, 0F).setColor(endRed, endGreen, endBlue, endAlpha);

        builder.addVertex(matrix4f, 0F, 0F, 0F).setColor(startRed, startGreen, startBlue, startAlpha);
        builder.addVertex(matrix4f, -width / 2F, length, 0F).setColor(endRed, endGreen, endBlue, endAlpha);
        builder.addVertex(matrix4f, width / 2F, length, 0F).setColor(endRed, endGreen, endBlue, endAlpha);

        buffers.endBatch();
    }
}