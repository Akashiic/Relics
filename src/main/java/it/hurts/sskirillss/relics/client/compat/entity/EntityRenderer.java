package it.hurts.sskirillss.relics.client.compat.entity;

import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.model.MultiBufferSource;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Modern {@code EntityRenderer} over a 1.7.10 {@link Render}: {@link #render} gets a pose stack that starts at the
 * entity's feet (camera-relative, like upstream) and a buffer source drawn when it returns.
 */
public abstract class EntityRenderer<T extends Entity> extends Render {
    protected EntityRenderer(EntityRendererProvider.Context context) {
    }

    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
    }

    public abstract ResourceLocation getTextureLocation(T entity);

    @Override
    @SuppressWarnings("unchecked")
    public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
        var buffers = MultiBufferSource.immediate();

        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);

        try {
            render((T) entity, entityYaw, partialTicks, new PoseStack(), buffers, entity.getBrightnessForRender(partialTicks));
        } finally {
            buffers.endBatch();
            GL11.glPopMatrix();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    protected ResourceLocation getEntityTexture(Entity entity) {
        return getTextureLocation((T) entity);
    }
}
