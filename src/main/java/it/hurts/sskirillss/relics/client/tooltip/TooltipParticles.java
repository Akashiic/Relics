package it.hurts.sskirillss.relics.client.tooltip;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

/**
 * Pixels drifting off a relic tooltip's top and bottom edges, colored like the frame where they leave it
 * (upstream's {@code TooltipParticles}).
 */
public final class TooltipParticles {
    private static class Particle {
        private float offset;
        private float distance;
        private float phase;
        private float direction;
        private float red;
        private float green;
        private float blue;
        private long spawnTime;
        private long lifetime;
    }

    private static final ResourceLocation PIXEL = new ResourceLocation(Relics.MODID, "textures/gui/description/general/particles/pixel.png");

    private static final Map<ResourceLocation, Optional<BufferedImage>> FRAMES = new HashMap<>();
    private static final Map<ResourceLocation, Integer> FRAME_TEXTURES = new HashMap<>();
    /** One emitter per frame texture (upstream 0.12.14), dropped once its tooltip is gone for 250 ms. */
    private static final Map<ResourceLocation, Emitter> EMITTERS = new HashMap<>();
    private static final Random RANDOM = new Random();

    private static final long SPAWN_INTERVAL = 80L;
    private static final long RESET_DELAY = 250L;
    private static final long LIFETIME = 2200L;
    private static final long LIFETIME_RANGE = 1400L;

    private static final float SPAWN_DENSITY = 1F / 175F;
    private static final float TRIANGLE_HEIGHT = 56F;
    private static final float EDGE_HEIGHT = 0.3F;
    /** Modern {@code TooltipRenderUtil.PADDING_TOP} and {@code PADDING_BOTTOM - 1}. */
    private static final int TOP_EDGE_OFFSET = 3;
    private static final int BOTTOM_EDGE_OFFSET = 2;
    private static final float DISTANCE_MIN = 0.6F;
    private static final float DRIFT = 1.5F;
    private static final float DRIFT_SPEED = 2F;
    private static final float FADE_IN = 0.15F;
    private static final float FADE_OUT_START = 0.35F;
    /** Upstream divides the tooltip's alpha by its default, 191/255; 1.7.10 tooltips do not fade, so it is 1. */
    private static final float ALPHA = 255F / 191F;

    private static final class Emitter {
        private final List<Particle> particles = new ArrayList<>();

        private long lastSpawn;
        private long lastRender;
    }

    private TooltipParticles() {
    }

    public static void render(ItemStack stack, ResourceLocation frame, int frameOffset, int x, int y, int width, int height, int topColor, int bottomColor) {
        var now = Minecraft.getSystemTime();
        var image = FRAMES.computeIfAbsent(frame, TooltipParticles::loadFrame).orElse(null);

        EMITTERS.values().removeIf(emitter -> now - emitter.lastRender > RESET_DELAY);

        var emitter = EMITTERS.computeIfAbsent(frame, key -> new Emitter());
        var particles = emitter.particles;

        if (emitter.lastRender == 0L) {
            emitter.lastSpawn = now;

            for (var cycle = 0; cycle < (LIFETIME + LIFETIME_RANGE / 2) / SPAWN_INTERVAL; cycle++) {
                var count = getSpawnCount(width);

                for (var i = 0; i < count; i++) {
                    prewarm(particles, now, -1F, image, frameOffset, topColor, width);
                    prewarm(particles, now, 1F, image, frameOffset, bottomColor, width);
                }
            }
        }

        emitter.lastRender = now;

        if (now - emitter.lastSpawn >= SPAWN_INTERVAL) {
            emitter.lastSpawn = now;

            var count = getSpawnCount(width);

            for (var i = 0; i < count; i++) {
                particles.add(create(now, -1F, image, frameOffset, topColor, width));
                particles.add(create(now, 1F, image, frameOffset, bottomColor, width));
            }
        }

        particles.removeIf(particle -> now - particle.spawnTime >= particle.lifetime);

        Minecraft.getMinecraft().getTextureManager().bindTexture(PIXEL);

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_ALPHA_TEST);

