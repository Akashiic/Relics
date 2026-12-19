package it.hurts.sskirillss.relics.client.screen.description.research.particles;

import net.minecraft.client.Minecraft;

import it.hurts.sskirillss.relics.client.compat.RenderSystem;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.Axis;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.screen.description.general.particles.base.ParticleData;
import it.hurts.sskirillss.relics.utils.data.GUIRenderer;
import it.hurts.sskirillss.relics.utils.data.SpriteAnchor;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.client.compat.Screen;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import java.util.Random;
import org.lwjgl.opengl.GL11;

import java.awt.*;

public class ResearchParticleData extends ParticleData {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Relics.MODID, "textures/gui/description/general/particles/pixel.png");

    private final float verticalAcceleration;

    public ResearchParticleData(Color color, float xStart, float yStart, float scale, int lifeTime, float verticalAcceleration) {
        super(TEXTURE, color, xStart, yStart, scale, lifeTime);

        this.verticalAcceleration = verticalAcceleration;
    }

    @Override
    public void tick(Screen screen) {
        super.tick(screen);

        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;

        if (player == null)
            return;

        Random random = player.getRNG();

        setX((float) (getX() + (Math.sin(getLifeTime() * 0.15F) * (0.1F + (random.nextFloat() * 0.5F)))));
        setY(getY() - (getLifeTime() * verticalAcceleration));
    }

    @Override
    public void render(Screen screen, GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        PoseStack poseStack = guiGraphics.pose();

        var lifePercentage = (float) getLifeTime() / getMaxLifeTime();

        float blinkOffset = 0.25F + (float) (Math.sin(getLifeTime() + partialTick) * 0.5F);

        poseStack.pushPose();

        RenderSystem.setShaderColor(getColor().getRed() / 255F + blinkOffset, getColor().getGreen() / 255F + blinkOffset, getColor().getBlue() / 255F + blinkOffset, lifePercentage);

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

        poseStack.translate(Mth.lerp(partialTick, getXO(), getX()), Mth.lerp(partialTick, getYO(), getY()), 0);

        poseStack.mulPose(Axis.ZP.rotationDegrees((getLifeTime() + partialTick) * 25));

        GUIRenderer.begin(TEXTURE, guiGraphics.pose())
                .scale(getScale() * lifePercentage)
                .anchor(SpriteAnchor.CENTER)
                .end();

        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);

        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();

        poseStack.popPose();
    }
}