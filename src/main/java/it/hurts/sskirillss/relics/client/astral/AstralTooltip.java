package it.hurts.sskirillss.relics.client.astral;

import it.hurts.sskirillss.relics.client.compat.Font;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.items.AstralSatchelItem;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * The amounts drawn next to the entries, the floating "+n"/"-n" of each change, and the aimed entry's tooltip.
 *
 * <p>1.7.10 adaptations: there are no tooltip events, so the "inventory full" line and the tooltip's placement next
 * to the aimed entry are done here when the tooltip is built; the compact amounts are formatted here (Java 8 has no
 * compact number format); the outlined text is drawn as eight offset copies under the text.
 */
public class AstralTooltip {
    private static final Minecraft MC = Minecraft.getMinecraft();
    private static final List<Label> LABELS = new ArrayList<>();
    private static final float APPEAR_DURATION = 0.15F;

    private static Matrix4f viewProjection;
    private static Vec3 camera;
    private static UUID aimed;
    private static Label target;
    private static float focusedAt;
    private static UUID rejected;
    private static float rejectedUntil;

    private static String language;
    private static NumberFormat exactNumbers;

    private record Label(AstralSatchelItem.Entry entry, float x, float y, float radius, float opacity) {
    }

    private record Bounds(int x, int y, int width, int height) {
        boolean overlaps(Bounds other) {
            return x < other.x + other.width && x + width > other.x && y < other.y + other.height && y + height > other.y;
        }
    }

    public static void reset() {
        LABELS.clear();
        aimed = null;
        target = null;
        rejected = null;
    }

    public static void inventoryFull(UUID id) {
        rejected = id;
        rejectedUntil = AstralSpace.getTime() + 1.5F;
    }

    public static void beginFrame(UUID id, float time, Matrix4f projection, Vec3 origin) {
        viewProjection = projection;
        camera = origin;
        LABELS.clear();
        target = null;

        if (!Objects.equals(aimed, id)) {
            aimed = id;
            focusedAt = time;
        }

        prepareNumbers();
    }

    static void prepareNumbers() {
        var selected = MC.gameSettings.language;

        if (!selected.equals(language)) {
            language = selected;
            exactNumbers = NumberFormat.getIntegerInstance(Locale.forLanguageTag(selected.replace('_', '-')));
        }
    }

    static String formatCount(int amount, boolean focused) {
        return focused ? exactNumbers.format(amount) : compact(amount);
    }

    private static String compact(long amount) {
        var magnitude = Math.abs(amount);

        if (magnitude < 1_000)
            return String.valueOf(amount);

        var units = new String[]{"K", "M", "B"};
        var value = (double) amount;
        var unit = -1;

        while (Math.abs(value) >= 1_000D && unit < units.length - 1) {
            value /= 1_000D;
            unit++;
        }

        var rounded = Math.round(value * 10D) / 10D;

        return (rounded == Math.rint(rounded) ? String.valueOf((long) rounded) : String.valueOf(rounded)) + units[unit];
    }

    public static void add(AstralSatchelItem.Entry entry, float x, float y, float radius, float opacity) {
        var focused = entry.id().equals(aimed);
        var lineHeight = Font.get().lineHeight;

        if (!focused)
            opacity *= Mth.clamp(radius / lineHeight - 1F, 0F, 1F);

        if (opacity <= 0F)
            return;

        var label = new Label(entry, x, y, radius, opacity);

        if (focused)
            target = label;

        LABELS.add(label);
    }

