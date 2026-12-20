package it.hurts.sskirillss.relics.client.renderer.sky;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import net.minecraft.util.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Textured sprite batches shared by the sky and the Astral Satchel (upstream's astral_glow shader is plain
 * texture times vertex color, which the fixed-function pipeline already does).
 */
public class AstralSprites {
    public static final ResourceLocation SPARK = new ResourceLocation(Relics.MODID, "textures/particle/spark.png");
    public static final ResourceLocation STAR_GLOW = new ResourceLocation(Relics.MODID, "textures/sky/star_glow.png");

    public static final ResourceLocation[] STARS = {
            new ResourceLocation(Relics.MODID, "textures/sky/star_0.png"),
            new ResourceLocation(Relics.MODID, "textures/sky/star_1.png"),
            new ResourceLocation(Relics.MODID, "textures/sky/star_2.png"),
            new ResourceLocation(Relics.MODID, "textures/sky/star_3.png"),
            new ResourceLocation(Relics.MODID, "textures/sky/star_4.png"),
            new ResourceLocation(Relics.MODID, "textures/sky/star_5.png")
    };

    /** For drawing straight under the current GL matrices (1.7.10 keeps the camera on the fixed-function stack). */
    public static final Matrix4f IDENTITY = new Matrix4f();

    public static SkyBuffer begin(ResourceLocation texture) {
        return SkyBuffer.begin(texture);
    }

    public static void end(SkyBuffer builder) {
        builder.end();
    }

    public static void quad(SkyBuffer builder, Matrix4f matrix, double x, double y, double z, Vector3f right, Vector3f up, float size, float roll, int rgb, int alpha) {
        var cos = Mth.cos(roll) * size;
        var sin = Mth.sin(roll) * size;

        var rx = right.x * cos + up.x * sin;
        var ry = right.y * cos + up.y * sin;
        var rz = right.z * cos + up.z * sin;

        var ux = -right.x * sin + up.x * cos;
        var uy = -right.y * sin + up.y * cos;
        var uz = -right.z * sin + up.z * cos;

        var red = rgb >> 16 & 255;
        var green = rgb >> 8 & 255;
        var blue = rgb & 255;
        var a = Mth.clamp(alpha, 0, 255);

        builder.addVertex(matrix, (float) x - rx - ux, (float) y - ry - uy, (float) z - rz - uz).setUv(0F, 1F).setColor(red, green, blue, a);
        builder.addVertex(matrix, (float) x + rx - ux, (float) y + ry - uy, (float) z + rz - uz).setUv(1F, 1F).setColor(red, green, blue, a);
        builder.addVertex(matrix, (float) x + rx + ux, (float) y + ry + uy, (float) z + rz + uz).setUv(1F, 0F).setColor(red, green, blue, a);
        builder.addVertex(matrix, (float) x - rx + ux, (float) y - ry + uy, (float) z - rz + uz).setUv(0F, 0F).setColor(red, green, blue, a);
    }

    public static int mix(int from, int to, float amount) {
        var red = (int) Mth.lerp(amount, from >> 16 & 255, to >> 16 & 255);
        var green = (int) Mth.lerp(amount, from >> 8 & 255, to >> 8 & 255);
        var blue = (int) Mth.lerp(amount, from & 255, to & 255);

        return red << 16 | green << 8 | blue;
    }
}
