package it.hurts.sskirillss.relics.client.tooltip;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.tooltip.TooltipImages;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import org.lwjgl.opengl.GL11;

import java.util.List;

/**
 * The Cut Glass Boot's flask (upstream's {@code ClientCutGlassBootTooltip}): the stored fluids side by side, each as
 * wide as its share of the capacity, drawn with the fluid's animated still texture and tint under the flask overlay.
 */
public final class FluidFlaskImage implements TooltipImages.Image {
    private static final ResourceLocation OVERLAY = new ResourceLocation(Relics.MODID, "textures/gui/tooltip/cut_glass_boot/flask.png");

    private static final int OVERLAY_WIDTH = 168;
    private static final int OVERLAY_HEIGHT = 20;
    private static final int INNER_X = 4;
    private static final int INNER_Y = 2;
    private static final int INNER_WIDTH = 160;
    private static final int INNER_HEIGHT = 16;
    /** A fluid sprite's size in GUI pixels. */
    private static final int SPRITE = 16;

    /** A stored fluid and its amount, in the boot's order. */
    public record Entry(Fluid fluid, int amount) {
    }

    private final List<Entry> entries;
    private final int capacity;

    public FluidFlaskImage(List<Entry> entries, int capacity) {
        this.entries = entries;
        this.capacity = Math.max(1, capacity);
    }

    @Override
    public int width() {
        return OVERLAY_WIDTH;
    }

    @Override
    public int height() {
        return OVERLAY_HEIGHT + 2;
    }

    @Override
    public void draw(int x, int y) {
        var total = 0;

        for (var entry : entries)
            total += entry.amount();

        var filled = Math.min(INNER_WIDTH, Math.round(INNER_WIDTH * (total / (float) capacity)));
        var used = 0;
        var MC = Minecraft.getMinecraft();

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);

        MC.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);

        for (var i = 0; i < entries.size() && used < filled; i++) {
            var entry = entries.get(i);
            var icon = entry.fluid().getStillIcon();

            if (icon == null)
                continue;

            var width = total == 0 ? 0 : Math.round(filled * (entry.amount() / (float) total));

            // The last one takes what rounding left.
            if (i == entries.size() - 1)
                width = Math.max(0, filled - used);

            width = Math.min(width, filled - used);

            if (width <= 0)
                continue;

            var color = entry.fluid().getColor();

            GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1F);

            tile(icon, x + INNER_X + used, y + INNER_Y, width, INNER_HEIGHT);

            used += width;
        }

        GL11.glColor4f(1F, 1F, 1F, 1F);

        MC.getTextureManager().bindTexture(OVERLAY);
        Gui.func_146110_a(x, y, 0F, 0F, OVERLAY_WIDTH, OVERLAY_HEIGHT, OVERLAY_WIDTH, OVERLAY_HEIGHT);
    }

    /** Fills the area with the sprite repeated from its top left corner, cutting the last ones. */
    private static void tile(net.minecraft.util.IIcon icon, int x, int y, int width, int height) {
        var tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();

        for (var dx = 0; dx < width; dx += SPRITE) {
            for (var dy = 0; dy < height; dy += SPRITE) {
                var w = Math.min(SPRITE, width - dx);
                var h = Math.min(SPRITE, height - dy);
                var u0 = icon.getMinU();
                var v0 = icon.getMinV();
                var u1 = icon.getInterpolatedU(w);
                var v1 = icon.getInterpolatedV(h);

                tessellator.addVertexWithUV(x + dx, y + dy + h, 0D, u0, v1);
                tessellator.addVertexWithUV(x + dx + w, y + dy + h, 0D, u1, v1);
                tessellator.addVertexWithUV(x + dx + w, y + dy, 0D, u1, v0);
                tessellator.addVertexWithUV(x + dx, y + dy, 0D, u0, v0);
            }
        }

        tessellator.draw();
    }
}
