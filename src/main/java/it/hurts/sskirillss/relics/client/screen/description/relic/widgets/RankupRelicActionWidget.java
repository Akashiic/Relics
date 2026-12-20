package it.hurts.sskirillss.relics.client.screen.description.relic.widgets;

import org.lwjgl.input.Keyboard;

import it.hurts.sskirillss.relics.client.compat.Window;
import it.hurts.sskirillss.relics.client.compat.Font;
import it.hurts.sskirillss.relics.client.compat.InputConstants;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.client.screen.description.relic.RelicDescriptionScreen;
import it.hurts.sskirillss.relics.init.RelicsHotkeys;
import it.hurts.sskirillss.relics.init.RelicsSounds;
import it.hurts.sskirillss.relics.network.packets.leveling.PacketRelicTweak;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import net.minecraft.util.EnumChatFormatting;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.client.compat.SimpleSoundInstance;
import it.hurts.sskirillss.relics.client.compat.SoundManager;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Component.MutableComponent;
import it.hurts.sskirillss.relics.client.compat.GLFW;

import java.util.ArrayList;
import java.util.List;

public class RankupRelicActionWidget extends AbstractRelicActionWidget {
    public RankupRelicActionWidget(int x, int y, RelicDescriptionScreen screen) {
        super(x, y, PacketRelicTweak.Operation.RANKUP, screen);
    }

    @Override
    public boolean isLocked() {
        return !(getScreen().getStack().getItem() instanceof IRelicItem relic) || !relic.getRelicData(minecraft.thePlayer, getScreen().getStack()).getLevelingData().mayPlayerRankup();
    }

    @Override
    public void playDownSound(SoundManager handler) {
        if (!isLocked())
            handler.play(SimpleSoundInstance.forUI(RelicsSounds.TABLE_REROLL.get(), 1F));
    }

    @Override
    public void onTick() {
        super.onTick();
    }

    @Override
    public List<MutableComponent> buildDescription() {
        var description = super.buildDescription();

        var player = this.minecraft.thePlayer;
        var stack = this.getScreen().getStack();
        var relic = (IRelicItem) stack.getItem();

        var rank = relic.getRelicData(player, stack).getLevelingData().getRank();
        var maxRank = relic.getRelicData(player, stack).getLevelingData().getTemplate().getMaxRank();
        var isMaxRank = rank >= maxRank;

        var level = relic.getRelicData(player, stack).getLevelingData().getLevel();
        var maxLevel = relic.getRelicData(player, stack).calculateMaxLevel();
        var isMaxLevel = level >= maxLevel;

        var levelingData = relic.getRelicData(player, stack).getLevelingData();

        var currentExperience = EntityUtils.getPlayerTotalExperience(player);
        var requiredExperience = levelingData.getRankupPlayerExperienceCost();
        var hasExperience = requiredExperience <= currentExperience;

        // isDown handles unbound (0) and mouse buttons (negative codes), which Keyboard.isKeyDown would throw on.
        var hasShiftDown = RelicsHotkeys.RESEARCH_RELIC.isDown();

        var newLine = Component.literal(" ");

        description.add(Component.translatable("relics.description.relic.rankup.title")
                .withStyle(EnumChatFormatting.BOLD)
                .withStyle(EnumChatFormatting.UNDERLINE));

        description.add(newLine);

        if (!isMaxRank) {
            description.add(Component.translatable("relics.description.general.cost.title")
                    .append(Component.literal(":"))
                    .withStyle(EnumChatFormatting.BOLD)
                    .withStyle(EnumChatFormatting.UNDERLINE));

            description.add(Component.literal("   ● ")
                    .append(Component.translatable("relics.description.relic.rankup.cost.entry_1", maxLevel)
                            .withColor(isMaxLevel ? DescriptionUtils.POSITIVE_COLOR(true) : DescriptionUtils.NEGATIVE_COLOR(true))));

            var relativeLevelCost = hasExperience ? EntityUtils.calculateExperienceLevelLoss(player, requiredExperience) : EntityUtils.getLevelFromTotalExperience(requiredExperience);

            description.add(Component.literal("   ● ")
                    .append(Component.translatable("relics.description.relic.rankup.cost.entry_2", hasShiftDown ? requiredExperience + "+" : requiredExperience, hasShiftDown ? relativeLevelCost + "+" : relativeLevelCost)
                            .withColor(hasExperience ? DescriptionUtils.POSITIVE_COLOR(true) : DescriptionUtils.NEGATIVE_COLOR(true))));
        } else
            description.add(Component.empty()
                    .append(Component.translatable("relics.description.relic.rankup.max_rank", maxLevel)
                            .withColor(DescriptionUtils.NEGATIVE_COLOR(true))));

        description.add(newLine);

        if (hasShiftDown)
            description.add(Component.translatable("relics.description.relic.rankup.description")
                    .withStyle(EnumChatFormatting.ITALIC));
        else
            description.add(Component.translatable("relics.general.hold_shift", net.minecraft.client.settings.GameSettings.getKeyDisplayString(RelicsHotkeys.RESEARCH_RELIC.getKeyCode())));

        return description;
    }

    @Override
    public void onHovered(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        List<Component> tooltip = new ArrayList<>();

        var poseStack = guiGraphics.pose();

        int maxWidth = 150;
        int renderWidth = 0;

        for (var entry : this.buildDescription()) {
            var entryWidth = (Font.get().width(entry) + 4) / 2;

            if (entryWidth > renderWidth)
                renderWidth = Math.min(entryWidth, maxWidth);

            tooltip.addAll(Font.get().split(entry, maxWidth * 2));
        }

        var height = Math.round(tooltip.size() * 5F);

        var renderX = getX() + width + 1;
        var renderY = mouseY - (height / 2) - 9;

        DescriptionUtils.drawTooltipBackground(guiGraphics, renderWidth, height, renderX, renderY);

        var yOff = 0;

        poseStack.scale(0.5F, 0.5F, 0.5F);

        for (Component entry : tooltip) {
            guiGraphics.drawString(Font.get(), entry, (renderX + 10) * 2, (renderY + 9 + yOff) * 2, DescriptionUtils.TEXT_COLOR, false);

            yOff += 5;
        }

        poseStack.scale(1F, 1F, 1F);
    }
}