        var tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();

        for (var particle : particles) {
            var age = now - particle.spawnTime;
            var progress = age / (float) particle.lifetime;

            var fadeOut = Mth.clamp((progress - FADE_OUT_START) / (1F - FADE_OUT_START), 0F, 1F);
            var fadeIn = Math.min(progress / FADE_IN, 1F);
            var visibility = fadeIn * (1F - fadeOut * fadeOut * (3F - 2F * fadeOut));

            var posX = x + (int) (width * particle.offset) + Mth.sin(particle.phase + age / 1000F * DRIFT_SPEED) * DRIFT * fadeIn;
            var posY = (particle.direction < 0F ? y - TOP_EDGE_OFFSET : y + height + BOTTOM_EDGE_OFFSET) + particle.direction * particle.distance * progress;

            tessellator.setColorRGBA_F(particle.red, particle.green, particle.blue, Math.min(1F, ALPHA * visibility));
            tessellator.addVertexWithUV(posX, posY + 1, 0D, 0D, 1D);
            tessellator.addVertexWithUV(posX + 1, posY + 1, 0D, 1D, 1D);
            tessellator.addVertexWithUV(posX + 1, posY, 0D, 1D, 0D);
            tessellator.addVertexWithUV(posX, posY, 0D, 0D, 0D);
        }

        tessellator.draw();

