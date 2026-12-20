package it.hurts.sskirillss.relics.client.compat;

import it.hurts.sskirillss.relics.utils.mc.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Modern {@code GuiGraphics} for 1.7.10 screens and HUD layers. Every draw applies {@link #pose()} on top of the
 * current GL matrix.
 */
public final class GuiGraphics {
    private static final RenderItem ITEM_RENDERER = new RenderItem();

    private final Minecraft minecraft;
    private final PoseStack pose = new PoseStack();
    private final Deque<int[]> scissors = new ArrayDeque<>();

    public GuiGraphics(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public PoseStack pose() {
        return pose;
    }

    public int guiWidth() {
        return new ScaledResolution(minecraft, minecraft.displayWidth, minecraft.displayHeight).getScaledWidth();
    }

    public int guiHeight() {
        return new ScaledResolution(minecraft, minecraft.displayWidth, minecraft.displayHeight).getScaledHeight();
    }

    private void begin() {
        GL11.glPushMatrix();
        pose.applyToGL();
    }

    private void end() {
        GL11.glPopMatrix();
    }

    public void setColor(float r, float g, float b, float a) {
        RenderSystem.setShaderColor(r, g, b, a);
    }

    public void flush() {
    }

    // ------------------------------------------------------------------------------------------ textures

    /**
     * {@code blit(texture, x, y, u, v, width, height)} on a 256x256 texture.
     */
    public void blit(ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        blit(texture, x, y, width, height, (float) u, (float) v, width, height, 256, 256);
    }

    public void blit(ResourceLocation texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        blit(texture, x, y, width, height, u, v, width, height, textureWidth, textureHeight);
    }

    public void blit(ResourceLocation texture, int x, int y, int width, int height, float u, float v, int uWidth, int vHeight, int textureWidth, int textureHeight) {
        minecraft.getTextureManager().bindTexture(texture);

        innerBlit(x, x + width, y, y + height, 0,
                u / textureWidth, (u + uWidth) / textureWidth,
                v / textureHeight, (v + vHeight) / textureHeight);
    }

    public void blit(ResourceLocation texture, int x, int y, int z, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        minecraft.getTextureManager().bindTexture(texture);

        innerBlit(x, x + width, y, y + height, z, u / textureWidth, (u + width) / textureWidth, v / textureHeight, (v + height) / textureHeight);
    }

    private void innerBlit(float x1, float x2, float y1, float y2, float z, float u1, float u2, float v1, float v2) {
        begin();

        GL11.glEnable(GL11.GL_BLEND);

        var tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x1, y2, z, u1, v2);
        tessellator.addVertexWithUV(x2, y2, z, u2, v2);
        tessellator.addVertexWithUV(x2, y1, z, u2, v1);
        tessellator.addVertexWithUV(x1, y1, z, u1, v1);
        tessellator.draw();

        end();
    }

    // ------------------------------------------------------------------------------------------ shapes

    public void fill(int x1, int y1, int x2, int y2, int color) {
        fill(x1, y1, x2, y2, 0, color);
    }

    public void fill(int x1, int y1, int x2, int y2, int z, int color) {
        if (x1 < x2) {
            int t = x1;
            x1 = x2;
            x2 = t;
        }

        if (y1 < y2) {
            int t = y1;
            y1 = y2;
            y2 = t;
        }

        begin();

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);

        var tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();
        tessellator.setColorRGBA(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24);
        tessellator.addVertex(x1, y2, z);
        tessellator.addVertex(x2, y2, z);
        tessellator.addVertex(x2, y1, z);
        tessellator.addVertex(x1, y1, z);
        tessellator.draw();

        GL11.glEnable(GL11.GL_TEXTURE_2D);

        end();

        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
    }

    public void hLine(int x1, int x2, int y, int color) {
        fill(Math.min(x1, x2), y, Math.max(x1, x2) + 1, y + 1, color);
    }

    public void vLine(int x, int y1, int y2, int color) {
        fill(x, Math.min(y1, y2) + 1, x + 1, Math.max(y1, y2), color);
    }

    // ------------------------------------------------------------------------------------------ text

    public int drawString(Font font, Component text, int x, int y, int color, boolean shadow) {
        begin();

        int result = font.draw(text, x, y, color, shadow);

        end();

        return result;
    }

    public int drawString(Font font, Component text, float x, float y, int color, boolean shadow) {
        pose.pushPose();
        pose.translate(x - (int) x, y - (int) y, 0F);

        int result = drawString(font, text, (int) x, (int) y, color, shadow);

        pose.popPose();

        return result;
    }

    public int drawString(Font font, Component text, int x, int y, int color) {
        return drawString(font, text, x, y, color, true);
    }

    public int drawString(Font font, String text, int x, int y, int color, boolean shadow) {
        begin();

        int result = font.draw(text, x, y, color, shadow);

        end();

        return result;
    }

    public int drawString(Font font, String text, int x, int y, int color) {
        return drawString(font, text, x, y, color, true);
    }

    public void drawCenteredString(Font font, Component text, int x, int y, int color) {
        drawString(font, text, x - font.width(text) / 2, y, color, true);
    }

    public void drawCenteredString(Font font, String text, int x, int y, int color) {
        drawString(font, text, x - font.width(text) / 2, y, color, true);
    }

    // ------------------------------------------------------------------------------------------ items & tooltips

    public void renderItem(ItemStack stack, int x, int y) {
        if (stack == null || stack.getItem() == null)
            return;

        begin();

        // Modern GuiGraphics#renderItem draws the item 150 in front of the pose; callers offset for it. 1.7.10's
        // RenderItem adds 50 to its own zLevel first, so 100 here lands the icon on the same plane. Any other depth
        // turns into a sideways slide on screens that turn the item about Y (the relic page's big card).
        GL11.glPushMatrix();
        GL11.glTranslatef(0F, 0F, 100F - ITEM_RENDERER.zLevel);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.enableGUIStandardItemLighting();

        ITEM_RENDERER.renderItemAndEffectIntoGUI(minecraft.fontRenderer, minecraft.getTextureManager(), stack, x, y);

        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();

        end();
    }

    public void renderItemDecorations(Font font, ItemStack stack, int x, int y) {
        if (stack == null)
            return;

        begin();
        ITEM_RENDERER.renderItemOverlayIntoGUI(minecraft.fontRenderer, minecraft.getTextureManager(), stack, x, y);
        end();
    }

    public void renderTooltip(Font font, Component text, int x, int y) {
        renderComponentTooltip(font, List.of(text), x, y);
    }

    public void renderTooltip(Font font, List<Component> lines, int x, int y) {
        renderComponentTooltip(font, lines, x, y);
    }

    /**
     * Vanilla tooltip box (same colors and layout as 1.7.10 {@code GuiScreen#drawHoveringText}).
     */
    public void renderComponentTooltip(Font font, List<? extends Component> lines, int mouseX, int mouseY) {
        if (lines.isEmpty())
            return;

        int width = 0;

        for (var line : lines)
            width = Math.max(width, font.width(line));

        int x = mouseX + 12;
        int y = mouseY - 12;
        int height = 8 + (lines.size() > 1 ? 2 + (lines.size() - 1) * 10 : 0);

        if (x + width > guiWidth())
            x -= 28 + width;

        if (y + height + 6 > guiHeight())
            y = guiHeight() - height - 6;

        pose.pushPose();
        pose.translate(0, 0, 400);

        int background = 0xF0100010;
        int borderStart = 0x505000FF;
        int borderEnd = (borderStart & 0xFEFEFE) >> 1 | borderStart & 0xFF000000;

        fill(x - 3, y - 4, x + width + 3, y - 3, background);
        fill(x - 3, y + height + 3, x + width + 3, y + height + 4, background);
        fill(x - 3, y - 3, x + width + 3, y + height + 3, background);
        fill(x - 4, y - 3, x - 3, y + height + 3, background);
        fill(x + width + 3, y - 3, x + width + 4, y + height + 3, background);
        fillGradient(x - 3, y - 3 + 1, x - 3 + 1, y + height + 3 - 1, borderStart, borderEnd);
        fillGradient(x + width + 2, y - 3 + 1, x + width + 3, y + height + 3 - 1, borderStart, borderEnd);
        fill(x - 3, y - 3, x + width + 3, y - 3 + 1, borderStart);
        fill(x - 3, y + height + 2, x + width + 3, y + height + 3, borderEnd);

        for (int i = 0; i < lines.size(); i++) {
            drawString(font, lines.get(i), x, y, 0xFFFFFFFF, true);

            y += i == 0 ? 12 : 10;
        }

        pose.popPose();
    }

    public void fillGradient(int x1, int y1, int x2, int y2, int colorFrom, int colorTo) {
        begin();

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glShadeModel(GL11.GL_SMOOTH);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);

        var tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();
        tessellator.setColorRGBA(colorFrom >> 16 & 255, colorFrom >> 8 & 255, colorFrom & 255, colorFrom >>> 24);
        tessellator.addVertex(x2, y1, 0);
        tessellator.addVertex(x1, y1, 0);
        tessellator.setColorRGBA(colorTo >> 16 & 255, colorTo >> 8 & 255, colorTo & 255, colorTo >>> 24);
        tessellator.addVertex(x1, y2, 0);
        tessellator.addVertex(x2, y2, 0);
        tessellator.draw();

        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glEnable(GL11.GL_TEXTURE_2D);

        end();
    }

    // ------------------------------------------------------------------------------------------ scissor

    /**
     * Clips drawing to a GUI-space rectangle (nested calls intersect).
     */
    public void enableScissor(int x1, int y1, int x2, int y2) {
        var resolution = new ScaledResolution(minecraft, minecraft.displayWidth, minecraft.displayHeight);
        int scale = resolution.getScaleFactor();

        int[] rect = {x1, y1, x2, y2};

        if (!scissors.isEmpty()) {
            var outer = scissors.peek();

            rect = new int[]{Math.max(rect[0], outer[0]), Math.max(rect[1], outer[1]), Math.min(rect[2], outer[2]), Math.min(rect[3], outer[3])};
        }

        scissors.push(rect);

        RenderSystem.enableScissor(rect[0] * scale, minecraft.displayHeight - rect[3] * scale, (rect[2] - rect[0]) * scale, (rect[3] - rect[1]) * scale);
    }

    public void disableScissor() {
        if (!scissors.isEmpty())
            scissors.pop();

        if (scissors.isEmpty()) {
            RenderSystem.disableScissor();

            return;
        }

        var rect = scissors.peek();
        int scale = new ScaledResolution(minecraft, minecraft.displayWidth, minecraft.displayHeight).getScaleFactor();

        RenderSystem.enableScissor(rect[0] * scale, minecraft.displayHeight - rect[3] * scale, (rect[2] - rect[0]) * scale, (rect[3] - rect[1]) * scale);
    }

    public boolean containsPointInScissor(int x, int y) {
        if (scissors.isEmpty())
            return true;

        var rect = scissors.peek();

        return x >= rect[0] && x < rect[2] && y >= rect[1] && y < rect[3];
    }
}
