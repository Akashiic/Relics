package it.hurts.sskirillss.relics.client.screen.utils.misc;

import it.hurts.sskirillss.relics.Relics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Gray copies of textures (locked relics and abilities), made once and kept as dynamic textures.
 */
public class GrayscaleTextures {
    private static final Map<ResourceLocation, ResourceLocation> CACHE = new HashMap<>();

    public static ResourceLocation get(ResourceLocation source) {
        return CACHE.computeIfAbsent(source, GrayscaleTextures::generate);
    }

    private static ResourceLocation generate(ResourceLocation source) {
        var minecraft = Minecraft.getMinecraft();

        try (var in = minecraft.getResourceManager().getResource(source).getInputStream()) {
            var image = ImageIO.read(in);

            if (image == null)
                return source;

            for (var y = 0; y < image.getHeight(); y++) {
                for (var x = 0; x < image.getWidth(); x++) {
                    var pixel = image.getRGB(x, y);

                    var alpha = pixel >>> 24;
                    var red = (pixel >> 16) & 0xFF;
                    var green = (pixel >> 8) & 0xFF;
                    var blue = pixel & 0xFF;

                    var gray = (int) (red * 0.299F + green * 0.587F + blue * 0.114F);

                    image.setRGB(x, y, (alpha << 24) | (gray << 16) | (gray << 8) | gray);
                }
            }

            var result = new ResourceLocation(Relics.MODID, "grayscale/" + source.getResourceDomain() + "/" + source.getResourcePath());

            minecraft.getTextureManager().loadTexture(result, new DynamicTexture(image));

            return result;
        } catch (IOException | RuntimeException e) {
            return source;
        }
    }
}
