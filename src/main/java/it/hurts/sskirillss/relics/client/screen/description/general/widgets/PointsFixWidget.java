package it.hurts.sskirillss.relics.client.screen.description.general.widgets;

import it.hurts.sskirillss.relics.client.compat.Font;
import com.google.common.collect.Lists;
import it.hurts.sskirillss.relics.client.compat.RenderSystem;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.base.IHoverableWidget;
import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.general.widgets.base.AbstractDescriptionWidget;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.leveling.FixLevelingPoints;
import it.hurts.sskirillss.relics.utils.data.GUIRenderer;
import it.hurts.sskirillss.relics.utils.data.SpriteAnchor;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import net.minecraft.client.entity.EntityClientPlayerMP;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Component.MutableComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;

import java.util.List;

@Deprecated(forRemoval = true)
public class PointsFixWidget extends AbstractDescriptionWidget implements IHoverableWidget {
    @Getter
    private DescriptionScreen screen;

    public PointsFixWidget(int x, int y, DescriptionScreen screen) {
        super(x, y, 18, 18);

        this.screen = screen;
    }

    @Override
    public void onPress() {
        if (!(screen.getStack().getItem() instanceof IRelicItem relic)
                || !relic.getRelicData(minecraft.thePlayer, screen.getStack()).getLevelingData().isPointsMismatch())
            return;

        NetworkHandler.sendToServer(new FixLevelingPoints(screen.getContainer(), screen.getSlot()));
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;

        if (player == null || !(screen.getStack().getItem() instanceof IRelicItem relic)
                || !relic.getRelicData(player, screen.getStack()).getLevelingData().isPointsMismatch())
            return;

        PoseStack poseStack = guiGraphics.pose();

        poseStack.pushPose();

        float color = (float) (1.25F + (Math.sin(player.ticksExisted) * 0.5F));

        GUIRenderer.begin(new ResourceLocation(Relics.MODID, "textures/gui/description/general/fix.png"), poseStack)
                .anchor(SpriteAnchor.TOP_LEFT)
                .color(color, color, color, 1F)
                .pos(getX(), getY())
                .end();

        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);

        poseStack.popPose();
    }

    @Override
    public void onHovered(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        ItemStack stack = getScreen().getStack();

        if (!(stack.getItem() instanceof IRelicItem relic)
                || !relic.getRelicData(minecraft.thePlayer, screen.getStack()).getLevelingData().isPointsMismatch())
            return;

        PoseStack poseStack = guiGraphics.pose();

        List<Component> tooltip = Lists.newArrayList();

        int maxWidth = 150;
        int renderWidth = 0;

        List<MutableComponent> entries = Lists.newArrayList(
                Component.literal("Looks like you have an incorrect number of leveling points. This may be a compatibility issue with previous releases of Relics. If you're sure something is wrong, click this button to fix it! This action cannot be undone!")
        );

        for (MutableComponent entry : entries) {
            int entryWidth = (Font.get().width(entry) / 2);

            if (entryWidth > renderWidth)
                renderWidth = Math.min(entryWidth + 2, maxWidth);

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
}
