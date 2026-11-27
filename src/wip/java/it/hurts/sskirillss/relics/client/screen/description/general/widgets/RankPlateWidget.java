package it.hurts.sskirillss.relics.client.screen.description.general.widgets;

import it.hurts.sskirillss.relics.client.compat.Font;
import it.hurts.sskirillss.relics.client.compat.Axis;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.general.widgets.base.AbstractPlateWidget;
import it.hurts.sskirillss.relics.client.screen.utils.misc.FloatingTexts;
import it.hurts.sskirillss.relics.utils.RenderUtils;
import net.minecraft.util.EnumChatFormatting;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.client.compat.Screen;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Component.MutableComponent;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class RankPlateWidget extends AbstractPlateWidget {
    private static final int TEXT_COLOR = 0xFF55FFFF;
    private static final float TEXT_X = 10F;
    private static final float TEXT_Y = 8F;
    private static final float RANK_PULSE = 0.8F;

    private final FloatingTexts floatingTexts = new FloatingTexts();

    private int lastRank = -1;

    public RankPlateWidget(int x, int y, DescriptionScreen screen) {
        super(x, y, screen, "rank");
    }

    @Override
    public void renderContent(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        var player = this.minecraft.thePlayer;

        if (player == null)
            return;

        var stack = this.getScreen().getStack();
        var relic = (IRelicItem) stack.getItem();

        var poseStack = guiGraphics.pose();

        var scale = getPulseScale(pPartialTick);

        poseStack.pushPose();

        poseStack.translate(width / 2F, height / 2F, 0F);
        poseStack.scale(1F / scale, 1F / scale, 1F);
        poseStack.translate(-width / 2F - getWobbleX(pPartialTick), -height / 2F - getWobbleY(pPartialTick), 0D);

        floatingTexts.render(guiGraphics, Font.get(), pPartialTick);

        poseStack.popPose();

        var time = player.ticksExisted + pPartialTick;

        if (!relic.getRelicData(player, stack).isMaxRank())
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

            RenderUtils.renderFlatBeam(guiGraphics, pPartialTick, (float) length, 0.45F, 0xFF00FFFF, 0x000000FF);

            poseStack.popPose();
        }

        poseStack.popPose();
    }

    @Override
    public void onTick() {
        super.onTick();

        floatingTexts.tick();

        var stack = getScreen().getStack();

        if (minecraft.thePlayer == null || !(stack.getItem() instanceof IRelicItem relic))
            return;

        var rank = relic.getRelicData(minecraft.thePlayer, stack).getLevelingData().getRank();

        if (lastRank >= 0 && rank > lastRank) {
            pulse(RANK_PULSE);

            floatingTexts.add("+" + (rank - lastRank), TEXT_COLOR, TEXT_X, TEXT_Y, -1F);
        }

        lastRank = rank;
    }

    @Override
    public List<MutableComponent> getHoverTooltip() {
        var entries = new ArrayList<MutableComponent>();

        var stack = this.getScreen().getStack();

        if (!(stack.getItem() instanceof IRelicItem relic))
            return entries;

        entries.add(Component.literal("").append(Component.translatable("relics.description.researching.general.relic_rank.title").withStyle(EnumChatFormatting.BOLD).withStyle(EnumChatFormatting.UNDERLINE)).append(" " + relic.getRelicData(minecraft.thePlayer, stack).getLevelingData().getRank()));

        entries.add(Component.literal(" "));

        if (Screen.Screen.Screen.Screen.Screen.hasShiftDown())
            entries.add(Component.translatable("relics.description.researching.general.relic_rank.extra_info").withStyle(EnumChatFormatting.ITALIC));
        else
            entries.add(Component.translatable("relics.description.researching.general.extra_info"));

        return entries;
    }

    @Override
    public String getValue(ItemStack stack) {
        return String.valueOf(stack.getItem() instanceof IRelicItem relic ? relic.getRelicData(minecraft.thePlayer, stack).getLevelingData().getRank() : 0);
    }
}