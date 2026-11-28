package it.hurts.sskirillss.relics.client.renderer.items.base;

import it.hurts.sskirillss.relics.client.compat.model.ModelPart;
import net.minecraft.entity.EntityLivingBase;

public interface INecklaceModel<T extends EntityLivingBase> {
    void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTicks);

    void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch);

    ModelPart getBodyPart();
}