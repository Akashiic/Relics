package it.hurts.sskirillss.relics.client.screen.description.relic.widgets;

import it.hurts.sskirillss.relics.client.compat.Font;
import com.google.common.collect.Lists;
import it.hurts.sskirillss.relics.client.compat.RenderSystem;
import it.hurts.sskirillss.relics.octolib.client.particle.UIParticle;
import it.hurts.sskirillss.relics.octolib.util.OctoColor;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.base.IHoverableWidget;
import it.hurts.sskirillss.relics.client.screen.base.ITickingWidget;
import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.general.widgets.base.AbstractDescriptionWidget;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionTextures;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.client.screen.particle.PixelUIParticle;
import it.hurts.sskirillss.relics.client.screen.utils.misc.ProgressBarEffect;
import it.hurts.sskirillss.relics.client.screen.utils.misc.ProgressPath;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.data.GUIRenderer;
import it.hurts.sskirillss.relics.utils.data.SpriteAnchor;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.client.compat.Screen;
import it.hurts.sskirillss.relics.client.compat.SoundManager;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Component.MutableComponent;
import org.joml.Vector2f;

import java.util.List;

public class RelicExperienceWidget extends AbstractDescriptionWidget implements IHoverableWidget, ITickingWidget {
    private static final int FILLER_WIDTH = 125;
    private static final int FILLER_HEIGHT = 11;
    private static final int ANIMATION_DURATION = 20;
    private static final float FLASH_STRENGTH = 0.6F;

    private final DescriptionScreen screen;
    private final ProgressBarEffect progressEffect = new ProgressBarEffect(ProgressPath.horizontalBar(FILLER_WIDTH, FILLER_HEIGHT), ANIMATION_DURATION);

    public RelicExperienceWidget(int x, int y, DescriptionScreen screen) {
        super(x, y, 139, 15);

        this.screen = screen;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        var player = Minecraft.getMinecraft().thePlayer;

        if (player == null || !(screen.getStack().getItem() instanceof IRelicItem relic))
            return;

        var poseStack = guiGraphics.pose();

        poseStack.pushPose();

        var color = (float) (1.025F + (Math.sin(player.ticksExisted * 0.5F) * 0.05F)) + progressEffect.flash(pPartialTick) * FLASH_STRENGTH;

        GUIRenderer.begin(DescriptionTextures.RELIC_EXPERIENCE_BACKGROUND, poseStack)
                .anchor(SpriteAnchor.TOP_LEFT)
                .pos(getX(), getY() - 10)
                .end();

        RenderSystem.enableBlend();

        GUIRenderer.begin(DescriptionTextures.RELIC_EXPERIENCE_FILLER, poseStack)
                .patternSize(calculateAnimatedFillerWidth(relic, pPartialTick), FILLER_HEIGHT)
                .anchor(SpriteAnchor.TOP_LEFT)
                .pos(getX() + 3, getY() + 2)
                .color(color, color, color, 1F)
                .texSize(FILLER_WIDTH, FILLER_HEIGHT)
                .end();

        RenderSystem.disableBlend();

        if (isHovered())
            GUIRenderer.begin(DescriptionTextures.RELIC_EXPERIENCE_OUTLINE, poseStack)
                    .anchor(SpriteAnchor.TOP_LEFT)
                    .pos(getX() - 1, getY() - 6)
                    .end();

        poseStack.scale(0.5F, 0.5F, 0.5F);

        var percentage = Component.literal(relic.getRelicData(minecraft.thePlayer, screen.getStack()).isMaxLevel() ? "MAX" : MathUtils.round(calculateFillerPercentage(relic), 1) + "%").withStyle(EnumChatFormatting.BOLD);

        guiGraphics.drawString(Font.get(), percentage, (getX() + 67) * 2 - (Font.get().width(percentage) / 2), (getY() + 6) * 2, DescriptionUtils.TEXT_COLOR, false);

        poseStack.popPose();
    }

