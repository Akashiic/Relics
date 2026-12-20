package it.hurts.sskirillss.relics.client.screen.description.research.widgets;

import it.hurts.sskirillss.relics.client.compat.Font;
import com.google.common.collect.Lists;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.base.IHoverableWidget;
import it.hurts.sskirillss.relics.client.screen.base.ITickingWidget;
import it.hurts.sskirillss.relics.client.screen.description.general.widgets.base.AbstractDescriptionWidget;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionTextures;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.client.screen.description.relic.particles.ExperienceParticleData;
import it.hurts.sskirillss.relics.client.screen.description.research.AbilityResearchScreen;
import it.hurts.sskirillss.relics.client.screen.utils.ParticleStorage;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.research.PacketResearchHint;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.utils.data.AnimationData;
import it.hurts.sskirillss.relics.utils.data.GUIRenderer;
import it.hurts.sskirillss.relics.utils.data.SpriteAnchor;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.client.compat.Screen;
import net.minecraft.client.entity.EntityClientPlayerMP;
import it.hurts.sskirillss.relics.client.compat.SoundManager;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Component.MutableComponent;
import java.util.Random;

import java.awt.*;
import java.util.List;

public class HintWidget extends AbstractDescriptionWidget implements IHoverableWidget, ITickingWidget {
    private final AbilityResearchScreen screen;

    public HintWidget(int x, int y, AbilityResearchScreen screen) {
        super(x, y, 87, 22);

        this.screen = screen;
    }

    @Override
    public void onPress() {
        if (!(screen.stack.getItem() instanceof IRelicItem relic))
            return;

        var abilityData = relic.getRelicData(minecraft.thePlayer, screen.stack).getAbilitiesData().getAbilityData(screen.ability);
        var template = abilityData.getTemplate();

        if (template == null || abilityData.getResearchData().isResearched())
            return;

        int links = template.getResearchTemplate().getLinks().size();

        int requiredExperience = abilityData.getResearchData().getHintPlayerExperienceCost() * (Screen.hasShiftDown() ? links : 1);
        long experience = EntityUtils.getPlayerTotalExperience(minecraft.thePlayer);

        if (experience >= requiredExperience)
            NetworkHandler.sendToServer(new PacketResearchHint(screen.container, screen.slot, screen.ability, Screen.hasShiftDown() ? links : 1));
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;

        if (player == null || !(screen.stack.getItem() instanceof IRelicItem relic))
            return;

        PoseStack poseStack = guiGraphics.pose();

        poseStack.pushPose();

        GUIRenderer.begin(DescriptionTextures.HINT_BACKGROUND, poseStack)
                .anchor(SpriteAnchor.TOP_LEFT)
                .pos(getX(), getY() - 10)
                .end();

        if (relic.getRelicData(minecraft.thePlayer, screen.stack).getAbilitiesData().getAbilityData(screen.ability).getResearchData().isResearched()) {
            GUIRenderer.begin(DescriptionTextures.BULB_BROKEN, poseStack)
                    .anchor(SpriteAnchor.TOP_LEFT)
                    .pos(getX() + 33, getY() - 6)
                    .end();
        } else {
            if (isHovered()) {
                float color = (float) (1.025F + (Math.sin(player.ticksExisted + pPartialTick) * 0.05F));

                if (Screen.hasShiftDown())
                    GUIRenderer.begin(DescriptionTextures.BULB_BURNING, poseStack)
                            .anchor(SpriteAnchor.TOP_LEFT)
                            .pos(getX() + 33, getY() - 16)
                            .patternSize(18, 32)
                            .color(color, color, color, 1F)
                            .animation(AnimationData.construct(256, 32, 2))
                            .end();
                else
                    GUIRenderer.begin(DescriptionTextures.BULB_GLOWING, poseStack)
                            .anchor(SpriteAnchor.TOP_LEFT)
                            .pos(getX() + 33, getY() - 6)
                            .color(color, color, color, 1F)
                            .end();
            } else
                GUIRenderer.begin(DescriptionTextures.BULB, poseStack)
                        .anchor(SpriteAnchor.TOP_LEFT)
                        .pos(getX() + 33, getY() - 6)
                        .end();
        }

        if (isHovered())
            GUIRenderer.begin(DescriptionTextures.HINT_OUTLINE, poseStack)
                    .anchor(SpriteAnchor.TOP_LEFT)
                    .pos(getX() - 1, getY() - 6)
                    .end();

        poseStack.popPose();
    }

    @Override
    public void onTick() {
        if (!isHovered() || !(screen.stack.getItem() instanceof IRelicItem relic) || relic.getRelicData(minecraft.thePlayer, screen.stack).getAbilitiesData().getAbilityData(screen.ability).getResearchData().isResearched())
            return;

        Random random = minecraft.thePlayer.getRNG();

        if (minecraft.thePlayer.ticksExisted % 5 == 0) {
            ParticleStorage.addParticle(screen, new ExperienceParticleData(new Color(255, 200 + random.nextInt(50), random.nextInt(50)),
                    getX() + 34 + random.nextInt(16), getY() - 6 + random.nextInt(16), 1F + (random.nextFloat() * 0.25F), 50 + random.nextInt(50)));
        }
    }

    @Override
    public void onHovered(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (!(screen.stack.getItem() instanceof IRelicItem relic))
            return;

        PoseStack poseStack = guiGraphics.pose();

        List<Component> tooltip = Lists.newArrayList();

        int maxWidth = 150;
        int renderWidth = 0;

        var abilityData = relic.getRelicData(minecraft.thePlayer, screen.stack).getAbilitiesData().getAbilityData(screen.ability);
        var template = abilityData.getTemplate();

        if (template == null)
            return;

        int requiredExperience = abilityData.getResearchData().getHintPlayerExperienceCost() * (Screen.hasShiftDown() ? template.getResearchTemplate().getLinks().size() : 1);
        long experience = EntityUtils.getPlayerTotalExperience(minecraft.thePlayer);

        // Upstream reads relics.description.relic.status.*, keys no lang file has (the raw key showed in the hint).
        MutableComponent negativeStatus = Component.literal("✘").withStyle(EnumChatFormatting.BOLD).withColor(DescriptionUtils.NEGATIVE_COLOR(true));
        MutableComponent positiveStatus = Component.literal("✔").withStyle(EnumChatFormatting.BOLD).withColor(DescriptionUtils.POSITIVE_COLOR(true));

        List<MutableComponent> entries = Lists.newArrayList(
                Component.translatable("relics.description.researching.research.hint.description").withStyle(EnumChatFormatting.BOLD).withStyle(EnumChatFormatting.UNDERLINE),
                Component.literal(" ")
        );

        boolean hasExperience = requiredExperience <= experience;

        if (relic.getRelicData(minecraft.thePlayer, screen.stack).getAbilitiesData().getAbilityData(screen.ability).getResearchData().isResearched())
            entries.add(Component.translatable("relics.description.researching.research.hint.locked"));
        else {
            entries.add(Component.translatable("relics.description.researching.research.hint.cost", requiredExperience,
                    hasExperience ? EntityUtils.calculateExperienceLevelLoss(minecraft.thePlayer, requiredExperience) : EntityUtils.getLevelFromTotalExperience(requiredExperience),
                    hasExperience ? positiveStatus : negativeStatus));
            entries.add(Component.literal(" "));
            entries.add(Component.literal("▶ ").append(Component.translatable("relics.description.researching.research.hint.quick")));
        }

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

    @Override
    public void playDownSound(SoundManager handler) {

    }
}
