package it.hurts.sskirillss.relics.client.screen.description.relic.particles;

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

import java.awt.*;

public class ChainParticleData extends ParticleData {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Relics.MODID, "textures/gui/description/relic/particles/chain.png");

    public ChainParticleData(Color color, float xStart, float yStart, float scale, int lifeTime) {
        super(TEXTURE, color, xStart, yStart, scale, lifeTime);
    }

    @Override
    public void tick(Screen screen) {
        super.tick(screen);

        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;

        if (player == null)
            return;

        var lifePercentage = (float) getLifeTime() / getMaxLifeTime();

        setX(getX() + getDeltaX() * lifePercentage);
        setY(getY() + getDeltaY() * lifePercentage + (getMaxLifeTime() - getLifeTime()));
    }

    @Override
    public void render(Screen screen, GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        PoseStack poseStack = guiGraphics.pose();

        var lifePercentage = (float) getLifeTime() / getMaxLifeTime();

        poseStack.pushPose();

        RenderSystem.setShaderColor(getColor().getRed() / 255F, getColor().getGreen() / 255F, getColor().getBlue() / 255F, 1F);

        RenderSystem.enableBlend();

        poseStack.translate(Mth.lerp(partialTick, getXO(), getX()), Mth.lerp(partialTick, getYO(), getY()), 0);

        poseStack.mulPose(Axis.ZP.rotationDegrees((getLifeTime() + partialTick) * getDeltaX()));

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