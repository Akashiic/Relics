package it.hurts.sskirillss.relics.utils.mc;

import net.minecraft.util.EnumChatFormatting;

/**
 * RGB values of the legacy chat colors (1.7.10 does not expose them) and nearest-color lookup.
 */
public final class ChatColors {
    private static final EnumChatFormatting[] COLORS = {
            EnumChatFormatting.BLACK, EnumChatFormatting.DARK_BLUE, EnumChatFormatting.DARK_GREEN, EnumChatFormatting.DARK_AQUA,
            EnumChatFormatting.DARK_RED, EnumChatFormatting.DARK_PURPLE, EnumChatFormatting.GOLD, EnumChatFormatting.GRAY,
            EnumChatFormatting.DARK_GRAY, EnumChatFormatting.BLUE, EnumChatFormatting.GREEN, EnumChatFormatting.AQUA,
            EnumChatFormatting.RED, EnumChatFormatting.LIGHT_PURPLE, EnumChatFormatting.YELLOW, EnumChatFormatting.WHITE
    };
    private static final int[] RGB = {
            0x000000, 0x0000AA, 0x00AA00, 0x00AAAA,
            0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
            0x555555, 0x5555FF, 0x55FF55, 0x55FFFF,
            0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF
    };

    private ChatColors() {
    }

    /**
     * @return the RGB value of a color formatting, or {@code null} for decorations/reset
     */
    public static Integer rgb(EnumChatFormatting formatting) {
        for (int i = 0; i < COLORS.length; i++)
            if (COLORS[i] == formatting)
                return RGB[i];

        return null;
    }

    public static EnumChatFormatting nearest(int rgb) {
        var r = (rgb >> 16) & 0xFF;
        var g = (rgb >> 8) & 0xFF;
        var b = rgb & 0xFF;

        var best = EnumChatFormatting.WHITE;
        var bestDistance = Long.MAX_VALUE;

        for (int i = 0; i < RGB.length; i++) {
            var dr = r - ((RGB[i] >> 16) & 0xFF);
            var dg = g - ((RGB[i] >> 8) & 0xFF);
            var db = b - (RGB[i] & 0xFF);
            // Weighted ("redmean"-like) distance gives better perceptual matches than plain RGB.
            long distance = 2L * dr * dr + 4L * dg * dg + 3L * db * db;

            if (distance < bestDistance) {
                bestDistance = distance;
                best = COLORS[i];
            }
        }

        return best;
    }
}
