package it.hurts.sskirillss.relics.client.renderer.items;

import it.hurts.sskirillss.relics.client.compat.model.ModelLayers;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.models.items.CutGlassBootModel;
import it.hurts.sskirillss.relics.client.models.items.SpringyBootModel;
import it.hurts.sskirillss.relics.client.renderer.items.base.IRelicRenderer;
import it.hurts.sskirillss.relics.items.relics.feet.CutGlassBootItem;
import it.hurts.sskirillss.relics.items.relics.feet.SpringyBootItem;
import it.hurts.sskirillss.relics.utils.FlawlessUtils;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.client.compat.model.EntityModel;
import it.hurts.sskirillss.relics.client.compat.model.ModelPart;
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

public class CutGlassBootRenderer implements IRelicRenderer {
    private final CutGlassBootModel model;

    public CutGlassBootRenderer() {
        this.model = new CutGlassBootModel(ModelLayers.bake(CutGlassBootModel.LAYER));
    }

    @Override
    public <E extends EntityLivingBase, EM extends EntityModel<E>> void render(ItemStack stack, SlotContext slotContext, PoseStack poseStack, RenderLayerParent parent, MultiBufferSource bufferSource, int light, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        var entity = slotContext.entity();
        var relic = (CutGlassBootItem) stack.getItem();

        this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
        this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        var parts = new ModelPart[]{this.model.leftLeg, this.model.rightLeg};

        for (var part : parts) {
            poseStack.pushPose();

            ICurioRenderer.followBodyRotations(entity, this.model);

            this.model.feetPart.copyFrom(part);

            this.model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityTranslucent(FlawlessUtils.getTexture(entity, stack, new ResourceLocation(Relics.MODID, "textures/items/model/cut_glass_boot.png")))), relic.getRelicData(entity, stack).isVisuallyFlawless() ? LightTexture.FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY);

            poseStack.popPose();
        }
    }
}
