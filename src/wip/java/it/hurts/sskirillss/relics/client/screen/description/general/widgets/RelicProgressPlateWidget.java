package it.hurts.sskirillss.relics.client.screen.description.general.widgets;

import it.hurts.sskirillss.relics.client.compat.Axis;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.general.widgets.base.AbstractPlateWidget;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.RenderUtils;
import net.minecraft.util.EnumChatFormatting;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.client.compat.Screen;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Component.MutableComponent;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class RelicProgressPlateWidget extends AbstractPlateWidget {
    public RelicProgressPlateWidget(int x, int y, DescriptionScreen provider) {
        super(x, y, provider, "progress");
    }

    @Override
    public void renderContent(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        var player = this.minecraft.thePlayer;

        if (player == null)
            return;

        var stack = this.getScreen().getStack();
        var relic = (IRelicItem) stack.getItem();

        var poseStack = guiGraphics.pose();

        var time = player.ticksExisted + pPartialTick;

        if (!relic.getRelicData(player, stack).isFlawless())
            return;

        poseStack.pushPose();

        poseStack.translate(10.5F, 10F, -1);
        poseStack.scale(16F, 16F, 16F);

        var beams = 8;

        for (int i = 0; i < beams; i++) {
            var angle = (float) (i * 2F * Math.PI / beams);

            poseStack.pushPose();

            poseStack.mulPose(Axis.ZP.rotation(angle));
            poseStack.mulPose(Axis.ZP.rotation(time * 0.025F));

            var length = 0.85F + ((i % 2 == 0 ? Math.sin(time * 0.25F) : Math.cos(time * 0.25F)) * 0.1F);

            RenderUtils.renderFlatBeam(guiGraphics, pPartialTick, (float) length, 0.45F, 0xFFFFFF00, 0x00FF0000);

            poseStack.popPose();
        }

        poseStack.popPose();
    }

    @Override
    public List<MutableComponent> getHoverTooltip() {
        var entries = new ArrayList<MutableComponent>();

        var stack = this.getScreen().getStack();

        if (!(stack.getItem() instanceof IRelicItem relic))
            return entries;

        entries.add(Component.literal("").append(Component.translatable("relics.description.researching.general.relic_progress.title").withStyle(EnumChatFormatting.BOLD).withStyle(EnumChatFormatting.UNDERLINE)).append(" " + MathUtils.round(relic.getRelicData(minecraft.thePlayer, stack).calculateProgress() * 100D, 1) + "%"));

        entries.add(Component.literal(" "));

        if (Screen.Screen.Screen.Screen.Screen.hasShiftDown())
            entries.add(Component.translatable("relics.description.researching.general.relic_progress.extra_info").withStyle(EnumChatFormatting.ITALIC));
        else
            entries.add(Component.translatable("relics.description.researching.general.extra_info"));

        return entries;
    }

    @Override
    public String getValue(ItemStack stack) {
        return stack.getItem() instanceof IRelicItem relic ? (MathUtils.round(relic.getRelicData(minecraft.thePlayer, stack).calculateProgress() * 100, 1) + "%").replace(".0", "") : "";
    }
}