package it.hurts.sskirillss.relics.client.compat.entity;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/**
 * Modern {@code NoopRenderer}: entities drawn only through particles or trails.
 */
public class NullRenderer<T extends Entity> extends EntityRenderer<T> {
    private static final ResourceLocation NONE = new ResourceLocation("textures/misc/unknown_pack.png");

    public NullRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return NONE;
    }
}
