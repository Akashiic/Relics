package it.hurts.sskirillss.relics.client.compat;

import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Style;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * Modern {@code Font} over the 1.7.10 {@link FontRenderer}. Components are drawn run by run, so every run keeps
 * its own RGB color and font (alt/illager fonts use the Standard Galactic font renderer).
 */
public final class Font {
    private static Font instance;

    public final int lineHeight = 9;

    private Font() {
    }

    public static Font get() {
        if (instance == null)
            instance = new Font();

        return instance;
    }

    private static FontRenderer vanilla() {
        return Minecraft.getMinecraft().fontRenderer;
    }

    private static FontRenderer renderer(Style style) {
        var mc = Minecraft.getMinecraft();

        return style.isAltFont() ? mc.standardGalacticFontRenderer : mc.fontRenderer;
    }

    private static String decorations(Style style) {
        var builder = new StringBuilder();

        if (style.isObfuscated())
            builder.append(EnumChatFormatting.OBFUSCATED);

        if (style.isBold())
            builder.append(EnumChatFormatting.BOLD);

        if (style.isStrikethrough())
            builder.append(EnumChatFormatting.STRIKETHROUGH);

        if (style.isUnderlined())
            builder.append(EnumChatFormatting.UNDERLINE);

        if (style.isItalic())
            builder.append(EnumChatFormatting.ITALIC);

        return builder.toString();
    }

    /**
     * Expands the literal {@code \n} sequences of converted .lang files.
     */
    static String unescape(String text) {
        return text.indexOf('\\') < 0 ? text : text.replace("\\n", "\n");
    }

    public int width(String text) {
        return vanilla().getStringWidth(text);
    }

    public int width(Component component) {
        var width = new int[1];

        component.visit((style, text) -> width[0] += renderer(style).getStringWidth(decorations(style) + unescape(text)), Style.EMPTY);

        return width[0];
    }

    /**
     * Draws a component; returns the x after the last character. {@code color} is ARGB and is used for runs
     * without their own color.
     */
    public int draw(Component component, float x, float y, int color, boolean shadow) {
        var cursor = new float[]{x};
        int alpha = (color >>> 24) == 0 ? 0xFF000000 : color & 0xFF000000;

        component.visit((style, text) -> {
            if (text.isEmpty())
                return;

            var font = renderer(style);
            int rgb = style.getColor() != null ? style.getColor() : color & 0xFFFFFF;
            String line = decorations(style) + unescape(text);

            cursor[0] = font.drawString(line, (int) cursor[0], (int) y, alpha | rgb, shadow);

            if (shadow)
                cursor[0] -= 1F;
        }, Style.EMPTY);

        GL11.glColor4f(1F, 1F, 1F, 1F);

        return (int) cursor[0];
    }

    public int draw(String text, float x, float y, int color, boolean shadow) {
        int argb = (color >>> 24) == 0 ? color | 0xFF000000 : color;

        return vanilla().drawString(unescape(text), (int) x, (int) y, argb, shadow);
    }

    /**
     * Word-wraps a component to {@code width} pixels, keeping styles (modern {@code Font#split}).
     */
    public List<Component> split(Component component, int width) {
        List<Component> lines = new ArrayList<>();
        var current = new Component.MutableComponent[]{Component.empty()};
        var currentWidth = new int[]{0};

        component.visit((style, text) -> {
            var font = renderer(style);
            var prefix = decorations(style);
            var words = unescape(text).split("(?<=\\s)|(?=\\n)", -1);

            for (var word : words) {
                if (word.equals("\n")) {
                    lines.add(current[0]);
                    current[0] = Component.empty();
                    currentWidth[0] = 0;

                    continue;
                }

                if (word.isEmpty())
                    continue;

                int wordWidth = font.getStringWidth(prefix + word);

                if (currentWidth[0] > 0 && currentWidth[0] + wordWidth > width && !word.isBlank()) {
                    lines.add(current[0]);
                    current[0] = Component.empty();
                    currentWidth[0] = 0;
                }

                // Words longer than a whole line are cut by characters.
                while (wordWidth > width && word.length() > 1) {
                    var cut = font.trimStringToWidth(prefix + word, width - currentWidth[0]).length() - prefix.length();

                    if (cut <= 0)
                        cut = 1;

                    current[0].append(Component.literal(word.substring(0, cut)).setStyle(style));
                    lines.add(current[0]);
                    current[0] = Component.empty();
                    currentWidth[0] = 0;
                    word = word.substring(cut);
                    wordWidth = font.getStringWidth(prefix + word);
                }

                current[0].append(Component.literal(word).setStyle(style));
                currentWidth[0] += wordWidth;
            }
        }, Style.EMPTY);

        lines.add(current[0]);

        return lines;
    }

    public String plainSubstrByWidth(String text, int width) {
        return vanilla().trimStringToWidth(text, width);
    }
}