    @Override
    public void onTick() {
        var player = minecraft.thePlayer;

        if (!(screen.getStack().getItem() instanceof IRelicItem relic) || player == null)
            return;

        var random = player.getRNG();

        progressEffect.update(calculateFillerWidth(relic) / (float) FILLER_WIDTH);
        progressEffect.tick(screen, random, getX() + 3, getY() + 2, 1F, 1F);

        int fillerWidth = this.calculateFillerWidth(relic);

        if (player.ticksExisted % 5 == 0) {
            for (float i = 0; i < fillerWidth / 30F; i++) {
                var particle = new PixelUIParticle(0.4f, random.nextInt(20, 40), this.getX() + 5 + random.nextInt(fillerWidth), this.getY() + random.nextInt(2), UIParticle.Layer.SCREEN, 10);

                float size = (random.nextFloat() * 0.5F) + 0.75F;

                particle.setColors(new OctoColor((random.nextFloat() * 0.25F) + 0.75F, random.nextFloat() * 0.25F, 1F, 1F), OctoColor.WHITE, new OctoColor(1F, random.nextFloat() * 0.25F, (random.nextFloat() * 0.5F) + 0.25F, 0F));
                particle.setDirection(MathUtils.randomFloat(random) * 0.75F, random.nextFloat() * -0.5F);
                particle.setRollVelocity(MathUtils.randomFloat(random) * 15);
                particle.getTransform().setSize(new Vector2f(size, size));
                particle.setGravityDirection(0, -1);
                particle.displayGuiScreen(this.screen);
                particle.setFriction(0.025F);
                particle.setGravity(0.02F);

                particle.instantiate();
            }
        }
    }

    @Override
    public void onHovered(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (!(screen.getStack().getItem() instanceof IRelicItem relic))
            return;

        var poseStack = guiGraphics.pose();

        List<Component> tooltip = Lists.newArrayList();

        int maxWidth = 150;
        int renderWidth = 0;

        var level = relic.getRelicData(minecraft.thePlayer, screen.getStack()).getLevelingData().getLevel();

        var experience = String.valueOf(MathUtils.round(relic.getRelicData(minecraft.thePlayer, screen.getStack()).getLevelingData().getExperience(), 1));

        List<MutableComponent> entries = Lists.newArrayList(
                Component.literal("").append(Component.translatable("relics.description.researching.relic.experience.title").withStyle(EnumChatFormatting.BOLD).withStyle(EnumChatFormatting.UNDERLINE))
                        .append(" " + (relic.getRelicData(minecraft.thePlayer, screen.getStack()).isMaxLevel() ? "MAX" : (experience.endsWith(".0") ? experience.replace(".0", "") : experience) + "/" + relic.getRelicData(minecraft.thePlayer, screen.getStack()).getLevelingData().getTotalExperienceBetweenLevels(level, level + 1))),
                Component.literal(" ")
        );

        if (Screen.Screen.Screen.Screen.Screen.hasShiftDown())
            entries.add(Component.translatable("relics.description.researching.relic.experience.extra_info").withStyle(EnumChatFormatting.ITALIC));
        else
            entries.add(Component.translatable("relics.description.researching.general.extra_info"));

        for (MutableComponent entry : entries) {
            var entryWidth = (Font.get().width(entry) / 2);

            if (entryWidth > renderWidth)
                renderWidth = Math.min(entryWidth + 2, maxWidth);

            tooltip.addAll(Font.get().split(entry, maxWidth * 2));
        }

        poseStack.pushPose();

        poseStack.translate(0F, 0F, 100);

        DescriptionUtils.drawTooltipBackground(guiGraphics, renderWidth, tooltip.size() * 5, mouseX - 9 - (renderWidth / 2), mouseY);

        poseStack.scale(0.5F, 0.5F, 0.5F);

        var yOff = 0;

        for (Component entry : tooltip) {
            guiGraphics.drawString(Font.get(), entry, ((mouseX - renderWidth / 2) + 1) * 2, ((mouseY + yOff + 9) * 2), DescriptionUtils.TEXT_COLOR, false);

            yOff += 5;
        }

        poseStack.popPose();
    }

    @Override
    public void playDownSound(SoundManager handler) {

    }

    private float calculateFillerPercentage(IRelicItem relic) {
        var level = relic.getRelicData(minecraft.thePlayer, screen.getStack()).getLevelingData().getLevel();

        return (float) (relic.getRelicData(minecraft.thePlayer, screen.getStack()).getLevelingData().getExperience() / (relic.getRelicData(minecraft.thePlayer, screen.getStack()).getLevelingData().getTotalExperienceBetweenLevels(level, level + 1) / 100D));
    }

    private int calculateAnimatedFillerWidth(IRelicItem relic, float partialTick) {
        return (int) Math.ceil(progressEffect.progressOr(calculateFillerWidth(relic) / (float) FILLER_WIDTH, partialTick) * FILLER_WIDTH);
    }

    private int calculateFillerWidth(IRelicItem relic) {
        return relic.getRelicData(minecraft.thePlayer, screen.getStack()).isMaxLevel() ? FILLER_WIDTH : (int) Math.ceil(calculateFillerPercentage(relic) / 100F * FILLER_WIDTH);
    }
}