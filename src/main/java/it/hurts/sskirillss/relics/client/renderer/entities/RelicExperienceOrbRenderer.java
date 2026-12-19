package it.hurts.sskirillss.relics.client.renderer.entities;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.entities.RelicExperienceOrbEntity;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * A camera-facing orb sprite, one texture per stage, pulsing, full bright.
 */
public class RelicExperienceOrbRenderer extends Render {
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[5];

    static {
        for (var i = 0; i < TEXTURES.length; i++)
            TEXTURES[i] = new ResourceLocation(Relics.MODID, "textures/entities/experience/relics/relic_experience_" + (i + 1) + ".png");
    }

    public RelicExperienceOrbRenderer() {
        this.shadowSize = 0.1F;
        this.shadowOpaque = 0.75F;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        var orb = (RelicExperienceOrbEntity) entity;
        var stage = orb.getStage();
        var time = orb.ticksExisted + partialTicks;
        var scale = (float) (0.5F + Math.sin(time * 0.1F) * 0.05F);
        var alpha = (float) Math.min(1F, 0.75F + Math.sin(time * 0.25F) * 0.1F);

        this.shadowSize = 0.075F + stage * 0.025F;

        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glScalef(scale, scale, scale);
        GL11.glTranslatef(0F, 0.2F + stage * 0.05F, 0F);
        GL11.glRotatef(180F - this.renderManager.playerViewY, 0F, 1F, 0F);
        GL11.glRotatef(-this.renderManager.playerViewX, 1F, 0F, 0F);

        this.bindEntityTexture(entity);

        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.003921569F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
        GL11.glColor4f(1F, 1F, 1F, alpha);

        var tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();
        tessellator.setNormal(0F, 1F, 0F);
        tessellator.addVertexWithUV(-0.5D, -0.5D, 0D, 0D, 1D);
        tessellator.addVertexWithUV(0.5D, -0.5D, 0D, 1D, 1D);
        tessellator.addVertexWithUV(0.5D, 0.5D, 0D, 1D, 0D);
        tessellator.addVertexWithUV(-0.5D, 0.5D, 0D, 0D, 0D);
        tessellator.draw();

        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURES[((RelicExperienceOrbEntity) entity).getStage() - 1];
    }
}
