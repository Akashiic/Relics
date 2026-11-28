package it.hurts.sskirillss.relics.client.renderer.entities;

import it.hurts.sskirillss.relics.client.compat.entity.EntityRenderer;
import it.hurts.sskirillss.relics.client.compat.entity.EntityRendererProvider;
import it.hurts.sskirillss.relics.entities.ShockwaveBlockEntity;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Draws the block a shockwave lifts, like 1.7.10 draws falling sand (upstream tessellates the block's model).
 */
public class ShockwaveBlockRenderer extends EntityRenderer<ShockwaveBlockEntity> {
    private final RenderBlocks renderBlocks = new RenderBlocks();

    public ShockwaveBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
        var shockwave = (ShockwaveBlockEntity) entity;
        var state = shockwave.getBlockState();
        var block = state.getBlock();

        if (block == null || block.getMaterial() == net.minecraft.block.material.Material.air || block.getRenderType() == -1)
            return;

        var world = entity.worldObj;

        GL11.glPushMatrix();
        GL11.glTranslated(x, y + 0.5D, z);
        GL11.glDisable(GL11.GL_LIGHTING);

        bindTexture(TextureMap.locationBlocksTexture);

        renderBlocks.blockAccess = world;
        renderBlocks.useInventoryTint = false;
        renderBlocks.renderBlockSandFalling(block, world, MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.boundingBox.maxY),
                MathHelper.floor_double(entity.posZ), state.getMeta());

        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    @Override
    public ResourceLocation getTextureLocation(ShockwaveBlockEntity entity) {
        return TextureMap.locationBlocksTexture;
    }
}
