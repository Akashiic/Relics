package it.hurts.sskirillss.relics.client.renderer.items;

import it.hurts.sskirillss.relics.client.compat.model.ModelLayers;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.Axis;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.models.items.JellyfishNecklaceArcModel;
import it.hurts.sskirillss.relics.client.models.items.JellyfishNecklaceModel;
import it.hurts.sskirillss.relics.client.renderer.items.base.AbstractNecklaceRenderer;
import it.hurts.sskirillss.relics.items.relics.necklace.JellyfishNecklaceItem;
import it.hurts.sskirillss.relics.utils.FlawlessUtils;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.client.compat.model.EntityModel;
import it.hurts.sskirillss.relics.client.compat.model.LightTexture;
import it.hurts.sskirillss.relics.client.compat.model.MultiBufferSource;
import it.hurts.sskirillss.relics.client.compat.model.RenderType;
import it.hurts.sskirillss.relics.client.compat.model.RenderLayerParent;
import it.hurts.sskirillss.relics.client.compat.model.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import it.hurts.sskirillss.relics.utils.SlotContext;
import it.hurts.sskirillss.relics.client.compat.model.ICurioRenderer;

public class JellyfishNecklaceRenderer extends AbstractNecklaceRenderer<EntityLivingBase, JellyfishNecklaceModel> {
    public JellyfishNecklaceRenderer() {
        super(() -> new JellyfishNecklaceModel(ModelLayers.bake(JellyfishNecklaceModel.LAYER)), new ResourceLocation(Relics.MODID, "textures/items/model/jellyfish_necklace.png"));
    }

    @Override
    public <E extends EntityLivingBase, EM extends EntityModel<E>> void render(ItemStack stack, SlotContext slotContext, PoseStack poseStack, RenderLayerParent parent, MultiBufferSource bufferSource, int light, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        super.render(stack, slotContext, poseStack, parent, bufferSource, light, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);

        if (!(stack != null && stack.getItem() instanceof JellyfishNecklaceItem relic))
            return;

        var entity = slotContext.entity();

        var time = entity.ticksExisted + partialTicks;

        var count = relic.getRings(stack);
        var spinSpeed = 15F;

        for (int i = 0; i < count; i++) {
            var phase = 2D * Math.PI * i / count;

            poseStack.pushPose();

            ICurioRenderer.rotateIfSneaking(poseStack, entity);
            ICurioRenderer.translateIfSneaking(poseStack, entity);

            poseStack.mulPose(Axis.YP.rotationDegrees((float) (time * spinSpeed + phase * 180 / Math.PI)));

            var shakeX = (float) Math.sin(time * 1.5F + phase) * 2.5F;
            var shakeZ = (float) Math.cos(time * 2F + phase) * 2.5F;

            poseStack.mulPose(Axis.XP.rotationDegrees(shakeX));
            poseStack.mulPose(Axis.ZP.rotationDegrees(shakeZ));

            var scale = 1F + (float) Math.sin(time * 0.75F + phase) * 0.075F;

            poseStack.scale(scale, scale, scale);

            new JellyfishNecklaceArcModel<>().renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(FlawlessUtils.getTexture(entity, stack, new ResourceLocation(Relics.MODID, "textures/items/model/jellyfish_necklace_arc_" + ((int) (time % 4) + 1) + ".png")))), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

            poseStack.popPose();
        }
    }

    @Override
    protected float getJellyIntensity() {
        return 0.5F;
    }

    @Override
    protected float getMovementSwingIntensity() {
        return 0.4F;
    }
}