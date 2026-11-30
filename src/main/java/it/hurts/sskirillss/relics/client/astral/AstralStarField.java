package it.hurts.sskirillss.relics.client.astral;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.shader.GlslProgram;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The astral sky: a nebula dome drawn by a shader around the camera and six layers of far, slowly turning stars.
 */
public class AstralStarField {
    private static final float DOME_RADIUS = 40F;
    private static final float[] LAYER_DISTANCE = {118F, 108F, 98F, 88F, 78F, 68F};

    private static final float[] LAYER_MIN = {0.5F, 0.5F, 0.5F, 0.7F, 0.9F, 0.9F};
    private static final float[] LAYER_MAX = {1.3F, 1.5F, 1.6F, 2.0F, 2.3F, 2.3F};
    private static final int[] LAYER_COUNT = {90, 900, 760, 540, 1240, 90};
    private static final long[] LAYER_SEED = {77221L, 41315L, 35151L, 61354L, 61355L, 61356L};
    private static final float[] LAYER_SPIN = {0.024F, 0.020F, -0.017F, 0.013F, -0.011F, 0.009F};
    private static final float[] LAYER_ALPHA = {0.95F, 1F, 0.9F, 0.78F, 0.42F, 0.42F};

    private static final float[] PRIMARY = {0.78F, 0.70F, 1F};
    private static final float[] SECONDARY = {0.62F, 0.82F, 1F};

    private static final List<List<Star>> LAYERS = new ArrayList<>();

    private static GlslProgram nebula;
    private static boolean nebulaLoaded;

    private record Star(Vector3f position, float size, float angle, float pulseOffset, float pulseSpeed) {
    }

    static {
        for (var layer = 0; layer < LAYER_COUNT.length; layer++) {
            var random = new Random(LAYER_SEED[layer]);
            var stars = new ArrayList<Star>();

            while (stars.size() < LAYER_COUNT[layer]) {
                var direction = new Vector3f(random.nextFloat() * 2F - 1F, random.nextFloat() * 2F - 1F, random.nextFloat() * 2F - 1F);
                var length = direction.lengthSquared();

                if (length >= 1F || length < 0.001F)
                    continue;

                var size = (LAYER_MIN[layer] + random.nextFloat() * (LAYER_MAX[layer] - LAYER_MIN[layer])) * (LAYER_DISTANCE[layer] / 100F);

                stars.add(new Star(direction.normalize().mul(LAYER_DISTANCE[layer]), size, random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI, 0.045F + random.nextFloat() * 0.045F));
            }

            LAYERS.add(stars);
        }
    }

    private static GlslProgram nebula() {
        if (!nebulaLoaded) {
            nebulaLoaded = true;
            nebula = GlslProgram.load(new ResourceLocation(Relics.MODID, "shaders/legacy/position_direction.vsh"), new ResourceLocation(Relics.MODID, "shaders/legacy/astral_nebula.fsh"));
        }

        return nebula;
    }

    /**
     * The nebula, drawn with the view rotation only (the dome follows the camera). Without shaders the cleared
     * deep-violet background stands in for it.
     */
    public static void renderDome(float time, Vec3 camera) {
        var shader = nebula();

        if (shader == null)
            return;

        shader.use();
        shader.set("Time", time);
        shader.set("Offset", (float) camera.x, (float) camera.y, (float) camera.z);

        GL11.glDisable(GL11.GL_TEXTURE_2D);

        var builder = Tessellator.instance;
        var stacks = 14;
        var slices = 28;

        builder.startDrawingQuads();

        for (var i = 0; i < stacks; i++) {
            var lat1 = (float) Math.PI * i / stacks - (float) Math.PI / 2F;
            var lat2 = (float) Math.PI * (i + 1) / stacks - (float) Math.PI / 2F;

            for (var j = 0; j < slices; j++) {
                var lon1 = (float) Math.PI * 2F * j / slices;
                var lon2 = (float) Math.PI * 2F * (j + 1) / slices;

                vertex(builder, lat1, lon1);
                vertex(builder, lat1, lon2);
                vertex(builder, lat2, lon2);
                vertex(builder, lat2, lon1);
            }
        }

        builder.draw();

        GlslProgram.release();

        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    private static void vertex(Tessellator builder, float latitude, float longitude) {
        builder.addVertex(Mth.cos(latitude) * Mth.cos(longitude) * DOME_RADIUS, Mth.sin(latitude) * DOME_RADIUS, Mth.cos(latitude) * Mth.sin(longitude) * DOME_RADIUS);
    }

    public static void renderStars(Vector3f right, Vector3f up, float time) {
        for (var layer = 0; layer < LAYERS.size(); layer++) {
            var builder = AstralSprites.begin(AstralSprites.STARS[layer]);
            var tint = layer % 2 == 0 ? SECONDARY : PRIMARY;

            for (var star : LAYERS.get(layer)) {
                var pulse = 0.5F + 0.5F * Mth.sin(time * 20F * star.pulseSpeed() + star.pulseOffset());
                var alphaPulse = 0.78F + 0.22F * Mth.sin(time * 20F * star.pulseSpeed() * 1.17F + star.pulseOffset() + 1.4F);
                var red = Mth.clamp(Mth.lerp(pulse, 1F, tint[0]) * 1.25F, 0F, 1F);
                var green = Mth.clamp(Mth.lerp(pulse, 1F, tint[1]) * 1.25F, 0F, 1F);
                var blue = Mth.clamp(Mth.lerp(pulse, 1F, tint[2]) * 1.25F, 0F, 1F);
                var fog = Mth.clamp((LAYER_DISTANCE[layer] - 68F) / 50F, 0F, 1F) * 0.55F;
                var color = AstralSprites.mix((int) (red * 255F) << 16 | (int) (green * 255F) << 8 | (int) (blue * 255F), 0x4A2C9A, fog);
                var alpha = (int) (255F * Mth.clamp(LAYER_ALPHA[layer] * alphaPulse * (1F - fog * 0.45F), 0F, 1F));

                AstralSprites.quad(builder, star.position().x, star.position().y, star.position().z, right, up, star.size(), star.angle() + time * 20F * LAYER_SPIN[layer], color, alpha);
            }

            AstralSprites.end(builder);
        }
    }
}
