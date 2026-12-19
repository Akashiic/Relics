package it.hurts.sskirillss.relics.utils.mc;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Objects;

/**
 * Immutable text style, modelled after the modern {@code net.minecraft.network.chat.Style}.
 * Unlike 1.7.10 {@code ChatStyle} it supports full RGB colors and font ids; renderers that only
 * understand legacy formatting codes get the closest {@link EnumChatFormatting} color.
 */
public final class Style {
    public static final ResourceLocation DEFAULT_FONT = new ResourceLocation("minecraft", "default");
    /**
     * Fonts rendered with the Standard Galactic Alphabet font renderer in 1.7.10.
     */
    public static final ResourceLocation ALT_FONT = new ResourceLocation("minecraft", "alt");
    public static final ResourceLocation ILLAGER_ALT_FONT = new ResourceLocation("minecraft", "illageralt");

    public static final Style EMPTY = new Style(null, null, null, null, null, null, null);

    @Nullable
    private final Integer color;
    @Nullable
    private final Boolean bold;
    @Nullable
    private final Boolean italic;
    @Nullable
    private final Boolean underlined;
    @Nullable
    private final Boolean strikethrough;
    @Nullable
    private final Boolean obfuscated;
    @Nullable
    private final ResourceLocation font;

    private Style(@Nullable Integer color, @Nullable Boolean bold, @Nullable Boolean italic, @Nullable Boolean underlined,
                  @Nullable Boolean strikethrough, @Nullable Boolean obfuscated, @Nullable ResourceLocation font) {
        this.color = color;
        this.bold = bold;
        this.italic = italic;
        this.underlined = underlined;
        this.strikethrough = strikethrough;
        this.obfuscated = obfuscated;
        this.font = font;
    }

    @Nullable
    public Integer getColor() {
        return color;
    }

    public boolean isBold() {
        return bold == Boolean.TRUE;
    }

    public boolean isItalic() {
        return italic == Boolean.TRUE;
    }

    public boolean isUnderlined() {
        return underlined == Boolean.TRUE;
    }

    public boolean isStrikethrough() {
        return strikethrough == Boolean.TRUE;
    }

    public boolean isObfuscated() {
        return obfuscated == Boolean.TRUE;
    }

    public ResourceLocation getFont() {
        return font == null ? DEFAULT_FONT : font;
    }

    /**
     * Whether this style should be drawn with the Standard Galactic Alphabet font.
     */
    public boolean isAltFont() {
        return font != null && (font.equals(ALT_FONT) || font.equals(ILLAGER_ALT_FONT));
    }

    public boolean isEmpty() {
        return this == EMPTY || equals(EMPTY);
    }

    public Style withColor(@Nullable Integer rgb) {
        return new Style(rgb == null ? null : rgb & 0xFFFFFF, bold, italic, underlined, strikethrough, obfuscated, font);
    }

    public Style withColor(@Nullable EnumChatFormatting formatting) {
        return withColor(formatting == null ? null : ChatColors.rgb(formatting));
    }

    public Style withBold(@Nullable Boolean value) {
        return new Style(color, value, italic, underlined, strikethrough, obfuscated, font);
    }

    public Style withItalic(@Nullable Boolean value) {
        return new Style(color, bold, value, underlined, strikethrough, obfuscated, font);
    }

    public Style withUnderlined(@Nullable Boolean value) {
        return new Style(color, bold, italic, value, strikethrough, obfuscated, font);
    }

    public Style withStrikethrough(@Nullable Boolean value) {
        return new Style(color, bold, italic, underlined, value, obfuscated, font);
    }

    public Style withObfuscated(@Nullable Boolean value) {
        return new Style(color, bold, italic, underlined, strikethrough, value, font);
    }

    public Style withFont(@Nullable ResourceLocation value) {
        return new Style(color, bold, italic, underlined, strikethrough, obfuscated, value);
    }

    public Style applyFormat(EnumChatFormatting formatting) {
        return switch (formatting) {
            case OBFUSCATED -> withObfuscated(true);
            case BOLD -> withBold(true);
            case STRIKETHROUGH -> withStrikethrough(true);
            case UNDERLINE -> withUnderlined(true);
            case ITALIC -> withItalic(true);
            case RESET -> EMPTY;
            default -> withColor(formatting);
        };
    }

    public Style applyFormats(EnumChatFormatting... formats) {
        var style = this;

        for (var format : formats)
            style = style.applyFormat(format);

        return style;
    }

    /**
     * Fills unset properties of this style from {@code parent}.
     */
    public Style applyTo(Style parent) {
        if (this == EMPTY)
            return parent;

        if (parent == EMPTY)
            return this;

        return new Style(
                color != null ? color : parent.color,
                bold != null ? bold : parent.bold,
                italic != null ? italic : parent.italic,
                underlined != null ? underlined : parent.underlined,
                strikethrough != null ? strikethrough : parent.strikethrough,
                obfuscated != null ? obfuscated : parent.obfuscated,
                font != null ? font : parent.font
        );
    }

    /**
     * Legacy formatting-code prefix (color first, then decorations) for vanilla font rendering.
     */
    public String toLegacyPrefix() {
        var builder = new StringBuilder();

        if (color != null)
            builder.append(ChatColors.nearest(color));

        if (isObfuscated())
            builder.append(EnumChatFormatting.OBFUSCATED);

        if (isBold())
            builder.append(EnumChatFormatting.BOLD);

        if (isStrikethrough())
            builder.append(EnumChatFormatting.STRIKETHROUGH);

        if (isUnderlined())
            builder.append(EnumChatFormatting.UNDERLINE);

        if (isItalic())
            builder.append(EnumChatFormatting.ITALIC);

        return builder.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;

        if (!(o instanceof Style other))
            return false;

        return Objects.equals(color, other.color) && Objects.equals(bold, other.bold) && Objects.equals(italic, other.italic)
                && Objects.equals(underlined, other.underlined) && Objects.equals(strikethrough, other.strikethrough)
                && Objects.equals(obfuscated, other.obfuscated) && Objects.equals(font, other.font);
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, bold, italic, underlined, strikethrough, obfuscated, font);
    }
}
