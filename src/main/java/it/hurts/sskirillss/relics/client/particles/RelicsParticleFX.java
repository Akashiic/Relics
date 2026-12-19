package it.hurts.sskirillss.relics.client.particles;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/**
 * Base for Relics particles drawn with their own texture (1.7.10 particles normally share the vanilla
 * particle sheet). The current particle batch is flushed, the quad is drawn with this particle's
 * texture/blending, and the vanilla sheet batch is restarted.
 */
@SideOnly(Side.CLIENT)
public abstract class RelicsParticleFX extends EntityFX {
    private static final ResourceLocation PARTICLE_SHEET = new ResourceLocation("textures/particle/particles.png");

    protected float roll;
    protected float prevRoll;
    protected float quadSize = 0.1F;
    protected boolean additive = true;
    protected boolean throughWalls;
    protected boolean fullBright = true;

    protected RelicsParticleFX(World world, double x, double y, double z, double vx, double vy, double vz) {
        super(world, x, y, z, 0, 0, 0);

        this.motionX = vx;
        this.motionY = vy;
        this.motionZ = vz;
    }

    protected abstract ResourceLocation getTexture();

    protected float getQuadSize(float partialTicks) {
        return quadSize;
    }

    @Override
    public int getFXLayer() {
        return 0;
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        return fullBright ? 0xF000F0 : super.getBrightnessForRender(partialTicks);
    }

    @Override
    public void renderParticle(Tessellator tessellator, float partialTicks, float rotX, float rotZ, float rotYZ, float rotXY, float rotXZ) {
        tessellator.draw();

        var mc = Minecraft.getMinecraft();

        mc.getTextureManager().bindTexture(getTexture());

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, additive ? GL11.GL_ONE : GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);

        if (throughWalls)
            GL11.glDisable(GL11.GL_DEPTH_TEST);

        float size = getQuadSize(partialTicks);
        float x = (float) (prevPosX + (posX - prevPosX) * partialTicks - interpPosX);
        float y = (float) (prevPosY + (posY - prevPosY) * partialTicks - interpPosY);
        float z = (float) (prevPosZ + (posZ - prevPosZ) * partialTicks - interpPosZ);
        float angle = prevRoll + (roll - prevRoll) * partialTicks;

        // Camera-facing basis (right = (rotX, 0, rotYZ), up = (rotXY, rotZ, rotXZ)) rolled around the view axis.
        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);
        float rx = rotX * cos + rotXY * sin;
        float ry = rotZ * sin;
        float rz = rotYZ * cos + rotXZ * sin;
        float ux = rotXY * cos - rotX * sin;
        float uy = rotZ * cos;
        float uz = rotXZ * cos - rotYZ * sin;

        tessellator.startDrawingQuads();
        // Angelica (TEOF) hands particles a capturing tessellator and batches their quads under the layer's texture;
        // a rolled quad it can't decode is replayed into the layer and drawn with particles.png (each puff showed the
        // whole sheet). A normal makes it let this quad through as drawn, with this texture; vanilla ignores it here.
        tessellator.setNormal(0F, 1F, 0F);
        tessellator.setBrightness(getBrightnessForRender(partialTicks));
        tessellator.setColorRGBA_F(particleRed, particleGreen, particleBlue, particleAlpha);
        tessellator.addVertexWithUV(x - (rx + ux) * size, y - (ry + uy) * size, z - (rz + uz) * size, 1, 1);
        tessellator.addVertexWithUV(x - (rx - ux) * size, y - (ry - uy) * size, z - (rz - uz) * size, 1, 0);
        tessellator.addVertexWithUV(x + (rx + ux) * size, y + (ry + uy) * size, z + (rz + uz) * size, 0, 0);
        tessellator.addVertexWithUV(x + (rx - ux) * size, y + (ry - uy) * size, z + (rz - uz) * size, 0, 1);
        tessellator.draw();

        if (throughWalls)
            GL11.glEnable(GL11.GL_DEPTH_TEST);

        GL11.glDepthMask(true);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        mc.getTextureManager().bindTexture(PARTICLE_SHEET);
        tessellator.startDrawingQuads();
    }
}
