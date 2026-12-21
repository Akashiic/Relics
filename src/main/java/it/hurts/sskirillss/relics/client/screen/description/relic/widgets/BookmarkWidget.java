package it.hurts.sskirillss.relics.client.screen.description.relic.widgets;

import it.hurts.sskirillss.relics.client.compat.Font;
import com.google.common.collect.Lists;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.octolib.client.animation.Tween;
import it.hurts.sskirillss.relics.octolib.client.animation.easing.EaseType;
import it.hurts.sskirillss.relics.octolib.client.animation.easing.TransitionType;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.screen.base.IHoverableWidget;
import it.hurts.sskirillss.relics.client.screen.base.ITickingWidget;
import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.general.widgets.base.AbstractDescriptionWidget;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionTextures;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.client.screen.utils.misc.BookmarkTransition;
import it.hurts.sskirillss.relics.utils.data.GUIRenderer;
import it.hurts.sskirillss.relics.utils.data.GUIScissors;
import it.hurts.sskirillss.relics.utils.data.SpriteAnchor;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.client.compat.SoundManager;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Component.MutableComponent;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import org.lwjgl.opengl.GL11;

import java.util.List;

public abstract class BookmarkWidget extends AbstractDescriptionWidget implements IHoverableWidget, ITickingWidget {
    private static final int TRANSITION_DURATION = 8;
    private static final float TRANSITION_DISTANCE = 10F;
    private static final float OVERSHOOT = 1.70158F;

    @Getter
    private DescriptionScreen screen;

    @Setter
    public double slideProgress = 0D;
    @Setter
    public double animationProgress = 0D;

    public Tween hoverTween;
    private boolean hasHovered = false;

    private BookmarkTransition.Phase phase = BookmarkTransition.Phase.NONE;
    private boolean transitionChecked = false;
    private int transitionTicks = TRANSITION_DURATION;

    public BookmarkWidget(int x, int y, DescriptionScreen screen) {
        super(x, y, 16, 20);

        this.screen = screen;
    }

    public abstract String getId();

    public abstract String getKey();

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        var poseStack = guiGraphics.pose();
        var player = this.minecraft.thePlayer;

        checkTransition();

        GUIScissors.begin(this.getX() - 1, this.getY() - 3, this.getWidth() + 2, this.getHeight() + 3);

        poseStack.pushPose();

        poseStack.translate(getX() + (this.getWidth() / 2F), getY() + this.getHeight() + 1 - this.slideProgress + getTransitionOffset(pPartialTick), 0);

        if (this.isLocked()) {
            poseStack.translate(0, 10, 0);

            GUIRenderer.begin(this instanceof TabWidget ? DescriptionTextures.TAB : DescriptionTextures.PAGE, poseStack)
                    .anchor(SpriteAnchor.BOTTOM_CENTER)
                    .end();
        } else {
            var texWidth = 16;
            var patternHeight = 21;

            GUIRenderer.begin(new ResourceLocation(Relics.MODID, "textures/gui/description/general/bookmarks/" + this.getTextureId() + ".png"), poseStack)
                    .texOff(0, (int) (Math.floor(this.getAnimationSegments() * animationProgress) * patternHeight))
                    .patternSize(texWidth, patternHeight)
                    .anchor(SpriteAnchor.BOTTOM_CENTER)
                    .end();

            if (this.isHovered())
                GUIRenderer.begin(this instanceof TabWidget ? DescriptionTextures.TAB_OUTLINE : DescriptionTextures.PAGE_OUTLINE, poseStack)
                        .anchor(SpriteAnchor.TOP_CENTER)
                        .pos(0, -(this.getHeight() + 2))
                        .end();
        }

        poseStack.popPose();

