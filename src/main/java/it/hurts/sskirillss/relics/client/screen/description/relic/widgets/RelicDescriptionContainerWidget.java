package it.hurts.sskirillss.relics.client.screen.description.relic.widgets;

import it.hurts.sskirillss.relics.utils.ItemUtils;

import it.hurts.sskirillss.relics.client.compat.Font;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.client.screen.description.misc.TextJustificator;
import it.hurts.sskirillss.relics.client.screen.utils.ScreenUtils;
import it.hurts.sskirillss.relics.utils.RenderUtils;
import it.hurts.sskirillss.relics.utils.data.GUIScissors;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.utils.mc.Component;

public class RelicDescriptionContainerWidget extends DescriptionContainerWidget {
    public RelicDescriptionContainerWidget(DescriptionScreen screen) {
        super(screen);
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        var player = this.minecraft.thePlayer;
        var stack = this.getScreen().getStack();

        if (stack == null || !(stack.getItem() instanceof IRelicItem relic) || player == null)
            return;

        var poseStack = guiGraphics.pose();

        GUIScissors.begin(this.getX(), this.getY(), this.getWidth(), this.getHeight() + 1);

        poseStack.pushPose();

        poseStack.scale(0.5F, 0.5F, 0.5F);

        var lineOffset = Font.get().lineHeight + 1;
        var lines = TextJustificator.justifyStyledText(Component.translatable("relics.description." + ItemUtils.getId(this.getScreen().getStack().getItem()).getResourcePath() + ".description"), 320);

        var scroll = getScrollbar();

        if (scroll != null) {
            var offset = scroll.getScrollPosition(RenderUtils.getPartialTick(false));

            poseStack.translate(0, -(offset * ((lines.size() - DescriptionContainerWidget.MAX_LINES) * (lineOffset))), 0);
        }

        var yOff = 0;

        for (Component line : lines) {
            guiGraphics.drawString(Font.get(), line, (this.getX() + 7) * 2, (this.getY() * 2) + yOff, DescriptionUtils.TEXT_COLOR, false);

            yOff += lineOffset;
        }

        poseStack.popPose();

        GUIScissors.end();
    }

    @Override
    public int getContentHeight() {
        return (int) (TextJustificator.justifyStyledText(Component.translatable("relics.description." + ItemUtils.getId(this.getScreen().getStack().getItem()).getResourcePath() + ".description"), 320).size() * (Font.get().lineHeight + 1) / 2F);
    }
}