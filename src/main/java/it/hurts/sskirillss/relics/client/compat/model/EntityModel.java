package it.hurts.sskirillss.relics.client.compat.model;

import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.VertexConsumer;
import net.minecraft.entity.Entity;

/**
 * Modern {@code EntityModel}: animated from the entity, drawn into a {@link VertexConsumer}.
 */
public abstract class EntityModel<T extends Entity> {
    public float attackTime;
    public boolean riding;
    public boolean young;

    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
    }

    public abstract void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch);

    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        renderToBuffer(poseStack, consumer, light, overlay, -1);
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha) {
        renderToBuffer(poseStack, consumer, light, overlay, (int) (alpha * 255F) << 24 | (int) (red * 255F) << 16 | (int) (green * 255F) << 8 | (int) (blue * 255F));
    }

    public abstract void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color);

    public void copyPropertiesTo(EntityModel<T> other) {
        other.attackTime = attackTime;
        other.riding = riding;
        other.young = young;
    }
}
