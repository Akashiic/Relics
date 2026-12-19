package it.hurts.sskirillss.relics.utils.mc;

import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * Rich text component modelled after the modern {@code net.minecraft.network.chat.Component}
 * (literal / translatable contents, RGB-capable {@link Style}, siblings).
 * <p>
 * Translation is resolved lazily on the side that renders it. Use {@link #toChatComponent()} when the
 * text is sent to a client (chat, action bar) so the client translates it with its own language files.
 */
public abstract class Component {
    public static MutableComponent literal(String text) {
        return new MutableComponent(text, null, null, new Object[0]);
    }

    public static MutableComponent empty() {
        return literal("");
    }

    public static MutableComponent translatable(String key, Object... args) {
        return new MutableComponent(null, key, null, args);
    }

    public static MutableComponent translatableWithFallback(String key, @Nullable String fallback, Object... args) {
        return new MutableComponent(null, key, fallback, args);
    }

    /**
     * Converts a vanilla component (e.g. an entity display name) keeping its text (its style is not carried over: the vanilla call for it exists only on the client).
     */
    public static MutableComponent fromVanilla(IChatComponent vanilla) {
        // getFormattedText is client-only in 1.7.10: the server would crash on it.
        return literal(vanilla.getUnformattedText());
    }

    public abstract Style getStyle();

    public abstract List<Component> getSiblings();

    @Nullable
    public abstract String getLiteral();

    @Nullable
    public abstract String getKey();

    public abstract Object[] getArgs();

    /**
     * Resolved own text of this node (without siblings and formatting).
     */
    public String getContentsString() {
        if (getLiteral() != null)
            return getLiteral();

        var key = getKey();
        var fallback = ((MutableComponent) this).getFallback();

        if (fallback != null && !StatCollector.canTranslate(key))
            return format(fallback, resolveArgs(false));

        return StatCollector.translateToLocalFormatted(key, resolveArgs(false));
    }

    private Object[] resolveArgs(boolean formatted) {
        var args = getArgs();
        var resolved = new Object[args.length];

        for (int i = 0; i < args.length; i++)
            resolved[i] = args[i] instanceof Component component ? (formatted ? component.getFormattedText() : component.getString()) : args[i];

        return resolved;
    }

    private static String format(String pattern, Object[] args) {
        try {
            return String.format(pattern, args);
        } catch (RuntimeException e) {
            return pattern;
        }
    }

    /**
     * Modern {@code getVisualOrderText()}: components are rendered directly, so this is the component itself.
     */
    public Component getVisualOrderText() {
        return this;
    }

    /**
     * Plain text of the whole tree, without formatting codes.
     */
    public String getString() {
        var builder = new StringBuilder(getContentsString());

        for (var sibling : getSiblings())
            builder.append(sibling.getString());

        return builder.toString();
    }

    /**
     * Whole tree as a string with legacy formatting codes, suitable for vanilla font rendering/tooltips.
     */
    public String getFormattedText() {
        var builder = new StringBuilder();

        visit((style, text) -> {
            if (text.isEmpty())
                return;

            builder.append(EnumChatFormatting.RESET).append(style.toLegacyPrefix()).append(text);
        }, Style.EMPTY);

        return builder.toString();
    }

    /**
     * Walks the tree in render order, passing each text run with its effective style.
     */
    public void visit(StyledVisitor visitor, Style parentStyle) {
        var style = getStyle().applyTo(parentStyle);
        var key = getKey();

        if (key != null && getArgs().length > 0 && hasComponentArgs()) {
            // Keep argument styling: split the translated pattern around %s / %n$s placeholders.
            visitTranslation(visitor, style);
        } else {
            visitor.accept(style, getContentsString());
        }

        for (var sibling : getSiblings())
            sibling.visit(visitor, style);
    }

    private boolean hasComponentArgs() {
        for (var arg : getArgs())
            if (arg instanceof Component)
                return true;

        return false;
    }

    private void visitTranslation(StyledVisitor visitor, Style style) {
        var key = getKey();
        var fallback = ((MutableComponent) this).getFallback();
        var pattern = fallback != null && !StatCollector.canTranslate(key) ? fallback : StatCollector.translateToLocal(key);
        var args = getArgs();
        var implicit = 0;
        var i = 0;
        var text = new StringBuilder();

        while (i < pattern.length()) {
            var c = pattern.charAt(i);

            if (c == '%' && i + 1 < pattern.length()) {
                var next = pattern.charAt(i + 1);

                if (next == '%') {
                    text.append('%');
                    i += 2;

                    continue;
                }

                var end = i + 1;
                var index = -1;

                while (end < pattern.length() && Character.isDigit(pattern.charAt(end)))
                    end++;

                if (end < pattern.length() && pattern.charAt(end) == '$' && end > i + 1) {
                    index = Integer.parseInt(pattern.substring(i + 1, end)) - 1;
                    end++;
                }

                if (end < pattern.length() && pattern.charAt(end) == 's') {
                    if (index < 0)
                        index = implicit++;

                    if (text.length() > 0) {
                        visitor.accept(style, text.toString());
                        text.setLength(0);
                    }

                    if (index >= 0 && index < args.length) {
                        if (args[index] instanceof Component component)
                            component.visit(visitor, style);
                        else
                            visitor.accept(style, String.valueOf(args[index]));
                    }

                    i = end + 1;

                    continue;
                }
            }

            text.append(c);
            i++;
        }

        if (text.length() > 0)
            visitor.accept(style, text.toString());
    }

    /**
     * Builds a vanilla component tree for network transfer (translated client-side).
     */
    public IChatComponent toChatComponent() {
        IChatComponent result;

        if (getLiteral() != null) {
            result = new ChatComponentText(getLiteral());
        } else {
            var args = getArgs();
            var converted = new Object[args.length];

            for (int i = 0; i < args.length; i++)
                converted[i] = args[i] instanceof Component component ? component.toChatComponent() : args[i];

            result = new ChatComponentTranslation(getKey(), converted);
        }

        result.setChatStyle(toChatStyle(getStyle()));

        for (var sibling : getSiblings())
            result.appendSibling(sibling.toChatComponent());

        return result;
    }

    private static ChatStyle toChatStyle(Style style) {
        var chat = new ChatStyle();

        if (style.getColor() != null)
            chat.setColor(ChatColors.nearest(style.getColor()));

        if (style.isBold())
            chat.setBold(true);

        if (style.isItalic())
            chat.setItalic(true);

        if (style.isUnderlined())
            chat.setUnderlined(true);

        if (style.isStrikethrough())
            chat.setStrikethrough(true);

        if (style.isObfuscated())
            chat.setObfuscated(true);

        return chat;
    }

    @Override
    public String toString() {
        return getString();
    }

    @FunctionalInterface
    public interface StyledVisitor {
        void accept(Style style, String text);
    }

    // ------------------------------------------------------------------------------------------

    /**
     * The only concrete component type; kept separate so upstream {@code MutableComponent} references port as-is.
     */
    public static class MutableComponent extends Component {
        @Nullable
        private final String literal;
        @Nullable
        private final String key;
        @Nullable
        private final String fallback;
        private final Object[] args;
        private final List<Component> siblings = new ArrayList<>();
        private Style style = Style.EMPTY;

        MutableComponent(@Nullable String literal, @Nullable String key, @Nullable String fallback, Object[] args) {
            this.literal = literal;
            this.key = key;
            this.fallback = fallback;
            this.args = args == null ? new Object[0] : args;
        }

        @Nullable
        public String getFallback() {
            return fallback;
        }

        @Override
        public Style getStyle() {
            return style;
        }

        @Override
        public List<Component> getSiblings() {
            return Collections.unmodifiableList(siblings);
        }

        @Nullable
        @Override
        public String getLiteral() {
            return literal;
        }

        @Nullable
        @Override
        public String getKey() {
            return key;
        }

        @Override
        public Object[] getArgs() {
            return args;
        }

        public MutableComponent setStyle(Style style) {
            this.style = style;

            return this;
        }

        public MutableComponent withStyle(Style style) {
            this.style = style.applyTo(this.style);

            return this;
        }

        public MutableComponent withStyle(UnaryOperator<Style> modifier) {
            this.style = modifier.apply(this.style);

            return this;
        }

        public MutableComponent withStyle(EnumChatFormatting... formats) {
            this.style = this.style.applyFormats(formats);

            return this;
        }

        public MutableComponent withColor(int rgb) {
            this.style = this.style.withColor(rgb);

            return this;
        }

        public MutableComponent append(Component sibling) {
            this.siblings.add(sibling);

            return this;
        }

        public MutableComponent append(String text) {
            return append(literal(text));
        }

        /**
         * Deep copy (contents, style and siblings).
         */
        public MutableComponent copy() {
            var copy = plainCopy();

            copy.style = this.style;

            for (var sibling : siblings)
                copy.siblings.add(((MutableComponent) sibling).copy());

            return copy;
        }

        /**
         * Copy of the contents only, without style and siblings.
         */
        public MutableComponent plainCopy() {
            return new MutableComponent(literal, key, fallback, args.clone());
        }
    }
}
