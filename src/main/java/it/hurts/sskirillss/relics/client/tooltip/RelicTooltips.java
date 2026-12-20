package it.hurts.sskirillss.relics.client.tooltip;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.tooltip.TooltipImages;
import it.hurts.sskirillss.relics.client.style.base.RelicStyle;
import it.hurts.sskirillss.relics.init.RelicsRelicStyles;
import it.hurts.sskirillss.relics.octolib.util.OctoColor;
import it.hurts.sskirillss.relics.utils.data.AnimationData;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The relic tooltip (upstream's {@code TooltipBorderHandler}, the tooltip color event and {@code ItemMixin#getName}):
 * each relic has its own border and background colors, which slowly breathe, a gradient name, an animated frame
 * around the box with a star per point of quality, and particles drifting off the frame.
 *
 * <p>In TEOF, ChromaticTooltips draws every tooltip: {@link ChromaticTooltipsCompat} hands it the colors and the name
 * and draws the frame on its box. Without it, {@link #drawTooltip} draws the whole tooltip in place of the vanilla
 * one.
 */
public final class RelicTooltips {
    public static final int PATTERN_WIDTH = 160;
    public static final int PATTERN_HEIGHT = 64;
    public static final int CORNER_WIDTH = 32;
    public static final int CORNER_HEIGHT = 32;
    public static final int CORNER_MARGIN = 3;
    public static final int MIDDLE_WIDTH = 96;
    public static final int MIDDLE_HEIGHT = CORNER_HEIGHT;

    private static final long GLINT_PERIOD = 2800L;
    private static final float GLINT_ACTIVE = 0.4F;
    private static final float GLINT_WIDTH = 6F;
    private static final float GLINT_STRENGTH = 0.9F;
    private static final float BREATH_SATURATION = 0.4F;
    private static final float BREATH_BRIGHTNESS = 0.12F;
    private static final float BREATH_SPEED = 2F;

    /** Vanilla 1.7.10 tooltip colors. */
    public static final int VANILLA_BACKGROUND = 0xF0100010;
    public static final int VANILLA_BORDER_START = 0x505000FF;
    public static final int VANILLA_BORDER_END = 0x5028007F;

    private static final Minecraft MC = Minecraft.getMinecraft();
    private static final Map<ResourceLocation, int[]> TEXTURE_SIZES = new HashMap<>();

    private static Boolean rgbText;

    private RelicTooltips() {
    }

    public static RelicStyle getStyle(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof IRelicItem))
            return null;

        return RelicsRelicStyles.getStyle(stack.getItem()).orElse(null);
    }

    /**
     * The four tooltip colors: border start and end (breathing), background start and end.
     */
    public static int[] getColors(ItemStack stack) {
        var style = getStyle(stack);
        var player = MC.thePlayer;

        var borderStart = VANILLA_BORDER_START;
        var borderEnd = VANILLA_BORDER_END;
        var backgroundStart = VANILLA_BACKGROUND;
        var backgroundEnd = VANILLA_BACKGROUND;

        if (style != null) {
            borderStart = argb(style.getTopTooltipBorderColor(player, stack), borderStart);
            borderEnd = argb(style.getBottomTooltipBorderColor(player, stack), borderEnd);
            backgroundStart = argb(style.getTopTooltipBackgroundColor(player, stack), backgroundStart);
            backgroundEnd = argb(style.getBottomTooltipBackgroundColor(player, stack), backgroundEnd);
        }

        var breath = breath();

        return new int[]{breathe(borderStart, breath), breathe(borderEnd, breath), backgroundStart, backgroundEnd};
    }

    private static int argb(OctoColor color, int fallback) {
        return color == null ? fallback : color.getARGB();
    }

    /** The breathing phase, 0 to 1. */
    public static float breath() {
        return (Mth.sin(Minecraft.getSystemTime() / 1000F * BREATH_SPEED) + 1F) / 2F;
    }

    public static int breathe(int argb, float breath) {
        var hsb = Color.RGBtoHSB((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, null);

        var saturation = Mth.clamp(hsb[1] * Mth.lerp(breath, 1F - BREATH_SATURATION, 1F + BREATH_SATURATION), 0F, 1F);
        var brightness = Mth.clamp(hsb[2] * Mth.lerp(breath, 1F - BREATH_BRIGHTNESS, 1F + BREATH_BRIGHTNESS), 0F, 1F);

        return (argb & 0xFF000000) | (Color.HSBtoRGB(hsb[0], saturation, brightness) & 0xFFFFFF);
    }

    /**
     * Whether text understands {@code <gradient:#RRGGBB:#RRGGBB>...</gradient>} (Akashic ThePatcher's RGB text, in
     * TEOF).
     */
    public static boolean hasRgbText() {
        if (rgbText == null) {
            try {
                Class.forName("com.akashic.thepatcher.module.rgb.RgbFontBridge", false, RelicTooltips.class.getClassLoader());

                rgbText = true;
            } catch (ClassNotFoundException e) {
                rgbText = false;
            }
        }

        return rgbText;
    }

    /**
     * The relic's name in its gradient (upstream's {@code ItemMixin#getName}), as RGB text where the font supports
     * it, else for {@link #drawGradientString}; null when the relic has no name colors.
     */
    public static List<OctoColor> getNameColors(ItemStack stack) {
        var style = getStyle(stack);

        if (style == null)
            return null;

        var colors = style.getItemNameColors(MC.thePlayer, stack);

        return colors == null || colors.isEmpty() ? null : colors;
    }

    public static String gradientMarkup(String name, List<OctoColor> colors) {
        var plain = EnumChatFormatting.getTextWithoutFormattingCodes(name);
        var suffix = "";
        var advanced = plain.lastIndexOf(" (#");

        // Advanced tooltips append " (#id/meta)": that part stays plain.
        if (advanced > 0 && plain.endsWith(")")) {
            suffix = EnumChatFormatting.GRAY + plain.substring(advanced);
            plain = plain.substring(0, advanced);
        }
        var builder = new StringBuilder("<gradient");

        for (var color : colors)
            builder.append(String.format(":#%06X", color.getARGB() & 0xFFFFFF));

        if (colors.size() == 1)
            builder.append(String.format(":#%06X", colors.get(0).getARGB() & 0xFFFFFF));

        return builder.append('>').append(plain).append("</gradient>").append(suffix).toString();
    }

    /**
     * Upstream's name animation ({@code ItemMixin#getName}): a cosine wave of the colors flowing along the name, one
     * pass every two seconds.
     */
    public static int waveColor(List<OctoColor> colors, int index, int length) {
        var colorCount = colors.size();

        if (colorCount == 1)
            return colors.get(0).getARGB() & 0xFFFFFF;

        var spread = Math.max(1F, length * 1.25F);
        var speed = 1F;
        var time = (Minecraft.getSystemTime() % (long) (2000F / speed)) / 1000F;
        var x = index / spread - time * speed;
        var tri = 1F - Math.abs((x % 2F) - 1F);
        var w = 0.5F - 0.5F * (float) Math.cos(tri * Math.PI);

        var scaled = w * (colorCount - 1);
        var idx1 = Math.max(0, Math.min(colorCount - 1, (int) Math.floor(scaled)));
        var idx2 = (idx1 + 1) % colorCount;
        var localT = scaled - idx1;

        return OctoColor.lerp(colors.get(idx1), colors.get(idx2), localT).getARGB() & 0xFFFFFF;
    }

    /**
     * The name with a color per letter along the wave, as the pack's RGB text ({@code <#RRGGBB>}).
     */
    public static String waveMarkup(String name, List<OctoColor> colors) {
        var plain = EnumChatFormatting.getTextWithoutFormattingCodes(name);
        var suffix = "";
        var advanced = plain.lastIndexOf(" (#");

        // Advanced tooltips append " (#id/meta)": that part stays plain.
        if (advanced > 0 && plain.endsWith(")")) {
            suffix = EnumChatFormatting.GRAY + plain.substring(advanced);
            plain = plain.substring(0, advanced);
        }

        var builder = new StringBuilder();

        for (var i = 0; i < plain.length(); i++)
            builder.append(String.format("<#%06X>", waveColor(colors, i, plain.length()))).append(plain.charAt(i));

        return builder.append(EnumChatFormatting.RESET).append(suffix).toString();
    }

    public static int gradientColor(List<OctoColor> colors, float t) {
        if (colors.size() == 1)
            return colors.get(0).getARGB() | 0xFF000000;

        var scaled = Mth.clamp(t, 0F, 1F) * (colors.size() - 1);
        var index = Math.min(colors.size() - 2, (int) scaled);
        var local = scaled - index;
        var from = colors.get(index).getARGB();
        var to = colors.get(index + 1).getARGB();

        var red = (int) Mth.lerp(local, from >> 16 & 255, to >> 16 & 255);
        var green = (int) Mth.lerp(local, from >> 8 & 255, to >> 8 & 255);
        var blue = (int) Mth.lerp(local, from & 255, to & 255);

        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    /**
     * Draws the name letter by letter along the gradient (the font takes any RGB color per call).
     */
    public static void drawGradientString(FontRenderer font, String name, List<OctoColor> colors, int x, int y) {
        var plain = EnumChatFormatting.getTextWithoutFormattingCodes(name);
        var length = Math.max(1, plain.length() - 1);
        var offset = 0;

        for (var i = 0; i < plain.length(); i++) {
            var letter = String.valueOf(plain.charAt(i));

            font.drawStringWithShadow(letter, x + offset, y, 0xFF000000 | waveColor(colors, i, plain.length()));

            offset += font.getStringWidth(letter);
        }
    }

    // The tooltip without ChromaticTooltips.

    /**
     * Draws a relic's tooltip the way 1.7.10's {@code GuiScreen#drawHoveringText} lays it out, in the relic's colors,
     * its name in the gradient and the frame around it.
     */
    public static void drawTooltip(ItemStack stack, List<String> lines, int mouseX, int mouseY, int screenWidth, int screenHeight, FontRenderer font) {
        if (lines.isEmpty())
            return;

        var colors = getColors(stack);
        var nameColors = getNameColors(stack);

        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);

        var image = TooltipImages.getImage(stack);
        var width = 0;
        var height = -2;

        // A tooltip image's marker line takes the image's size (vanilla lines are 10 high, the name 12).
        for (var i = 0; i < lines.size(); i++) {
            var line = lines.get(i);
            var isImage = image != null && TooltipImages.isMarker(line);

            width = Math.max(width, isImage ? image.width() : font.getStringWidth(line));
            height += isImage ? image.height() : i == 0 ? 12 : 10;
        }

        // A lone name is 8 high, as vanilla has it.
        if (lines.size() == 1)
            height = 8;

        var x = mouseX + 12;
        var y = mouseY - 12;

        if (x + width > screenWidth)
            x -= 28 + width;

        if (y + height + 6 > screenHeight)
            y = screenHeight - height - 6;

        // Kept on screen as the modern client does (1.7.10 let a tall tooltip or one near the left edge run off it).
        if (x < 4)
            x = 4;

        if (y < 4)
            y = 4;

        GL11.glPushMatrix();
        GL11.glTranslatef(0F, 0F, 300F);

        gradient(x - 3, y - 4, x + width + 3, y - 3, colors[2], colors[2]);
        gradient(x - 3, y + height + 3, x + width + 3, y + height + 4, colors[3], colors[3]);
        gradient(x - 3, y - 3, x + width + 3, y + height + 3, colors[2], colors[3]);
        gradient(x - 4, y - 3, x - 3, y + height + 3, colors[2], colors[3]);
        gradient(x + width + 3, y - 3, x + width + 4, y + height + 3, colors[2], colors[3]);
        gradient(x - 3, y - 3 + 1, x - 3 + 1, y + height + 3 - 1, colors[0], colors[1]);
        gradient(x + width + 2, y - 3 + 1, x + width + 3, y + height + 3 - 1, colors[0], colors[1]);
        gradient(x - 3, y - 3, x + width + 3, y - 3 + 1, colors[0], colors[0]);
        gradient(x - 3, y + height + 2, x + width + 3, y + height + 3, colors[1], colors[1]);

        var lineY = y;

        for (var i = 0; i < lines.size(); i++) {
            var line = lines.get(i);

            if (image != null && TooltipImages.isMarker(line)) {
                GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);

                image.draw(x, lineY);

                GL11.glPopAttrib();

                lineY += image.height();

                continue;
            }

            // With RGB text the first line already carries the gradient (RelicNameGradient).
            if (i == 0 && nameColors != null && !hasRgbText())
                drawGradientString(font, line, nameColors, x, lineY);
            else
                font.drawStringWithShadow(line, x, lineY, -1);

            lineY += i == 0 ? 12 : 10;
        }

        GL11.glPopMatrix();

        drawFrame(stack, x, y, width, height, colors[0], colors[1]);

        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        RenderHelper.enableStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
    }

    /** {@code Gui#drawGradientRect}, without needing a Gui instance. */
    public static void gradient(int left, int top, int right, int bottom, int startColor, int endColor) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glShadeModel(GL11.GL_SMOOTH);

        var tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();
        tessellator.setColorRGBA(startColor >> 16 & 255, startColor >> 8 & 255, startColor & 255, startColor >>> 24);
        tessellator.addVertex(right, top, 0D);
        tessellator.addVertex(left, top, 0D);
        tessellator.setColorRGBA(endColor >> 16 & 255, endColor >> 8 & 255, endColor & 255, endColor >>> 24);
        tessellator.addVertex(left, bottom, 0D);
        tessellator.addVertex(right, bottom, 0D);
        tessellator.draw();

        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    // The frame.

    private static int[] textureSize(ResourceLocation texture) {
        return TEXTURE_SIZES.computeIfAbsent(texture, TooltipParticles::frameSize);
    }

    public static void clearCaches() {
        TEXTURE_SIZES.clear();
        TooltipParticles.clearFrameCache();
    }

    /**
     * The frame around a tooltip whose text box is {@code (x, y, width, height)}: corners, the top and bottom
     * ornaments, a star per point of quality with a glint running over them, and the particles.
     */
    public static void drawFrame(ItemStack stack, int x, int y, int width, int height, int borderStart, int borderEnd) {
        var player = MC.thePlayer;
        var style = getStyle(stack);

        if (player == null || style == null)
            return;

        var frameTexture = style.getTooltipFrameTexture(player, stack);
        var starTexture = style.getTooltipStarTexture(player, stack);

        if (frameTexture == null || starTexture == null)
            return;

        var size = textureSize(frameTexture);
        var texWidth = size[0];
        var texHeight = size[1];

        // A missing frame is the 16x16 missing texture.
        if (texWidth <= 16 || texHeight <= 16)
            return;

        var animation = AnimationData.fromMcmeta(new ResourceLocation(Relics.MODID, frameTexture.getResourcePath() + ".mcmeta"));
        var offset = PATTERN_HEIGHT * animation.getFrameByTime(player.ticksExisted).getKey();

        GL11.glPushMatrix();
        GL11.glTranslatef(0F, 0F, 410F);

        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        TooltipParticles.render(stack, frameTexture, offset, x, y, width, height, borderStart, borderEnd);

        if (!TooltipParticles.bindFrame(frameTexture))
            MC.getTextureManager().bindTexture(frameTexture);

        GL11.glColor4f(1F, 1F, 1F, 1F);

        blit(x - CORNER_WIDTH / 2 - CORNER_MARGIN, y - CORNER_HEIGHT / 2 - CORNER_MARGIN, 0, offset, CORNER_WIDTH, CORNER_HEIGHT, texWidth, texHeight);
        blit(x + width - CORNER_WIDTH / 2 + CORNER_MARGIN, y - CORNER_HEIGHT / 2 - CORNER_MARGIN, PATTERN_WIDTH - CORNER_WIDTH, offset, CORNER_WIDTH, CORNER_HEIGHT, texWidth, texHeight);

        blit(x - CORNER_WIDTH / 2 - CORNER_MARGIN, y + height - CORNER_HEIGHT / 2 + CORNER_MARGIN, 0, (PATTERN_HEIGHT - CORNER_HEIGHT) + offset, CORNER_WIDTH, CORNER_HEIGHT, texWidth, texHeight);
        blit(x + width - CORNER_WIDTH / 2 + CORNER_MARGIN, y + height - CORNER_HEIGHT / 2 + CORNER_MARGIN, PATTERN_WIDTH - CORNER_WIDTH, (PATTERN_HEIGHT - CORNER_HEIGHT) + offset, CORNER_WIDTH, CORNER_HEIGHT, texWidth, texHeight);

        blit(x + (width - MIDDLE_WIDTH) / 2, y - MIDDLE_HEIGHT + 1, CORNER_WIDTH, offset, MIDDLE_WIDTH, MIDDLE_HEIGHT, texWidth, texHeight);
        blit(x + (width - MIDDLE_WIDTH) / 2, y + height - 1, CORNER_WIDTH, MIDDLE_HEIGHT + offset, MIDDLE_WIDTH, MIDDLE_HEIGHT, texWidth, texHeight);

        MC.getTextureManager().bindTexture(starTexture);

        var xOff = 0;
        var quality = ((IRelicItem) stack.getItem()).getRelicData(player, stack).calculateQuality();
        var glintCenter = -GLINT_WIDTH + (Minecraft.getSystemTime() % GLINT_PERIOD) / (float) GLINT_PERIOD / GLINT_ACTIVE * (quality * 3F + 2F * GLINT_WIDTH);

        for (var i = 1; i < quality + 1; i++) {
            var isAliquot = i % 2 == 1;
            var glint = Mth.clamp(1F - Math.abs(xOff + (isAliquot ? 1.5F : 1F) - glintCenter) / GLINT_WIDTH, 0F, 1F) * GLINT_STRENGTH;
            var color = (float) (1F + Math.sin(player.ticksExisted * i * 0.05F) * 0.1F) + glint;

            // Colors above 1 brighten through the blend's source factor: clamp as the fixed pipeline does.
            GL11.glColor4f(Math.min(color, 1F), Math.min(color, 1F), Math.min(color, 1F), 1F);

            blit(x + width / 2 - 14 + xOff, y - 10, isAliquot ? 0 : 3, 0, isAliquot ? 3 : 2, 5, 5, 5);

            xOff += 3;
        }

        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glDisable(GL11.GL_BLEND);

        GL11.glPopMatrix();
    }

    private static void blit(int x, int y, float u, float v, int width, int height, float textureWidth, float textureHeight) {
        Gui.func_146110_a(x, y, u, v, width, height, textureWidth, textureHeight);
    }
}
