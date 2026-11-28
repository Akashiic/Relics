package it.hurts.sskirillss.relics.client.renderer.entities;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.compat.Axis;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.entity.EntityRenderer;
import it.hurts.sskirillss.relics.client.compat.entity.EntityRendererProvider;
import it.hurts.sskirillss.relics.client.compat.model.LightTexture;
import it.hurts.sskirillss.relics.client.compat.model.MultiBufferSource;
import it.hurts.sskirillss.relics.client.compat.model.OverlayTexture;
import it.hurts.sskirillss.relics.client.compat.model.RenderType;
import it.hurts.sskirillss.relics.client.models.entities.LeafCoreModel;
import it.hurts.sskirillss.relics.entities.LeavesBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * A leaf block torn off by the Leafy Mantle: a spinning core and the spinning leaves block around it. Upstream
 * tessellates the block model; here the block is drawn as an item block would be (tinted like leaves in hand).
 */
public class LeavesBlockRenderer extends EntityRenderer<LeavesBlockEntity> {
    private final LeafCoreModel<LeavesBlockEntity> core = new LeafCoreModel<>();
    private final RenderBlocks renderBlocks = new RenderBlocks();

    public LeavesBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static float time(Entity entity, float partialTicks) {
        return entity.ticksExisted + (Minecraft.getMinecraft().isGamePaused() ? 0 : partialTicks);
    }

    @Override
    public void render(LeavesBlockEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        var time = time(entity, partialTicks);

        poseStack.pushPose();

        poseStack.translate(0F, 0.35F, 0F);

        poseStack.mulPose(Axis.YN.rotationDegrees(time * 20));
        poseStack.mulPose(Axis.XN.rotationDegrees(time * 20));

        poseStack.translate(0F, -1.35F, 0F);

        core.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutout(this.getTextureLocation(entity))), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

        poseStack.popPose();
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
        super.doRender(entity, x, y, z, entityYaw, partialTicks);

        var state = ((LeavesBlockEntity) entity).getBlockState();
        var block = state == null ? null : state.getBlock();

        if (block == null || block.getMaterial() == Material.air || !RenderBlocks.renderItemIn3d(block.getRenderType()))
            return;

        var time = time(entity, partialTicks);

        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glScalef(0.65F, 0.65F, 0.65F);
        GL11.glTranslatef(0F, 0.575F, 0F);
        GL11.glRotatef(time * 20, 0F, 1F, 0F);
        GL11.glRotatef(time * 20, 1F, 0F, 0F);

        bindTexture(TextureMap.locationBlocksTexture);

        renderBlocks.useInventoryTint = true;
        renderBlocks.renderBlockAsItem(block, state.getMeta(), 1F);

        GL11.glPopMatrix();
    }

    @Override
    public ResourceLocation getTextureLocation(LeavesBlockEntity entity) {
        return new ResourceLocation(Relics.MODID, "textures/entities/leaf_core" + (entity.isFlawless() ? "_flawless" : "") + ".png");
    }
}