        GUIScissors.end();
    }

    @Override
    public void playDownSound(SoundManager handler) {
        if (!this.isLocked())
            super.playDownSound(handler);
    }

    @Override
    public void onHovered(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        PoseStack poseStack = guiGraphics.pose();

        List<Component> tooltip = Lists.newArrayList();

        int maxWidth = 100;
        int renderWidth = 0;

        List<MutableComponent> entries = Lists.newArrayList(
                Component.translatable("relics.description.researching.bookmarks." + this.getId()).withStyle(EnumChatFormatting.BOLD)
        );

        for (MutableComponent entry : entries) {
            int entryWidth = (Font.get().width(entry) + 4) / 2;

            if (entryWidth > renderWidth)
                renderWidth = Math.min(entryWidth, maxWidth);

            tooltip.addAll(Font.get().split(entry, maxWidth * 2));
        }

        poseStack.pushPose();

        poseStack.translate(0F, 0F, 100);

        DescriptionUtils.drawTooltipBackground(guiGraphics, renderWidth, tooltip.size() * 5, mouseX - 9 - (renderWidth / 2), mouseY);

        poseStack.scale(0.5F, 0.5F, 0.5F);

        int yOff = 0;

        for (Component entry : tooltip) {
            guiGraphics.drawString(Font.get(), entry, ((mouseX - renderWidth / 2) + 1) * 2, ((mouseY + yOff + 9) * 2), DescriptionUtils.TEXT_COLOR, false);

            yOff += 5;
        }

        poseStack.popPose();
    }

    @Override
    public void onTick() {
        checkTransition();

        if (transitionTicks < TRANSITION_DURATION)
            transitionTicks++;

        var hovered = this.isHovered();
        var animationDuration = (this.getAnimationSegments() * 0.5F) / 20F;

        if (hovered && !hasHovered) {
            hasHovered = true;

            if (hoverTween != null)
                hoverTween.kill();

            hoverTween = Tween.create().setParallel(true);

            hoverTween.tweenMethod(this::setSlideProgress, 0D, 1D, 0.075D).setEaseType(EaseType.EASE_OUT).setTransitionType(TransitionType.QUART);
            hoverTween.tweenMethod(this::setAnimationProgress, 0D, 1D, animationDuration * (1 - animationProgress)).setTransitionType(TransitionType.LINEAR);

            hoverTween.start();
        } else if (!hovered && hasHovered) {
            hasHovered = false;

            if (hoverTween != null)
                hoverTween.kill();

            hoverTween = Tween.create().setParallel(true);

            hoverTween.tweenMethod(this::setSlideProgress, 1D, 0D, 0.15D).setEaseType(EaseType.EASE_OUT).setTransitionType(TransitionType.QUART);
            hoverTween.tweenMethod(this::setAnimationProgress, 1D, 0D, animationDuration * animationProgress).setTransitionType(TransitionType.LINEAR);

            hoverTween.start();
        }
    }

    private void checkTransition() {
        if (transitionChecked)
            return;

        transitionChecked = true;
        phase = BookmarkTransition.consume(getKey());

        if (phase != BookmarkTransition.Phase.NONE)
            transitionTicks = 0;
    }

    private float getTransitionOffset(float partialTick) {
        if (transitionTicks >= TRANSITION_DURATION)
            return 0F;

        var time = Mth.clamp((transitionTicks + partialTick) / TRANSITION_DURATION, 0F, 1F) - 1F;
        var eased = 1F + (OVERSHOOT + 1F) * time * time * time + OVERSHOOT * time * time;

        return (phase == BookmarkTransition.Phase.ENTER ? -TRANSITION_DISTANCE : TRANSITION_DISTANCE) * (1F - eased);
    }

    // Read once per widget: glGetTexLevelParameteri stalls the GPU pipeline, and this ran every frame for every bookmark.
    private int animationSegments = -1;

    private int getAnimationSegments() {
        if (animationSegments >= 0)
            return animationSegments;

        Minecraft.getMinecraft().getTextureManager().bindTexture(new ResourceLocation(Relics.MODID, "textures/gui/description/general/bookmarks/" + this.getTextureId() + ".png"));

        var texHeight = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        var patternHeight = 21;

        return animationSegments = Math.max(0, (texHeight / patternHeight) - 1);
    }

    private String getTextureId() {
        return this.getId().equals("ability_targeting") || this.getId().equals("synergy_targeting") ? "options" : this.getId();
    }
}
