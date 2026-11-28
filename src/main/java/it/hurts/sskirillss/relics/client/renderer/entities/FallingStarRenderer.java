package it.hurts.sskirillss.relics.client.renderer.entities;

import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.Axis;
import it.hurts.sskirillss.relics.octolib.util.OctoColor;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.models.entities.ConstellationStarModel;
import it.hurts.sskirillss.relics.entities.relic.midnight_mantle.FallingStarEntity;
import it.hurts.sskirillss.relics.utils.FlawlessUtils;
import it.hurts.sskirillss.relics.client.compat.model.LightTexture;
import it.hurts.sskirillss.relics.client.compat.model.MultiBufferSource;
import it.hurts.sskirillss.relics.client.compat.model.RenderType;
import it.hurts.sskirillss.relics.client.compat.entity.EntityRenderer;
import it.hurts.sskirillss.relics.client.compat.entity.EntityRendererProvider;
import it.hurts.sskirillss.relics.client.compat.model.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import java.util.Random;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import java.awt.*;

@SideOnly(Side.CLIENT)
public class FallingStarRenderer extends EntityRenderer<FallingStarEntity> {
    public FallingStarRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager);
    }

    @Override
    public void render(FallingStarEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        poseStack.pushPose();

        poseStack.scale(1.5F, 1.5F, 1.5F);
        poseStack.translate(0, -1, 0);

        new ConstellationStarModel<>().renderToBuffer(poseStack, buffers.getBuffer(RenderType.entityCutout(this.getTextureLocation(entity))), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

        var random = new java.util.Random(432L);
        var vertexConsumer = buffers.getBuffer(RenderType.dragonRays());
        var time = entity.ticksExisted + partialTicks;

        poseStack.pushPose();
        poseStack.translate(0.0F, 1.1F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 4.0F));

        for (var i = 0; i < 40; ++i) {
            poseStack.pushPose();

            poseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F + time * 2.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F + time * 4.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F + time * 3.0F));

            var length = random.nextFloat() * 0.5F + 0.5F;
            var width = random.nextFloat() * 0.1F + 0.075F;
            var matrix = poseStack.last().pose();

            var coreColor = FlawlessUtils.getColor(entity.isFlawless(), new Color(255, 255, 255, 255));
            var beamColor = FlawlessUtils.getColor(entity.isFlawless(), new Color(0, 150, 255, 0));

            vertexConsumer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(coreColor.getRed(), coreColor.getGreen(), coreColor.getBlue(), coreColor.getAlpha());
            vertexConsumer.addVertex(matrix, -0.866F * width, length, -0.5F * width).setColor(beamColor.getRed(), beamColor.getGreen(), beamColor.getBlue(), beamColor.getAlpha());
            vertexConsumer.addVertex(matrix, 0.866F * width, length, -0.5F * width).setColor(beamColor.getRed(), beamColor.getGreen(), beamColor.getBlue(), beamColor.getAlpha());

            vertexConsumer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(coreColor.getRed(), coreColor.getGreen(), coreColor.getBlue(), coreColor.getAlpha());
            vertexConsumer.addVertex(matrix, 0.866F * width, length, -0.5F * width).setColor(beamColor.getRed(), beamColor.getGreen(), beamColor.getBlue(), beamColor.getAlpha());
            vertexConsumer.addVertex(matrix, 0.0F, length, width).setColor(beamColor.getRed(), beamColor.getGreen(), beamColor.getBlue(), beamColor.getAlpha());

            vertexConsumer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(coreColor.getRed(), coreColor.getGreen(), coreColor.getBlue(), coreColor.getAlpha());
            vertexConsumer.addVertex(matrix, 0.0F, length, width).setColor(beamColor.getRed(), beamColor.getGreen(), beamColor.getBlue(), beamColor.getAlpha());
            vertexConsumer.addVertex(matrix, -0.866F * width, length, -0.5F * width).setColor(beamColor.getRed(), beamColor.getGreen(), beamColor.getBlue(), beamColor.getAlpha());
            poseStack.popPose();
        }

        poseStack.popPose();
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(FallingStarEntity entity) {
        return new ResourceLocation(Relics.MODID, "textures/entities/constellation_star" + (entity.isFlawless() ? "_flawless" : "") + ".png");
    }
}