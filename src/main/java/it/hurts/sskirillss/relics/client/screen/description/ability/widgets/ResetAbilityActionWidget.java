package it.hurts.sskirillss.relics.client.screen.description.ability.widgets;

import org.lwjgl.input.Keyboard;

import it.hurts.sskirillss.relics.client.compat.Window;
import it.hurts.sskirillss.relics.client.compat.Font;
import it.hurts.sskirillss.relics.client.compat.InputConstants;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.ability.AbilityDescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.ability.widgets.base.AbstractAbilityActionWidget;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.init.RelicsHotkeys;
import it.hurts.sskirillss.relics.init.RelicsSounds;
import it.hurts.sskirillss.relics.network.packets.leveling.PacketAbilityTweak;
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

public class ResetAbilityActionWidget extends AbstractAbilityActionWidget {
    public ResetAbilityActionWidget(int x, int y, AbilityDescriptionScreen screen) {
        super(x, y, PacketAbilityTweak.Operation.RESET, screen);
    }

    @Override
    public boolean isLocked() {
        if (!(getScreen().getStack().getItem() instanceof IRelicItem relic))
            return true;

        return !relic.getRelicData(minecraft.thePlayer, getScreen().getStack()).getAbilitiesData().getAbilityData(getAbility()).mayPlayerReset();
    }

    @Override
    public void playDownSound(SoundManager handler) {
        if (!isLocked())
            handler.play(SimpleSoundInstance.forUI(RelicsSounds.TABLE_RESET.get(), 1F));
    }

    @Override
    public List<MutableComponent> buildDescription() {
        var description = super.buildDescription();

        var screen = this.getScreen();

        var player = this.minecraft.thePlayer;
        var stack = this.getScreen().getStack();
        var relic = (IRelicItem) stack.getItem();
        var ability = screen.getSelectedAbility();

        // isDown handles unbound (0) and mouse buttons (negative codes), which Keyboard.isKeyDown would throw on.
        var hasShiftDown = RelicsHotkeys.RESEARCH_RELIC.isDown();

        var newLine = Component.literal(" ");

        var currentExperience = EntityUtils.getPlayerTotalExperience(player);
        var requiredExperience = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(getAbility()).getResetPlayerExperienceCost();
        var hasExperience = requiredExperience <= currentExperience;

        var level = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability).getLevel();
        var isMinLevel = level <= 0;

        description.add(Component.translatable("relics.description.ability.reset.title")
                .append(Component.literal(":"))
                .withStyle(EnumChatFormatting.BOLD)
                .withStyle(EnumChatFormatting.UNDERLINE));

        description.add(newLine);

        if (isMinLevel)
            description.add(Component.translatable("relics.description.ability.reset.min_level")
                    .withColor(DescriptionUtils.NEGATIVE_COLOR(true)));
        else {
            description.add(Component.translatable("relics.description.general.cost.title")
                    .withStyle(EnumChatFormatting.BOLD)
                    .append(Component.literal(" ")));

            description.add(Component.literal("   ● ")
                    .append(Component.translatable("relics.description.ability.reset.cost.entry_1", requiredExperience, (hasExperience ? EntityUtils.calculateExperienceLevelLoss(player, requiredExperience) : EntityUtils.getLevelFromTotalExperience(requiredExperience)))
                            .withColor(hasExperience ? DescriptionUtils.POSITIVE_COLOR(true) : DescriptionUtils.NEGATIVE_COLOR(true))));
        }
        description.add(newLine);

        if (hasShiftDown)
            description.add(Component.translatable("relics.description.ability.reset.description")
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