        GL11.glEnable(GL11.GL_ALPHA_TEST);
    }

    /**
     * The frame image's size, read from the file (asking OpenGL for the bound texture's size gave wrong values in
     * TEOF); {0, 0} when it cannot be read.
     */
    static int[] frameSize(ResourceLocation frame) {
        var image = FRAMES.computeIfAbsent(frame, TooltipParticles::loadFrame).orElse(null);

        return image == null ? new int[]{0, 0} : new int[]{image.getWidth(), image.getHeight()};
    }

    static void clearFrameCache() {
        EMITTERS.clear();
        FRAMES.clear();

        for (var id : FRAME_TEXTURES.values())
            if (id > 0)
                GL11.glDeleteTextures(id);

        FRAME_TEXTURES.clear();
    }

    /**
     * Binds the frame image as a texture of its own, uploaded straight from the file at full resolution with
     * nearest filtering. Through the texture manager it came out at a quarter of its resolution in TEOF (a mod
     * scales big textures down), so the frame looked blurred; false when the image cannot be read.
     */
    static boolean bindFrame(ResourceLocation frame) {
        var id = FRAME_TEXTURES.computeIfAbsent(frame, TooltipParticles::uploadFrame);

        if (id <= 0)
            return false;

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);

        return true;
    }

    private static int uploadFrame(ResourceLocation frame) {
        var image = FRAMES.computeIfAbsent(frame, TooltipParticles::loadFrame).orElse(null);

        if (image == null)
            return 0;

        var width = image.getWidth();
        var height = image.getHeight();
        var pixels = image.getRGB(0, 0, width, height, null, 0, width);
        var buffer = org.lwjgl.BufferUtils.createByteBuffer(width * height * 4);

        for (var pixel : pixels)
            buffer.put((byte) (pixel >> 16)).put((byte) (pixel >> 8)).put((byte) pixel).put((byte) (pixel >>> 24));

        buffer.flip();

        var id = GL11.glGenTextures();

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 4);
        GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS, 0);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, width, height, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);

        return id;
    }

    private static int getSpawnCount(int width) {
        var expected = width * SPAWN_DENSITY;

        return (int) expected + (RANDOM.nextFloat() < expected - (int) expected ? 1 : 0);
    }

    private static void prewarm(List<Particle> particles, long now, float direction, BufferedImage image, int frameOffset, int borderColor, int width) {
        var particle = create(now, direction, image, frameOffset, borderColor, width);

        particle.spawnTime = now - (long) (RANDOM.nextFloat() * particle.lifetime);

        particles.add(particle);
    }

    private static Particle create(long now, float direction, BufferedImage image, int frameOffset, int borderColor, int width) {
        var particle = new Particle();

        var offset = RANDOM.nextFloat();
        var center = 1F - Math.abs(2F * offset - 1F);

        particle.offset = offset;
        particle.distance = TRIANGLE_HEIGHT * (EDGE_HEIGHT + (1F - EDGE_HEIGHT) * center) * (DISTANCE_MIN + RANDOM.nextFloat() * (1F - DISTANCE_MIN));
        particle.phase = RANDOM.nextFloat() * Mth.TWO_PI;
        particle.direction = direction;
        particle.spawnTime = now;
        particle.lifetime = LIFETIME + (long) (RANDOM.nextFloat() * LIFETIME_RANGE);

        var color = sampleFrame(image, frameOffset, width, (int) (width * offset), direction < 0F, borderColor);

        // Upstream 0.12.14: brightened to full so dark frame pixels still read as their hue.
        var red = color >> 16 & 255;
        var green = color >> 8 & 255;
        var blue = color & 255;
        var peak = Math.max(1F, Math.max(red, Math.max(green, blue)));

        particle.red = red / peak;
        particle.green = green / peak;
        particle.blue = blue / peak;

        return particle;
    }

    private static int sampleFrame(BufferedImage image, int frameOffset, int width, int column, boolean top, int color) {
        if (image == null || image.getWidth() < RelicTooltips.PATTERN_WIDTH || frameOffset + RelicTooltips.PATTERN_HEIGHT > image.getHeight())
            return color;

        var cornerRow = top
                ? RelicTooltips.CORNER_HEIGHT / 2 + RelicTooltips.CORNER_MARGIN - TOP_EDGE_OFFSET
                : RelicTooltips.PATTERN_HEIGHT - RelicTooltips.CORNER_HEIGHT / 2 - RelicTooltips.CORNER_MARGIN + BOTTOM_EDGE_OFFSET;
        var left = column + RelicTooltips.CORNER_WIDTH / 2 + RelicTooltips.CORNER_MARGIN;
        var right = column - width + RelicTooltips.CORNER_WIDTH / 2 - RelicTooltips.CORNER_MARGIN;
        var middle = column - (width - RelicTooltips.MIDDLE_WIDTH) / 2;

        if (left < RelicTooltips.CORNER_WIDTH)
            color = samplePixel(image, left, frameOffset + cornerRow, color);

        if (right >= 0)
            color = samplePixel(image, RelicTooltips.PATTERN_WIDTH - RelicTooltips.CORNER_WIDTH + right, frameOffset + cornerRow, color);

        if (middle >= 0 && middle < RelicTooltips.MIDDLE_WIDTH) {
            var middleRow = top ? RelicTooltips.MIDDLE_HEIGHT - 1 - TOP_EDGE_OFFSET : RelicTooltips.MIDDLE_HEIGHT + 1 + BOTTOM_EDGE_OFFSET;

            color = samplePixel(image, RelicTooltips.CORNER_WIDTH + middle, frameOffset + middleRow, color);
        }

        return color;
    }

    private static int samplePixel(BufferedImage image, int column, int row, int color) {
        if (column < 0 || row < 0 || column >= image.getWidth() || row >= image.getHeight())
            return color;

        var pixel = image.getRGB(column, row);
        var alpha = (pixel >>> 24) / 255F;

        var red = (int) Mth.lerp(alpha, color >> 16 & 255, pixel >> 16 & 255);
        var green = (int) Mth.lerp(alpha, color >> 8 & 255, pixel >> 8 & 255);
        var blue = (int) Mth.lerp(alpha, color & 255, pixel & 255);

        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    private static Optional<BufferedImage> loadFrame(ResourceLocation frame) {
        try (var stream = Minecraft.getMinecraft().getResourceManager().getResource(frame).getInputStream()) {
            return Optional.ofNullable(ImageIO.read(stream));
        } catch (Exception exception) {
            return Optional.empty();
        }
    }
}
