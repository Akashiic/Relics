package it.hurts.sskirillss.relics.client.renderer.items;

import it.hurts.sskirillss.relics.client.compat.model.ModelLayers;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.models.items.KineticBeltModel;
import it.hurts.sskirillss.relics.client.models.items.KineticBeltWingsModel;
import it.hurts.sskirillss.relics.client.renderer.items.base.IRelicRenderer;
import it.hurts.sskirillss.relics.items.relics.belt.KineticBeltItem;
import it.hurts.sskirillss.relics.utils.FlawlessUtils;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.client.compat.model.EntityModel;
import it.hurts.sskirillss.relics.client.compat.model.LightTexture;
import it.hurts.sskirillss.relics.client.compat.model.MultiBufferSource;
import it.hurts.sskirillss.relics.client.compat.model.RenderType;
import it.hurts.sskirillss.relics.client.compat.model.RenderLayerParent;
import it.hurts.sskirillss.relics.client.compat.model.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import it.hurts.sskirillss.relics.utils.SlotContext;
import it.hurts.sskirillss.relics.client.compat.model.ICurioRenderer;

import java.awt.*;

public class KineticBeltRenderer implements IRelicRenderer {
    private final KineticBeltModel model;

    public KineticBeltRenderer() {
        this.model = new KineticBeltModel(ModelLayers.bake(KineticBeltModel.LAYER));
    }

    @Override
    public <E extends EntityLivingBase, EM extends EntityModel<E>> void render(ItemStack stack, SlotContext slotContext, PoseStack poseStack, RenderLayerParent parent, MultiBufferSource bufferSource, int light, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        var entity = slotContext.entity();
        var relic = (KineticBeltItem) stack.getItem();

        poseStack.pushPose();

        this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
        this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        ICurioRenderer.followBodyRotations(entity, this.model);

        if (relic.getRelicData(entity, stack).isVisuallyFlawless())
            this.model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutout(new ResourceLocation(Relics.MODID, "textures/items/model/kinetic_belt_flawless.png"))), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        else {
            this.model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutout(new ResourceLocation(Relics.MODID, "textures/items/model/kinetic_belt.png"))), light, OverlayTexture.NO_OVERLAY);
            this.model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutout(new ResourceLocation(Relics.MODID, "textures/items/model/kinetic_belt_glow.png"))), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }

        if (relic.isActive(stack)) {
            var time = entity.ticksExisted + partialTicks;

            var shakeX = Mth.sin(time * 3F) * 0.01F;
            var shakeY = Mth.sin(time * 2F) * 0.025F;
            var shakeZ = Mth.cos(time * 3F) * 0.01F;

            poseStack.translate(shakeX, shakeY, shakeZ);

            new KineticBeltWingsModel<>().renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityTranslucentCull(FlawlessUtils.getTexture(entity, stack, new ResourceLocation(Relics.MODID, "textures/items/model/kinetic_belt_wings.png")))), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, new Color(1F, 1F, 1F, 0.9F + Mth.sin(time * 2F) * 0.1F).getRGB());
        }

        poseStack.popPose();
    }
}
