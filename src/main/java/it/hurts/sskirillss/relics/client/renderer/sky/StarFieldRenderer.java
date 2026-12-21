package it.hurts.sskirillss.relics.client.renderer.sky;

import it.hurts.sskirillss.relics.octolib.util.OctoColor;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;



/**
 * Upstream 0.12.14's star field, shared by the Midnight Mantle sky (stars on the sky sphere) and the Astral Satchel
 * (billboarded stars at depth, fogged by distance). 1.7.10: {@link SkyBuffer} batches, GL blend calls.
 */
public class StarFieldRenderer {
    static final float SKY_RADIUS = 100F;

    private static List<Layer> skyLayers;
    private static List<Layer> spaceLayers;

    private record Layer(List<SkyStar> stars, float spin, float alpha, float glow, float fog) {
    }

    /**
     * The sky's rotation for the time of day ({@code World#getCelestialAngle}), on top of {@code view}.
     */
    public static Matrix4f skyMatrix(Matrix4f view, float timeOfDay) {
        return new Matrix4f(view).rotateY(-90F * Mth.DEG_TO_RAD).rotateX(timeOfDay * 360F * Mth.DEG_TO_RAD);
    }

    private static List<Layer> createLayers(boolean space) {
        return List.of(
                createLayer(space, 118F, 1.05F, 2.3F, 90, 77221L, -0.004F, 0.95F, 0.44F),
                createLayer(space, 108F, 0.5F, 1.5F, 900, 41315L, 0.020F, 1F, 0F),
                createLayer(space, 98F, 0.5F, 1.6F, 760, 35151L, -0.017F, 0.90F, 0F),
                createLayer(space, 88F, 0.7F, 2F, 540, 61354L, 0.013F, space ? 0.95F : 0.78F, 0F),
                createLayer(space, 78F, 0.9F, 2.3F, 1240, 61355L, -0.011F, 0.42F, 0F),
                createLayer(space, 68F, 1.1F, 3.05F, 90, 61356L, 0.0045F, 0.85F, 0.82F)
        );
    }

    private static Layer createLayer(boolean space, float distance, float minSize, float maxSize, int count, long seed, float spin, float alpha, float glow) {
        var random = new Random(seed);
        var stars = new ArrayList<SkyStar>();
        var radius = space ? distance : SKY_RADIUS;
        var fog = space ? (distance - 68F) / 50F * 0.55F : 0F;

        for (var i = 0; i < count; i++) {
            var position = new Vector3f();

            do {
                position.set(random.nextFloat() * 2F - 1F, random.nextFloat() * 2F - 1F, random.nextFloat() * 2F - 1F);
            } while (space && !isStarDirection(position));

            var size = Mth.lerp(random.nextFloat(), minSize, maxSize) * (radius / SKY_RADIUS);

            if (!space && !isStarDirection(position))
                continue;

            position.normalize(radius);

            stars.add(SkyStar.create(position, size, random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI, 0.045F + random.nextFloat() * 0.045F));
        }

        return new Layer(stars, spin, alpha, glow, fog);
    }

    private static boolean isStarDirection(Vector3f position) {
        var lengthSquared = position.lengthSquared();

        return lengthSquared > 0.001F && lengthSquared < 1F;
    }

    public static void renderSky(Matrix4f matrix, double ticks, StarColors colors, float alpha) {
        if (skyLayers == null)
            skyLayers = createLayers(false);

        render(skyLayers, matrix, ticks, colors, alpha, 0, null, null);
    }

    public static void renderSpace(Matrix4f matrix, Vector3f right, Vector3f up, float seconds, StarColors colors, OctoColor fog) {
        if (spaceLayers == null)
            spaceLayers = createLayers(true);

        render(spaceLayers, matrix, seconds * 20D, colors, 1F, fog.getARGB(), right, up);
    }

    private static void render(List<Layer> layers, Matrix4f matrix, double ticks, StarColors colors, float alpha, int fogColor, Vector3f right, Vector3f up) {
        var billboard = right != null;

        for (var i = 0; i < layers.size(); i++) {
            var layer = layers.get(i);
            var tone = i % 2 == 0 ? colors.secondary() : colors.primary();
            var spin = ticks * layer.spin();
            var luminous = layer.glow() > 0F;

            if (luminous) {
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

                var halo = AstralSprites.begin(AstralSprites.STAR_GLOW);
                var glowColor = tone.getARGB();
                var glowAlpha = (int) (255F * alpha * layer.glow());

                for (var star : layer.stars()) {
                    var flash = star.flare(ticks);
                    var size = star.size(flash);

                    drawStar(halo, matrix, star, right, up, size * 2F, spin, glowColor, glowAlpha);
                }

                AstralSprites.end(halo);
            }

            var buffer = AstralSprites.begin(AstralSprites.STARS[i]);
            var opacity = layer.alpha() * (1F - layer.fog() * 0.45F);

            for (var star : layer.stars()) {
                var flash = luminous ? star.flare(ticks) : 0F;
                var size = star.size(flash);
                var brightness = Mth.lerp(flash, opacity * star.alphaPulse(ticks), 1F);
                var color = star.color(ticks, tone);

                if (layer.fog() > 0F)
                    color = AstralSprites.mix(color, fogColor, layer.fog());

                drawStar(buffer, matrix, star, right, up, size, spin, color, (int) (255F * alpha * brightness));
            }

            AstralSprites.end(buffer);

            if (luminous && billboard)
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            else if (luminous)
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        }
    }

    private static void drawStar(SkyBuffer buffer, Matrix4f matrix, SkyStar star, Vector3f right, Vector3f up, float size, double spin, int color, int alpha) {
        if (right == null)
            star.quad(buffer, matrix, size, star.angle() + spin, 0F, color, alpha);
        else {
            var position = star.position();

            AstralSprites.quad(buffer, matrix, position.x, position.y, position.z, right, up, size, star.angle() + (float) spin, color, alpha);
        }
    }
}
