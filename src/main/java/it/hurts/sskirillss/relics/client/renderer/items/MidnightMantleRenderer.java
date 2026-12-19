package it.hurts.sskirillss.relics.client.renderer.items;

import it.hurts.sskirillss.relics.client.compat.model.ModelLayers;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.Axis;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.models.items.MidnightMantleFullMoonModel;
import it.hurts.sskirillss.relics.client.models.items.MidnightMantleModel;
import it.hurts.sskirillss.relics.client.models.items.MidnightMantleNewMoonModel;
import it.hurts.sskirillss.relics.client.renderer.items.base.IRelicRenderer;
import it.hurts.sskirillss.relics.items.relics.back.MidnightMantleItem;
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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import it.hurts.sskirillss.relics.utils.SlotContext;
import it.hurts.sskirillss.relics.client.compat.model.ICurioRenderer;

public class MidnightMantleRenderer implements IRelicRenderer {
    private final MidnightMantleModel model;

    public MidnightMantleRenderer() {
        this.model = new MidnightMantleModel(ModelLayers.bake(MidnightMantleModel.LAYER));
    }

    @Override
    public <E extends EntityLivingBase, EM extends EntityModel<E>> void render(ItemStack stack, SlotContext slotContext, PoseStack poseStack, RenderLayerParent parent, MultiBufferSource bufferSource, int light, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        var entity = slotContext.entity();

        if (!(entity instanceof EntityPlayer player))
            return;

        var relic = (MidnightMantleItem) stack.getItem();

        var time = entity.ticksExisted + (Minecraft.getMinecraft().isGamePaused() ? 0 : partialTicks);

        poseStack.pushPose();

        this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
        this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        ICurioRenderer.followBodyRotations(entity, this.model);

        var mode = relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("phase").getMode();

        this.model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutout(new ResourceLocation(Relics.MODID, "textures/items/model/midnight_mantle_" + (relic.getRelicData(entity, stack).isVisuallyFlawless() ? "flawless" : mode) + ".png"))), relic.getRelicData(entity, stack).isVisuallyFlawless() ? LightTexture.FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY);

        float flicker = 0.75F + 0.25F * Mth.sin(time * 0.15F);

        this.model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutout(FlawlessUtils.getTexture(entity, stack, new ResourceLocation(Relics.MODID, "textures/items/model/midnight_mantle_stars_" + mode + ".png")))), relic.getRelicData(entity, stack).isVisuallyFlawless() ? LightTexture.FULL_BRIGHT : LightTexture.pack((int) (15 * flicker), (int) (15 * flicker)), OverlayTexture.NO_OVERLAY);

        if (relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("phase").canPlayerUse(entity)) {
            var deltaX = (float) (Mth.lerp(partialTicks, player.field_71091_bM, player.field_71094_bP) - Mth.lerp(partialTicks, player.prevPosX, player.posX));
            var deltaY = (float) (Mth.lerp(partialTicks, player.field_71096_bN, player.field_71095_bQ) - Mth.lerp(partialTicks, player.prevPosY, player.boundingBox.minY));
            var deltaZ = (float) (Mth.lerp(partialTicks, player.field_71097_bO, player.field_71085_bR) - Mth.lerp(partialTicks, player.prevPosZ, player.posZ));

            var amplitude = 0.35F;

            var bodyYaw = Mth.rotLerp(partialTicks, player.prevRenderYawOffset, player.renderYawOffset) * ((float) Math.PI / 180F);

            var sin = (float) Math.sin(bodyYaw);
            var cos = (float) Math.cos(bodyYaw);

            var forward = -deltaX * sin + deltaZ * cos;
            var side = deltaX * cos + deltaZ * sin;

            var dx = -side * amplitude;
            var dy = -deltaY * amplitude;
            var dz = -forward * amplitude;

            var levAmp = 0.1F;
            var levSpeed = 0.1F;
            var levOffset = Mth.sin(time * levSpeed) * levAmp;

            var tiltDeg = 5F;
            var tiltAmp = tiltDeg * ((float) Math.PI / 180F);
            var tiltSpeed = 0.1F;
            var tiltX = Mth.sin(time * tiltSpeed) * tiltAmp;
            var tiltZ = Mth.cos(time * tiltSpeed) * tiltAmp;

            poseStack.pushPose();

            poseStack.translate(dx, dy + levOffset, dz);

            poseStack.mulPose(Axis.XP.rotation(tiltX));
            poseStack.mulPose(Axis.ZP.rotation(tiltZ));

            if (mode.equals("new_moon"))
                new MidnightMantleNewMoonModel<>().renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutout(FlawlessUtils.getTexture(player, stack, new ResourceLocation(Relics.MODID, "textures/items/model/midnight_mantle_moon_new_moon.png")))), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            else if (mode.equals("full_moon"))
                new MidnightMantleFullMoonModel<>().renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutout(FlawlessUtils.getTexture(player, stack, new ResourceLocation(Relics.MODID, "textures/items/model/midnight_mantle_moon_full_moon.png")))), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

            poseStack.popPose();
        }

        poseStack.popPose();
    }
}
