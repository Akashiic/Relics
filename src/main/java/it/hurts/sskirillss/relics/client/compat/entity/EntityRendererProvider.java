package it.hurts.sskirillss.relics.client.compat.entity;

import it.hurts.sskirillss.relics.client.compat.model.ModelLayerLocation;
import it.hurts.sskirillss.relics.client.compat.model.ModelLayers;
import it.hurts.sskirillss.relics.client.compat.model.ModelPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderItem;

/**
 * Modern {@code EntityRendererProvider}: builds an entity renderer from a context giving access to model layers.
 */
@FunctionalInterface
public interface EntityRendererProvider<T extends net.minecraft.entity.Entity> {
    EntityRenderer<T> create(Context context);

    final class Context {
        public static final Context INSTANCE = new Context();

        private Context() {
        }

        public ModelPart bakeLayer(ModelLayerLocation location) {
            return ModelLayers.bake(location);
        }

        public Minecraft getMinecraft() {
            return Minecraft.getMinecraft();
        }

        public RenderItem getItemRenderer() {
            return new RenderItem();
        }
    }
}