    public static void renderCounts(GuiGraphics graphics) {
        if (!AstralSpace.isRendering() || MC.currentScreen != null || MC.gameSettings.hideGUI || viewProjection == null)
            return;

        var font = Font.get();

        LABELS.sort(Comparator.comparingDouble(Label::radius).reversed());

        var occupied = new ArrayList<Bounds>();

        for (var label : LABELS) {
            var entry = label.entry();
            var radius = label.radius();
            var scale = Mth.clamp(radius / (2F * font.lineHeight), 0.75F, 1.25F);

            if (entry.amount() > 1) {
                var text = formatCount(entry.amount(), label == target);
                var width = font.width(text) * scale;

                var x = label.x() + radius * 0.9F - width;
                var y = label.y() + radius * 0.9F - font.lineHeight * scale;

                var bounds = new Bounds(Math.round(x) - 1, Math.round(y) - 1, (int) Math.ceil(width) + 2, (int) Math.ceil(font.lineHeight * scale) + 2);

                if (label == target || occupied.stream().noneMatch(bounds::overlaps)) {
                    drawCount(graphics, text, x, y, scale, 0xFFFFFF, label.opacity());

                    occupied.add(bounds);
                }
            }

            occupied.add(new Bounds(Math.round(label.x() - radius * 0.7F), Math.round(label.y() - radius * 0.7F), Math.round(radius * 1.4F), Math.round(radius * 1.4F)));
        }

        for (var change : AstralMotion.getChanges()) {
            var progress = Math.min(1F, change.age() / AstralMotion.CHANGE_DURATION);
            var pos = change.position().subtract(camera);
            var point = viewProjection.transform(new Vector4f((float) pos.x, (float) pos.y, (float) pos.z, 1F));

            if (point.w <= 0F || Math.abs(point.x) > point.w || Math.abs(point.y) > point.w)
                continue;

            var x = (1F + point.x / point.w) * graphics.guiWidth() * 0.5F;
            var y = (1F - point.y / point.w) * graphics.guiHeight() * 0.5F;
            var text = (change.amount() > 0 ? "+" : "") + compact(change.amount());
            var color = AstralSpace.isVisuallyFlawless() ? 0xFFE598 : change.amount() > 0 ? 0x96FFD0 : 0xBDDDFF;

            drawCount(graphics, text, x + 8F, y - 16F - progress * 16F, 1F, color, change.opacity());
        }

        graphics.flush();
    }

    static void drawCount(GuiGraphics graphics, String text, float x, float y, float scale, int color, float opacity) {
        var alpha = (int) (opacity * 255F);

        // The 1.7.10 font renderer draws an alpha under 4 as opaque.
        if (alpha < 4)
            return;

        var font = Font.get();
        var pose = graphics.pose();
        var outline = 0x090817 | alpha << 24;

        pose.pushPose();
        pose.translate(x, y, 0F);
        pose.scale(scale, scale, 1F);

        for (var dx = -1; dx <= 1; dx++) {
            for (var dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0)
                    graphics.drawString(font, text, dx, dy, outline, false);
            }
        }

        graphics.drawString(font, text, 0, 0, color | alpha << 24, false);

        pose.popPose();
    }

    public static void render(GuiGraphics graphics) {
        if (!AstralSpace.isRendering() || MC.currentScreen != null || MC.gameSettings.hideGUI || target == null)
            return;

        render(graphics, target.entry(), 0, 0);
    }

    @SuppressWarnings("unchecked")
    private static List<Component> lines(AstralSatchelItem.Entry entry) {
        var lines = new ArrayList<Component>();

        for (var line : (List<String>) entry.stack().getTooltip(MC.thePlayer, MC.gameSettings.advancedItemTooltips))
            lines.add(Component.literal(line));

        // Upstream: RenderTooltipEvent.GatherComponents.
        if (!lines.isEmpty() && entry.id().equals(rejected) && AstralSpace.getTime() < rejectedUntil)
            lines.add(1, Component.literal(EnumChatFormatting.RED + Component.translatable("relics.message.astral_satchel.inventory_full").getString()));

        return lines;
    }

    static void render(GuiGraphics graphics, AstralSatchelItem.Entry entry, int x, int y) {
        var lines = lines(entry);

        if (lines.isEmpty())
            return;

        var pose = graphics.pose();

        pose.pushPose();

        // Upstream: RenderTooltipEvent.Pre, which places the tooltip next to the aimed entry outside of screens.
        if (MC.currentScreen == null && target != null) {
            var font = Font.get();
            var progress = Mth.clamp((AstralSpace.getTime() - focusedAt) / APPEAR_DURATION, 0F, 1F);
            var scale = 0.5F + 0.25F * progress * progress * (3F - 2F * progress);
            var width = lines.stream().mapToInt(font::width).max().orElse(0);
            var gap = target.radius() / scale + 6F;
            var right = target.x() + (gap + 12 + width) * scale < graphics.guiWidth() - 4;

            pose.translate(target.x() + (right ? gap : -(gap + 24 + width)) * scale, target.y(), 0F);
            pose.scale(scale, scale, 1F);
        }

        try {
            graphics.renderComponentTooltip(Font.get(), lines, x, y);
        } finally {
            pose.popPose();
        }
    }
}
