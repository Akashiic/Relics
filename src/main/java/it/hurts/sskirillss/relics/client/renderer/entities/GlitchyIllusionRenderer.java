package it.hurts.sskirillss.relics.client.renderer.entities;

import it.hurts.sskirillss.relics.client.compat.entity.EntityRenderer;
import it.hurts.sskirillss.relics.client.compat.entity.EntityRendererProvider;
import it.hurts.sskirillss.relics.entities.GlitchyIllusionEntity;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * The Glitchy Mantle's afterimage: its owner's skin on a still biped, in flickering green, with a larger aura around
 * it; red while it echoes an attack. Upstream copies the owner's whole player model pose at the moment it appears;
 * here the pose is the biped's rest pose with the snapshot's yaw and pitch (a 3D Futura Engine model is not copied).
 */
public class GlitchyIllusionRenderer extends EntityRenderer<GlitchyIllusionEntity> {
    private static final ResourceLocation STEVE = new ResourceLocation("textures/entity/steve.png");

    private final ModelBiped model = new ModelBiped(0F);

    public GlitchyIllusionRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
        var illusion = (GlitchyIllusionEntity) entity;
        var owner = illusion.getOwner();
        var texture = owner instanceof AbstractClientPlayer player ? player.getLocationSkin() : STEVE;

        var time = illusion.ticksExisted + partialTicks;
        var attack = illusion.getEchoAttackProgress(partialTicks);
        var wave = (MathHelper.sin(time * 0.45F) + 1F) * 0.5F;
        var jitter = (MathHelper.sin(time * 2.8F + illusion.getEntityId()) + 1F) * 0.5F;
        var blend = Math.min(1F, attack * 2F);

        var red = lerp(blend, lerp(wave, 0.04F, 0.18F), 1F);
        var green = lerp(blend, lerp(jitter, 0.78F, 1F), 0.08F);
        var blue = lerp(blend, lerp(wave, 0.22F, 0.58F), 0.05F);
        var alpha = lerp(jitter, 0.48F, 0.72F);

        if (illusion.isFlawless()) {
            red = lerp(0.6F, red, 1F);
            green = lerp(0.6F, green, 0.8F);
            blue = lerp(0.6F, blue, 0.1F);
        }

        model.isSneak = false;
        model.isRiding = false;
        model.heldItemRight = attack > 0F ? 1 : 0;
        model.onGround = attack;
        model.setRotationAngles(0F, 0F, time, 0F, illusion.getSnapshotXRot(), 0.0625F, illusion);

        bindTexture(texture);

        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glRotatef(180F - illusion.rotationYaw, 0F, 1F, 0F);
        GL11.glScalef(-0.9375F, -0.9375F, 0.9375F);
        GL11.glTranslatef(0F, -1.501F, 0F);

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDepthMask(false);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);

        GL11.glColor4f(red, green, blue, alpha);
        model.render(illusion, 0F, 0F, time, 0F, illusion.getSnapshotXRot(), 0.0625F);

        var pulse = 1.1F + wave * 0.1F;

        GL11.glScalef(pulse, pulse, pulse);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glColor4f(lerp(blend, 0.1F, 1F), lerp(blend, 1F, 0.12F), lerp(blend, 0.35F, 0.08F), 0.18F + wave * 0.12F);
        model.render(illusion, 0F, 0F, time, 0F, illusion.getSnapshotXRot(), 0.0625F);

        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glPopAttrib();
        GL11.glPopMatrix();
    }

    private static float lerp(float delta, float start, float end) {
        return start + delta * (end - start);
    }

    @Override
    public ResourceLocation getTextureLocation(GlitchyIllusionEntity entity) {
        return STEVE;
    }
}
