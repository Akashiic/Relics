package it.hurts.sskirillss.relics.client.astral;

import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.client.renderer.sky.AstralSprites;
import it.hurts.sskirillss.relics.client.renderer.sky.ConstellationRenderer;
import it.hurts.sskirillss.relics.client.renderer.sky.ConstellationRenderer.ConstellationLine;
import it.hurts.sskirillss.relics.client.renderer.sky.StarFieldRenderer;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import it.hurts.sskirillss.relics.items.AstralSatchelItem;
import it.hurts.sskirillss.relics.items.AstralSatchelItem.Entry;
import it.hurts.sskirillss.relics.items.AstralSatchelItem.WindowScale;
import it.hurts.sskirillss.relics.utils.RenderUtils;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * The tier-2 storage window of the Astral Satchel (upstream's {@code AstralStorageView}): the satchel's tooltip grows
 * into a window that shows the stored entries over a preview of astral space.
 * <p>
 * 1.7.10 differences: the window starts from the vanilla tooltip box of the satchel (1.7.10 has no tooltip event to
 * copy), the sky is drawn through a GL viewport, and the opening reveals the contents as the window grows instead of
 * upstream's void sweep through an offscreen target.
 */
class AstralStorageView {
    private static final Minecraft MC = Minecraft.getMinecraft();
    private static final int ICON_SIZE = 16;
    private static final int MIN_COLUMNS = 6;
    private static final int BORDER = 4;
    private static final int PADDING_Y = BORDER + ICON_SIZE / 2;
    private static final int MARGIN = 8;
    private static final int INNER_PADDING = 3;

    private static final int BACKGROUND = 0xF0100010;
    private static final int BORDER_TOP = 0x505000FF;
    private static final int BORDER_BOTTOM = 0x5028007F;

    private static final Vector3f RIGHT = new Vector3f(1F, 0F, 0F);
    private static final Vector3f UP = new Vector3f(0F, -1F, 0F);

    private final List<Icon> icons = new ArrayList<>();
    private final Map<UUID, ItemAnimation> animations = new HashMap<>();

    private final int maxArea;

    @Getter
    private WindowScale windowScale;

    @Getter
    private Icon held;
    @Getter
    private Icon hovered;

    private float windowLeft;
    private float windowTop;
    private float windowWidth;
    private float windowHeight;
    private float paddingX;
    private Vector2f dragOffset;
    private int resizeX;
    private int resizeY;
    private WindowScale dragScale;
    private boolean moved;

    private Tooltip tooltip;
    private long lastFrame = System.nanoTime();
    private boolean closing;
    private float progress;
    private float resize;
    private float opacity = 1F;

    private List<Entry> entries;
    private double radius;

    private float left;
    private float top;
    private float width;
    private float height;

    final class Icon {
        private final Entry entry;
        private final float u;
        private final float v;

        Icon(Entry entry) {
            this.entry = entry;

            var position = AstralSatchelItem.clamp(entry.position(), radius);
            var x = position.x / (radius - 1D);
            var y = position.y / (radius - 1D);

            u = (float) ((1D + project(x, y)) / 2D);
            v = (float) ((1D - project(y, x)) / 2D);
        }

        Entry entry() {
            return entry;
        }

        float x() {
            return windowLeft + paddingX + u * (windowWidth - 2 * paddingX);
        }

        float y() {
            return windowTop + PADDING_Y + v * (windowHeight - 2 * PADDING_Y);
        }

        boolean contains(float mouseX, float mouseY) {
            var x = x();
            var y = y();

            return mouseX >= x - 8 && mouseX < x + 8 && mouseY >= y - 8 && mouseY < y + 8;
        }
    }

    private record ItemAnimation(long start, Icon icon, Vec3[] sparks) {
        float progress(long now) {
            return (now - start) / 300_000_000F;
        }
    }

    /**
     * The satchel's vanilla tooltip: its lines and the box {@code GuiScreen#drawHoveringText} puts them in.
     */
    private record Tooltip(List<String> lines, int left, int top, int width, int height) {
        @SuppressWarnings("unchecked")
        static Tooltip create(ItemStack satchel, int x, int y, int screenWidth, int screenHeight) {
            var raw = (List<String>) satchel.getTooltip(MC.thePlayer, MC.gameSettings.advancedItemTooltips);
            var lines = new ArrayList<String>();

            for (var i = 0; i < raw.size(); i++)
                lines.add(i == 0 ? satchel.getRarity().rarityColor + raw.get(i) : EnumChatFormatting.GRAY + raw.get(i));

            var width = 0;

            for (var line : lines)
                width = Math.max(width, MC.fontRenderer.getStringWidth(line));

            var height = 8 + (lines.size() > 1 ? 2 + (lines.size() - 1) * 10 : 0);
            var left = x + 12;
            var top = y - 12;

            if (left + width > screenWidth)
                left -= 28 + width;

            if (top + height + 6 > screenHeight)
                top = screenHeight - height - 6;

            return new Tooltip(lines, left, top, Math.max(1, width), height);
        }

        int right() {
            return left + width;
        }

        void render(float left, float top, float width, float height, float alpha) {
            var color = (int) (alpha * 255F);

            // The 1.7.10 font renderer draws an alpha under 4 as opaque.
            if (color < 4)
                return;

            var scale = Math.min(1F, Math.min(width / this.width, height / this.height));

            GL11.glPushMatrix();
            GL11.glTranslatef(left + (width - this.width * scale) / 2F, top + (height - this.height * scale) / 2F, 1F);
            GL11.glScalef(scale, scale, 1F);
            GL11.glEnable(GL11.GL_BLEND);

            var y = 0;

            for (var i = 0; i < lines.size(); i++) {
                MC.fontRenderer.drawStringWithShadow(lines.get(i), 0, y, 0xFFFFFF | color << 24);

                y += i == 0 ? 12 : 10;
            }

            GL11.glPopMatrix();
        }
    }

    AstralStorageView(GuiContainer screen, ItemStack satchel, int x, int y) {
        tooltip = Tooltip.create(satchel, x, y, screen.width, screen.height);
        maxArea = AstralSatchelItem.getMaxWindowArea(MC.thePlayer, satchel);

        var scale = RelicsDataComponents.ASTRAL_SATCHEL_WINDOW_SCALE.get(satchel);

        if (scale == null)
            setWindowScale((tooltip.width() - 2 * BORDER) / (float) ICON_SIZE, (tooltip.height() - 2 * BORDER) / (float) ICON_SIZE);
        else
            setWindowScale(scale.width(), scale.height());

        windowLeft = tooltip.left() >= x ? tooltip.left() : tooltip.right() - windowWidth;
        windowTop = tooltip.top();
    }

    void toggle(GuiContainer screen, ItemStack satchel, int x, int y) {
        if (isReady())
            tooltip = Tooltip.create(satchel, x, y, screen.width, screen.height);

        closing = !closing;
        held = null;

        stopDrag();
    }

    boolean isClosed() {
        return closing && resize == 0F;
    }

    boolean isReady() {
        return !closing && progress == 1F;
    }

    boolean contains(double x, double y) {
        return x >= left - MARGIN && x < left + width + MARGIN && y >= top - MARGIN && y < top + height + MARGIN;
    }

    private static int edge(float position, float start, float size) {
        return position < start + BORDER ? -1 : position >= start + size - BORDER ? 1 : 0;
    }

    boolean isBorder(float x, float y) {
        return edge(x, windowLeft, windowWidth) != 0 || edge(y, windowTop, windowHeight) != 0;
    }

    private void setWindowScale(float columns, float rows) {
        var screen = MC.currentScreen;
        var maxColumns = (screen.width - 2 * (MARGIN + BORDER)) / (float) ICON_SIZE;
        var maxRows = (screen.height - 2 * (MARGIN + BORDER)) / (float) ICON_SIZE;

        if (dragScale != null && resizeX != 0 && resizeY != 0) {
            var startColumns = dragScale.width();
            var startRows = dragScale.height();
            var scale = (columns * startColumns + rows * startRows) / (Mth.square(startColumns) + Mth.square(startRows));
            var screenLimit = Math.min(maxColumns / startColumns, maxRows / startRows);
            var areaLimit = (float) Math.sqrt(maxArea / (startColumns * startRows));

            scale = Math.min(scale, Math.min(screenLimit, areaLimit));

            columns = startColumns * scale;
            rows = startRows * scale;
        } else if (dragScale != null && resizeX != 0)
            maxColumns = Math.min(maxColumns, maxArea / rows);

        windowScale = WindowScale.fit(Mth.clamp(columns, MIN_COLUMNS, maxColumns), Math.min(rows, maxRows), maxArea);

        windowWidth = ICON_SIZE * Math.max(MIN_COLUMNS, windowScale.width()) + 2 * BORDER;
        windowHeight = ICON_SIZE * windowScale.height() + 2 * BORDER;
        paddingX = (windowWidth - ICON_SIZE * (windowScale.width() - 1F)) / 2F;
    }

    boolean isDragging() {
        return dragOffset != null;
    }

    void startDrag(float x, float y, boolean canResize) {
        resizeX = canResize ? edge(x, windowLeft, windowWidth) : 0;
        resizeY = canResize ? edge(y, windowTop, windowHeight) : 0;
        dragScale = resizeX == 0 && resizeY == 0 ? null : windowScale;
        dragOffset = dragScale == null ? new Vector2f(x - windowLeft, y - windowTop) : new Vector2f(x, y);
    }

    void drag(float x, float y) {
        if (dragOffset == null)
            return;

        moved = true;

        if (dragScale == null) {
            windowLeft = x - dragOffset.x;
            windowTop = y - dragOffset.y;

            return;
        }

        var previousWidth = windowWidth;
        var previousHeight = windowHeight;

        setWindowScale(dragScale.width() + (x - dragOffset.x) * resizeX / ICON_SIZE,
                dragScale.height() + (y - dragOffset.y) * resizeY / ICON_SIZE);

        if (resizeX < 0)
            windowLeft += previousWidth - windowWidth;

        if (resizeY < 0)
            windowTop += previousHeight - windowHeight;
    }

    boolean stopDrag() {
        var resized = dragScale != null && !windowScale.equals(dragScale);

        dragOffset = null;
        dragScale = null;

        return resized;
    }

    Icon pick(float x, float y) {
        for (var i = icons.size() - 1; i >= 0; i--) {
            var icon = icons.get(i);

            if (icon != held && icon.contains(x, y))
                return icon;
        }

        return null;
    }

    void hold(Icon icon) {
        held = icon;

        if (icon != null)
            animate(icon);
    }

    float horizontal(float x) {
        return windowWidth == 2 * paddingX ? 0F : 2F * (x - windowLeft - paddingX) / (windowWidth - 2 * paddingX) - 1F;
    }

    float vertical(float y) {
        return windowHeight == 2 * PADDING_Y ? 0F : 1F - 2F * (y - windowTop - PADDING_Y) / (windowHeight - 2 * PADDING_Y);
    }

    private static double project(double x, double y) {
        var base = 2D + x * x - y * y;
        var offset = 2D * Math.sqrt(2D) * x;

        return (Math.sqrt(Math.max(0D, base + offset)) - Math.sqrt(Math.max(0D, base - offset))) / 2D;
    }

    private float clampPosition(float position, float size, int screenSize) {
        return moved ? Mth.clamp(position, MARGIN - size, screenSize - MARGIN)
                : Mth.clamp(position, MARGIN, screenSize - size - MARGIN);
    }

    private static float smoothstep(float t) {
        return t * t * (3F - 2F * t);
    }

    private void layout(GuiContainer screen, ItemStack satchel, double radius) {
        var size = smoothstep(resize);

        if (windowWidth > screen.width - 2 * MARGIN || windowHeight > screen.height - 2 * MARGIN)
            setWindowScale(windowScale.width(), windowScale.height());

        windowLeft = clampPosition(windowLeft, windowWidth, screen.width);
        windowTop = clampPosition(windowTop, windowHeight, screen.height);

        left = Mth.lerp(size, tooltip.left(), windowLeft);
        top = Mth.lerp(size, tooltip.top(), windowTop);
        width = Mth.lerp(size, tooltip.width(), windowWidth);
        height = Mth.lerp(size, tooltip.height(), windowHeight);

        var contents = AstralSatchelItem.getEntries(satchel);

        // 1.7.10 decodes the component on every read, so compare the contents rather than the list instance.
        var changed = !sameEntries(contents, entries);

        if (changed || radius != this.radius) {
            var previous = held;

            held = null;
            this.radius = radius;

            icons.clear();

            for (var entry : contents) {
                var icon = new Icon(entry);

                icons.add(icon);

                if (previous != null && previous.entry.id().equals(entry.id()) && previous.entry.position().equals(entry.position()))
                    held = icon;
            }

            icons.sort(Comparator.comparingDouble(icon -> icon.entry.position().z));

            if (entries != null && changed)
                animateChanges();

            entries = contents;
        }
    }

    private static boolean sameEntries(List<Entry> a, List<Entry> b) {
        if (b == null || a.size() != b.size())
            return false;

        for (var i = 0; i < a.size(); i++) {
            var first = a.get(i);
            var second = b.get(i);

            if (!first.id().equals(second.id()) || first.amount() != second.amount() || !first.position().equals(second.position())
                    || !AstralSatchelItem.isSameItemSameComponents(first.stack(), second.stack()))
                return false;
        }

        return true;
    }

    private void animateChanges() {
        var previous = new HashMap<UUID, Entry>();

        for (var entry : entries)
            previous.put(entry.id(), entry);

        for (var icon : icons) {
            var entry = icon.entry;
            var old = previous.remove(entry.id());

            if (old == null || old.amount() != entry.amount() || !old.position().equals(entry.position()))
                animate(icon);
        }

        for (var removed : previous.values())
            animate(new Icon(removed));
    }

    private void animate(Icon icon) {
        var sparks = new Vec3[7];

        for (var i = 0; i < sparks.length; i++)
            sparks[i] = AstralFX.randomInSphere(24D);

        animations.put(icon.entry.id(), new ItemAnimation(lastFrame, icon, sparks));
    }

    float getItemScale(UUID id) {
        var animation = animations.get(id);

        return animation == null ? 1F : 1F + 0.2F * Mth.square(Mth.sin(Mth.PI * animation.progress(lastFrame)));
    }

    Vector2f freePosition() {
        var result = new Vector2f(windowLeft + windowWidth / 2F, windowTop + windowHeight / 2F);

        if (icons.isEmpty())
            return result;

        var best = 0F;
        var random = new Random(icons.size());

        for (var i = 0; i < width * height / (ICON_SIZE * ICON_SIZE); i++) {
            var x = windowLeft + paddingX + random.nextFloat() * (windowWidth - 2 * paddingX);
            var y = windowTop + PADDING_Y + random.nextFloat() * (windowHeight - 2 * PADDING_Y);
            var gap = Float.MAX_VALUE;

            for (var icon : icons)
                gap = Math.min(gap, Mth.square(x - icon.x()) + Mth.square(y - icon.y()));

            if (gap > best) {
                best = gap;

                result.set(x, y);
            }
        }

        return result;
    }

    void render(GuiGraphics graphics, GuiContainer screen, ItemStack satchel, int mouseX, int mouseY, int distributed, boolean showSatchelTooltip) {
        var now = System.nanoTime();
        var delta = (now - lastFrame) / 1.0E9F;
        var step = delta / 0.9F;
        var previousResize = resize;

        var carried = MC.thePlayer.inventory.getItemStack();
        var showTooltip = !closing || carried == null && showSatchelTooltip;

        lastFrame = now;
        resize = Mth.clamp(resize + (closing ? -step : step), 0F, 1F);

        if (isClosed())
            return;

        if (closing) {
            var remaining = previousResize == 0F ? 0F : resize / previousResize;

            progress *= remaining;
            opacity = Mth.lerp(remaining, showTooltip ? 1F : 0F, opacity);
        } else {
            progress = Math.min(1F, progress + delta / AstralSpace.TRANSITION_DURATION);
            opacity = Math.min(1F, opacity + step);
        }

        var coverage = AstralSpace.ease(progress);
        var alpha = smoothstep(opacity);

        var relic = (AstralSatchelItem) satchel.getItem();
        var golden = relic.getRelicData(MC.thePlayer, satchel).isVisuallyFlawless();
        var palette = golden ? AstralPalette.GOLDEN : AstralPalette.DEFAULT;

        layout(screen, satchel, relic.getRadius(MC.thePlayer, satchel));

        AstralTooltip.prepareNumbers();

        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_LIGHTING);

        GL11.glPushMatrix();
        GL11.glTranslatef(0F, 0F, 320F);

        var x = Math.round(left);
        var y = Math.round(top);

        var frameWidth = 2 * Math.round(width / 2F);
        var frameHeight = Math.round(height);

        var sceneWidth = width + 2 * INNER_PADDING;
        var sceneHeight = height + 2 * INNER_PADDING;

        var start = BACKGROUND;
        var end = BACKGROUND;

        if (golden) {
            start = lerpArgb(coverage, start, 0xFA301D10);
            end = lerpArgb(coverage, end, 0xFA150D0C);
        }

        GL11.glPushMatrix();
        applyFrame(x, y, frameWidth, frameHeight, sceneWidth, sceneHeight);
        renderBackground(x, y, frameWidth, frameHeight, start, end, alpha);
        GL11.glPopMatrix();

        if (carried != null)
            held = null;
        else if (held != null)
            carried = held.entry.stack();

        graphics.enableScissor(x - INNER_PADDING, y - INNER_PADDING, Math.round(left + width) + INNER_PADDING, Math.round(top + height) + INNER_PADDING);

        renderContents(graphics, palette, carried, mouseX, mouseY);

        graphics.disableScissor();

        // Upstream draws the tooltip over the opening sweep; here it fades out while the window grows.
        if (showTooltip && coverage < 1F)
            tooltip.render(left, top, width, height, alpha * (1F - coverage));

        GL11.glPushMatrix();
        applyFrame(x, y, frameWidth, frameHeight, sceneWidth, sceneHeight);
        GL11.glTranslatef(0F, 0F, 40F);
        renderBorder(x, y, frameWidth, frameHeight, alpha);
        GL11.glPopMatrix();

        GL11.glPopMatrix();

        if (held != null)
            renderHeld(graphics, palette, mouseX, mouseY, held.entry.amount() - distributed);

        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    /**
     * Maps the whole-pixel frame onto the window's exact bounds, as upstream's frame matrix does.
     */
    private void applyFrame(int x, int y, int frameWidth, int frameHeight, float sceneWidth, float sceneHeight) {
        GL11.glTranslatef(left - INNER_PADDING, top - INNER_PADDING, 0F);
        GL11.glScalef(sceneWidth / (frameWidth + 2 * INNER_PADDING), sceneHeight / (frameHeight + 2 * INNER_PADDING), 1F);
        GL11.glTranslatef(INNER_PADDING - x, INNER_PADDING - y, 0F);
    }

    private static int lerpArgb(float amount, int from, int to) {
        var a = (int) Mth.lerp(amount, from >>> 24, to >>> 24);
        var r = (int) Mth.lerp(amount, from >> 16 & 255, to >> 16 & 255);
        var g = (int) Mth.lerp(amount, from >> 8 & 255, to >> 8 & 255);
        var b = (int) Mth.lerp(amount, from & 255, to & 255);

        return a << 24 | r << 16 | g << 8 | b;
    }

    private static int fade(int color, float alpha) {
        return (int) ((color >>> 24) * alpha) << 24 | color & 0xFFFFFF;
    }

    /**
     * The background of 1.7.10's {@code GuiScreen#drawHoveringText} (upstream's {@code TooltipRenderUtil} without the
     * border), around the box at {@code x, y}.
     */
    private static void renderBackground(int x, int y, int width, int height, int start, int end, float alpha) {
        start = fade(start, alpha);
        end = fade(end, alpha);

        gradient(x - 3, y - 4, x + width + 3, y - 3, start, start);
        gradient(x - 3, y + height + 3, x + width + 3, y + height + 4, end, end);
        gradient(x - 3, y - 3, x + width + 3, y + height + 3, start, end);
        gradient(x - 4, y - 3, x - 3, y + height + 3, start, end);
        gradient(x + width + 3, y - 3, x + width + 4, y + height + 3, start, end);
    }

    private static void renderBorder(int x, int y, int width, int height, float alpha) {
        var top = fade(BORDER_TOP, alpha);
        var bottom = fade(BORDER_BOTTOM, alpha);

        gradient(x - 3, y - 3 + 1, x - 3 + 1, y + height + 3 - 1, top, bottom);
        gradient(x + width + 2, y - 3 + 1, x + width + 3, y + height + 3 - 1, top, bottom);
        gradient(x - 3, y - 3, x + width + 3, y - 3 + 1, top, top);
        gradient(x - 3, y + height + 2, x + width + 3, y + height + 3, bottom, bottom);
    }

    private static void gradient(float x1, float y1, float x2, float y2, int from, int to) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glShadeModel(GL11.GL_SMOOTH);

        var tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();
        tessellator.setColorRGBA(from >> 16 & 255, from >> 8 & 255, from & 255, from >>> 24);
        tessellator.addVertex(x2, y1, 0D);
        tessellator.addVertex(x1, y1, 0D);
        tessellator.setColorRGBA(to >> 16 & 255, to >> 8 & 255, to & 255, to >>> 24);
        tessellator.addVertex(x1, y2, 0D);
        tessellator.addVertex(x2, y2, 0D);
        tessellator.draw();

        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    private void renderHeld(GuiGraphics graphics, AstralPalette palette, int x, int y, int amount) {
        GL11.glPushMatrix();
        GL11.glTranslatef(0F, 0F, 400F);

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDepthMask(false);

        var glow = AstralSprites.begin(AstralSprites.STAR_GLOW);

        AstralSprites.quad(glow, AstralSprites.IDENTITY, x, y, 1F, RIGHT, UP, 18F, 0F, glowColor(held.entry.stack(), palette), 225);
        AstralSprites.end(glow);

        GL11.glDepthMask(true);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_BLEND);

        renderItem(graphics, held.entry, x, y);
        renderCount(graphics, amount, x, y, 0F, true);

        GL11.glPopMatrix();
    }

    void release() {
        // Upstream frees its offscreen opening target here; this port draws the opening without one.
    }

    private void renderContents(GuiGraphics graphics, AstralPalette palette, ItemStack carried, int mouseX, int mouseY) {
        var time = MC.theWorld.getTotalWorldTime() + (double) RenderUtils.getPartialTick(false);

        renderSky(palette, time);

        animations.values().removeIf(animation -> animation.progress(lastFrame) >= 1F);

        hovered = isReady() && !isDragging() ? pick(mouseX, mouseY) : null;

        if (icons.isEmpty() && animations.isEmpty())
            return;

        var focus = carried == null ? hovered : null;
        var stack = isReady() && !isBorder(mouseX, mouseY) ? carried : null;
        var step = 80F / Math.max(6, icons.size());

        GL11.glPushMatrix();
        GL11.glScalef(1F, 1F, 0.25F);

        renderHighlights(palette, time, focus == null ? stack : focus.entry.stack(),
                focus == null ? mouseX : focus.x(), focus == null ? mouseY : focus.y());

        GL11.glTranslatef(0F, 0F, 16F);
        GL11.glScalef(1F, 1F, step / 40F);

        for (var icon : icons) {
            if (icon == held)
                continue;

            renderItem(graphics, icon.entry, icon.x(), icon.y());

            if (icon != hovered)
                renderCount(graphics, icon.entry.amount(), icon.x(), icon.y(), windowLeft, false);

            GL11.glTranslatef(0F, 0F, 40F);
        }

        if (hovered != null)
            renderCount(graphics, hovered.entry.amount(), hovered.x(), hovered.y(), windowLeft, true);

        GL11.glPopMatrix();
    }

    private void renderItem(GuiGraphics graphics, Entry entry, float x, float y) {
        var scale = getItemScale(entry.id());

        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 0F);
        GL11.glScalef(scale, scale, 1F);

        graphics.renderItem(entry.stack(), -8, -8);

        GL11.glPopMatrix();

        GL11.glDisable(GL11.GL_LIGHTING);
    }

    /**
     * Astral space behind the entries: upstream's frustum, drawn through a viewport over the window.
     */
    private void renderSky(AstralPalette palette, double ticks) {
        var focalLength = Math.min(width * 0.75F, height * 1.5F);

        if (focalLength <= 0F)
            return;

        var halfWidth = (width + 2 * INNER_PADDING) / (2F * focalLength);
        var halfHeight = (height + 2 * INNER_PADDING) / (2F * focalLength);
        var scale = new ScaledResolution(MC, MC.displayWidth, MC.displayHeight).getScaleFactor();

        var sceneLeft = left - INNER_PADDING;
        var sceneTop = top - INNER_PADDING;
        var sceneWidth = width + 2 * INNER_PADDING;
        var sceneHeight = height + 2 * INNER_PADDING;

        GL11.glViewport(Math.round(sceneLeft * scale), Math.round(MC.displayHeight - (sceneTop + sceneHeight) * scale),
                Math.max(1, Math.round(sceneWidth * scale)), Math.max(1, Math.round(sceneHeight * scale)));

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glFrustum(-halfWidth, halfWidth, -halfHeight, halfHeight, 1D, 10000D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_FOG);

        try {
            var view = new Matrix4f();
            var time = AstralSpace.getTime();
            var stars = palette.stars();

            AstralDomeRenderer.render(view, time, Vec3.ZERO, 0F, (float) radius, palette);

            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

            StarFieldRenderer.renderSpace(view, RIGHT, new Vector3f(0F, 1F, 0F), time, stars.background(), stars.fog());
            ConstellationRenderer.renderPreview(ticks, stars.constellations(), halfWidth, halfHeight);
        } finally {
            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glPopMatrix();
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();

            GL11.glViewport(0, 0, MC.displayWidth, MC.displayHeight);

            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_CULL_FACE);
            GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glColor4f(1F, 1F, 1F, 1F);
        }
    }

    private static int glowColor(ItemStack stack, AstralPalette palette) {
        return palette == AstralPalette.GOLDEN ? 0xFFB840 : AstralSpaceRenderer.getGlowColor(stack);
    }

    private void renderHighlights(AstralPalette palette, double time, ItemStack focus, float startX, float startY) {
        var links = new ArrayList<ConstellationLine>();

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDepthMask(false);

        var glow = AstralSprites.begin(AstralSprites.STAR_GLOW);

        for (var icon : icons) {
            if (icon == held)
                continue;

            var stack = icon.entry.stack();
            var matches = AstralSatchelItem.isSameItemSameComponents(stack, focus);

            AstralSprites.quad(glow, AstralSprites.IDENTITY, icon.x(), icon.y(), 1F, RIGHT, UP, matches ? 18F : 14F, 0F, glowColor(stack, palette), matches ? 225 : 120);

            if (matches)
                ConstellationLine.addGuiLink(links, startX, startY, icon.x(), icon.y(), icon.x());
        }

        for (var animation : animations.values()) {
            var light = Mth.sin(Mth.PI * animation.progress(lastFrame));

            AstralSprites.quad(glow, AstralSprites.IDENTITY, animation.icon.x(), animation.icon.y(), 1F, RIGHT, UP,
                    14F + 10F * light, 0F, palette.stars().links().primary().getARGB(), (int) (220F * light));
        }

        AstralSprites.end(glow);
        ConstellationRenderer.renderGuiLinks(AstralSprites.IDENTITY, links, time, palette.stars().links());

        if (!animations.isEmpty())
            renderSparks(palette.stars().links().secondary().getARGB());

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glDepthMask(true);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_BLEND);
    }

    private void renderSparks(int color) {
        var sparks = AstralSprites.begin(AstralSprites.SPARK);

        for (var animation : animations.values()) {
            var t = animation.progress(lastFrame);
            var travel = t * (2F - t);
            var x = animation.icon.x();
            var y = animation.icon.y();

            for (var spark : animation.sparks)
                AstralSprites.quad(sparks, AstralSprites.IDENTITY, x + spark.x * travel, y + spark.y * travel, 1F,
                        RIGHT, UP, 8F * (1F - t), 0F, color, (int) (255F * (1F - t)));
        }

        AstralSprites.end(sparks);
    }

    private static void renderCount(GuiGraphics graphics, int amount, float x, float y, float left, boolean hovered) {
        if (amount == 1)
            return;

        var text = AstralTooltip.formatCount(amount, hovered);
        var textWidth = MC.fontRenderer.getStringWidth(text);
        var scale = hovered ? 0.75F : Math.min(0.75F, 22F / textWidth);

        GL11.glPushMatrix();
        GL11.glTranslatef(0F, 0F, 170F);

        AstralTooltip.drawCount(graphics, text, Math.max(left, x + 9 - textWidth * scale), y + 9 - MC.fontRenderer.FONT_HEIGHT * scale, scale, amount == 0 ? 0xFFFF55 : 0xFFFFFF, 1F);

        GL11.glPopMatrix();
    }
}
