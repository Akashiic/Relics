package it.hurts.sskirillss.relics.client.screen.description.general.widgets;

import it.hurts.sskirillss.relics.utils.mc.LinkUtils;
import it.hurts.sskirillss.relics.client.compat.Font;
import com.google.common.collect.Lists;
import it.hurts.sskirillss.relics.client.compat.RenderSystem;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IDocsEntry;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.base.IHoverableWidget;
import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.general.widgets.base.AbstractDescriptionWidget;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.utils.data.GUIRenderer;
import it.hurts.sskirillss.relics.utils.data.SpriteAnchor;
import lombok.Getter;
import net.minecraft.util.EnumChatFormatting;
import it.hurts.sskirillss.relics.client.compat.Util;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Component.MutableComponent;
import net.minecraft.util.ResourceLocation;

import java.util.List;

public class DocumentationWidget extends AbstractDescriptionWidget implements IHoverableWidget {
    @Getter
    private final DescriptionScreen screen;

    public DocumentationWidget(int x, int y, DescriptionScreen screen) {
        super(x, y, 14, 14);

        this.screen = screen;
    }

    @Override
    public void onPress() {
        var stack = this.screen.getStack();

        if (!(stack.getItem() instanceof IDocsEntry entry))
            return;

        var uri = entry.getURI(Minecraft.getMinecraft().thePlayer, stack);

        if (uri == null)
            return;

        LinkUtils.open(uri);
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        var player = minecraft.thePlayer;

        if (player == null)
            return;

        var poseStack = guiGraphics.pose();

        poseStack.pushPose();

        var color = (float) (1.05F + (Math.sin((player.ticksExisted + partialTick + 20F) * 0.2F) * 0.1F));

        poseStack.translate(this.getX() + Math.sin((player.ticksExisted + partialTick) * 0.075F), this.getY() + Math.cos((player.ticksExisted + partialTick) * 0.075F) * 0.5F, 100);

        GUIRenderer.begin(new ResourceLocation(Relics.MODID, "textures/gui/description/general/documentation.png"), poseStack)
                .anchor(SpriteAnchor.TOP_LEFT)
                .color(color, color, color, 1F)
                .end();

        if (this.isHovered())
            GUIRenderer.begin(new ResourceLocation(Relics.MODID, "textures/gui/description/general/documentation_outline.png"), poseStack)
                    .anchor(SpriteAnchor.TOP_LEFT)
                    .pos(-1, -1)
                    .end();

        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);

        poseStack.popPose();
    }

    @Override
    public void onHovered(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        PoseStack poseStack = guiGraphics.pose();

        List<Component> tooltip = Lists.newArrayList();

        var maxWidth = 170;
        var renderWidth = 0;

        List<MutableComponent> entries = Lists.newArrayList(
                Component.translatable("relics.description.researching.general.documentation.title").withStyle(EnumChatFormatting.BOLD, EnumChatFormatting.UNDERLINE),
                Component.literal(" "),
                Component.translatable("relics.description.researching.general.documentation.description")
        );

        for (var entry : entries) {
            int entryWidth = (Font.get().width(entry) / 2);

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
}