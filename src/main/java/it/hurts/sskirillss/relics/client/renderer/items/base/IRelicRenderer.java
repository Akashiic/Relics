package it.hurts.sskirillss.relics.client.renderer.items.base;

import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.model.EntityModel;
import it.hurts.sskirillss.relics.client.compat.model.MultiBufferSource;
import it.hurts.sskirillss.relics.client.compat.model.RenderLayerParent;
import it.hurts.sskirillss.relics.utils.SlotContext;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

/**
 * Draws a worn relic on its wearer. The pose stack starts in the wearer's model space (pixels / 16, Y down).
 */
public interface IRelicRenderer {
    <T extends EntityLivingBase, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slotContext, PoseStack poseStack, RenderLayerParent renderLayerParent, MultiBufferSource renderTypeBuffer,
                int light, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch);
}
