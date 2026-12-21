package it.hurts.sskirillss.relics.client.renderer.items;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.style.base.RelicStyle;
import it.hurts.sskirillss.relics.init.RelicsRelicStyles;
import it.hurts.sskirillss.relics.octolib.util.OctoColor;
import it.hurts.sskirillss.relics.client.shader.GlslProgram;
import it.hurts.sskirillss.relics.utils.RenderUtils;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The glow behind a relic in an inventory slot (upstream 0.12.14 {@code RelicAuraRenderer}, drawn from
 * {@code GuiGraphicsMixin#renderItem}). Every relic gets a soft halo in the accent colors of its icon (or its style's
 * aura colors); a visually flawless relic gets the style's flawless colors plus eight turning rays.
 * <p>
 * 1.7.10: drawn from {@code RenderItemRelicMixin} just behind the icon, with a {@code #version 130} copy of upstream's
 * shader in {@code shaders/legacy/relic_aura.*}. Without that shader no aura is drawn. The shader uses no texture and
 * no {@code gl_VertexID}: the star glow is written into it and the layers ride on the texture coordinates, so the aura
 * looks the same whatever texture or vertex batching the item renderer (or Angelica) left behind.
 */
@EventBusSubscriber(side = Side.CLIENT)
public class RelicAuraRenderer {
    private static final RelicStyle DEFAULT_STYLE = new RelicStyle();

    private static final Map<TextureAtlasSprite, List<OctoColor>> SPRITE_COLORS = new HashMap<>();

    private static final int HUE_SECTORS = 12;
    private static final int MAX_ACCENTS = 3;

    private static GlslProgram shader;
    private static boolean shaderLoaded;

    private static GlslProgram shader() {
        if (!shaderLoaded) {
            shaderLoaded = true;
            shader = GlslProgram.load(new ResourceLocation(Relics.MODID, "shaders/legacy/relic_aura.vsh"), new ResourceLocation(Relics.MODID, "shaders/legacy/relic_aura.fsh"));
        }

        return shader;
    }

    /**
     * Restitched atlases get new sprites.
     */
    @SubscribeEvent
    public static void onTextureStitch(TextureStitchEvent.Pre event) {
        SPRITE_COLORS.clear();
    }

    /**
     * Draws the aura centered on a 16x16 slot at {@code x, y}, at depth {@code z} (just behind the icon).
     */
    public static void render(ItemStack stack, int x, int y, float z) {
        var player = Minecraft.getMinecraft().thePlayer;

        if (player == null || stack == null || !(stack.getItem() instanceof IRelicItem relic))
            return;

        var program = shader();

        if (program == null)
            return;

        var flawless = relic.getRelicData(player, stack).isVisuallyFlawless();
        var style = RelicsRelicStyles.getStyle(stack.getItem()).orElse(DEFAULT_STYLE);
        var colors = flawless ? style.getFlawlessAuraColors(player, stack) : style.getAuraColors(player, stack);

        if (!flawless && colors == null)
            colors = stack.getIconIndex() instanceof TextureAtlasSprite sprite ? SPRITE_COLORS.computeIfAbsent(sprite, RelicAuraRenderer::extractAccents) : List.of();

        if (colors == null || colors.isEmpty())
            return;

        OctoColor start = null;
        OctoColor end = null;

        if (flawless) {
            start = style.getFlawlessStartColor(player, stack);
            end = style.getFlawlessEndColor(player, stack);

            if (start == null || end == null)
                return;
        }

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT);

        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_ALPHA_TEST);

        program.use();
        program.set("Time", (player.ticksExisted + RenderUtils.getPartialTick(false)) / 20F);
        program.set("Phase", Item.getIdFromItem(stack.getItem()) * 2.4F);
        program.set("Flawless", flawless ? 1 : 0);

        if (flawless) {
            program.set4("StartColor", start.r(), start.g(), start.b(), start.a());
            program.set4("EndColor", end.r(), end.g(), end.b(), end.a());
        }

        var cx = x + 8D;
        var cy = y + 8D;
        var tessellator = Tessellator.instance;

        // The shader reads the layer and the layer count from the texture coordinates: (2 * layer + u, 2 * count + v).
        var count = 2D * colors.size();

        tessellator.startDrawingQuads();

        for (var layer = 0; layer < colors.size(); layer++) {
            var argb = colors.get(layer).getARGB();
            var index = 2D * layer;

            tessellator.setColorRGBA(argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >>> 24);
            tessellator.addVertexWithUV(cx - 16D, cy - 16D, z, index, count);
            tessellator.addVertexWithUV(cx - 16D, cy + 16D, z, index, count + 1D);
            tessellator.addVertexWithUV(cx + 16D, cy + 16D, z, index + 1D, count + 1D);
            tessellator.addVertexWithUV(cx + 16D, cy - 16D, z, index + 1D, count);
        }

        tessellator.draw();

        GlslProgram.release();
        GL11.glPopAttrib();
        GL11.glDepthMask(true);
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    private static List<OctoColor> extractAccents(TextureAtlasSprite sprite) {
        if (sprite.getFrameCount() <= 0)
            return List.of();

        var pixels = sprite.getFrameTextureData(0)[0];
        var width = sprite.getIconWidth();
        var height = sprite.getIconHeight();
        var accents = new Accent[HUE_SECTORS];
        var hsb = new float[3];
        var total = 0D;
        var count = 0;

        for (var y = 0; y < height; y++) {
            for (var x = 0; x < width; x++) {
                var index = y * width + x;

                if (index >= pixels.length)
                    continue;

                // 1.7.10 sprite frames are ARGB.
                var pixel = pixels[index];
                var alpha = pixel >>> 24;

                if (alpha == 0)
                    continue;

                Color.RGBtoHSB(pixel >> 16 & 255, pixel >> 8 & 255, pixel & 255, hsb);

                var score = alpha * hsb[1] * hsb[2] * hsb[2];
                var sector = Math.round(hsb[0] * HUE_SECTORS) % HUE_SECTORS;

                if (accents[sector] == null || score > accents[sector].score())
                    accents[sector] = new Accent(new OctoColor(0xFF000000 | Color.HSBtoRGB(hsb[0], hsb[1], 1F)), score);

                total += score;
                count++;
            }
        }

        if (count == 0)
            return List.of();

        var average = total / count;

        return Arrays.stream(accents)
                .filter(accent -> accent != null && accent.score() >= average)
                .sorted(Comparator.comparingDouble(Accent::score).reversed())
                .limit(MAX_ACCENTS)
                .map(Accent::color)
                .toList();
    }

    private record Accent(OctoColor color, float score) {
    }
}
