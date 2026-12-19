package it.hurts.sskirillss.relics.client.astral;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.joml.Vector3f;

/**
 * Camera-facing textured quads (stars, sparks); the modelview holds the view and the camera offset.
 */
public class AstralSprites {
    public static final ResourceLocation SPARK = new ResourceLocation(Relics.MODID, "textures/particle/spark.png");

    public static final ResourceLocation[] STARS = {
            new ResourceLocation(Relics.MODID, "textures/sky/star_0.png"),
            new ResourceLocation(Relics.MODID, "textures/sky/star_1.png"),
            new ResourceLocation(Relics.MODID, "textures/sky/star_2.png"),
            new ResourceLocation(Relics.MODID, "textures/sky/star_3.png"),
            new ResourceLocation(Relics.MODID, "textures/sky/star_4.png"),
            new ResourceLocation(Relics.MODID, "textures/sky/star_5.png")
    };

    public static Tessellator begin(ResourceLocation texture) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);

        var tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();

        return tessellator;
    }

    public static void end(Tessellator tessellator) {
        tessellator.draw();
    }

    public static void quad(Tessellator builder, double x, double y, double z, Vector3f right, Vector3f up, float size, float roll, int rgb, int alpha) {
        var cos = Mth.cos(roll) * size;
        var sin = Mth.sin(roll) * size;

        var rx = right.x * cos + up.x * sin;
        var ry = right.y * cos + up.y * sin;
        var rz = right.z * cos + up.z * sin;

        var ux = -right.x * sin + up.x * cos;
        var uy = -right.y * sin + up.y * cos;
        var uz = -right.z * sin + up.z * cos;

        builder.setColorRGBA(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, Mth.clamp(alpha, 0, 255));

        builder.addVertexWithUV(x - rx - ux, y - ry - uy, z - rz - uz, 0D, 1D);
        builder.addVertexWithUV(x + rx - ux, y + ry - uy, z + rz - uz, 1D, 1D);
        builder.addVertexWithUV(x + rx + ux, y + ry + uy, z + rz + uz, 1D, 0D);
        builder.addVertexWithUV(x - rx + ux, y - ry + uy, z - rz + uz, 0D, 0D);
    }

    public static int mix(int from, int to, float amount) {
        var red = (int) Mth.lerp(amount, from >> 16 & 255, to >> 16 & 255);
        var green = (int) Mth.lerp(amount, from >> 8 & 255, to >> 8 & 255);
        var blue = (int) Mth.lerp(amount, from & 255, to & 255);

        return red << 16 | green << 8 | blue;
    }
}
