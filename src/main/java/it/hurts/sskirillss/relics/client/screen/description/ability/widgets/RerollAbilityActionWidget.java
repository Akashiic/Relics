package it.hurts.sskirillss.relics.client.screen.description.ability.widgets;

import org.lwjgl.input.Keyboard;

import it.hurts.sskirillss.relics.client.compat.Window;
import it.hurts.sskirillss.relics.client.compat.Font;
import it.hurts.sskirillss.relics.client.compat.InputConstants;
import it.hurts.sskirillss.relics.client.compat.RenderSystem;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.ability.AbilityDescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.ability.widgets.base.AbstractAbilityActionWidget;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionTextures;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.init.RelicsHotkeys;
import it.hurts.sskirillss.relics.init.RelicsSounds;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.leveling.PacketAbilityTweak;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.utils.data.GUIRenderer;
import it.hurts.sskirillss.relics.utils.data.SpriteAnchor;
import net.minecraft.util.EnumChatFormatting;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.client.compat.Screen;
import it.hurts.sskirillss.relics.client.compat.SimpleSoundInstance;
import it.hurts.sskirillss.relics.client.compat.SoundManager;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Component.MutableComponent;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.client.compat.GLFW;

import java.util.ArrayList;
import java.util.List;

public class RerollAbilityActionWidget extends AbstractAbilityActionWidget {
    public RerollAbilityActionWidget(int x, int y, AbilityDescriptionScreen screen) {
        super(x, y, PacketAbilityTweak.Operation.REROLL, screen);
    }

    @Override
    public boolean isLocked() {
        if (!(getScreen().getStack().getItem() instanceof IRelicItem relic))
            return true;

        return !relic.getRelicData(minecraft.thePlayer, getScreen().getStack()).getAbilitiesData().getAbilityData(getAbility()).mayPlayerReroll();
    }

    @Override
    public void playDownSound(SoundManager handler) {
        var player = minecraft.thePlayer;
        var stack = getScreen().getStack();

        if (isLocked() || !(stack.getItem() instanceof IRelicItem relic))
            return;

        var abilityData = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(getAbility());

        if (abilityData.calculateQuality() == abilityData.getMaxQuality() && !Screen.hasShiftDown())
            return;

        handler.play(SimpleSoundInstance.forUI(RelicsSounds.TABLE_REROLL.get(), 1F));
    }

    @Override
    public List<MutableComponent> buildDescription() {
        var description = super.buildDescription();

        var player = this.minecraft.thePlayer;
        var stack = this.getScreen().getStack();
        var relic = (IRelicItem) stack.getItem();

        // isDown handles unbound (0) and mouse buttons (negative codes), which Keyboard.isKeyDown would throw on.
        var hasShiftDown = RelicsHotkeys.RESEARCH_RELIC.isDown();

        var newLine = Component.literal(" ");

        var currentExperience = EntityUtils.getPlayerTotalExperience(player);
        var abilityData = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(getAbility());
        var requiredExperience = abilityData.getRerollPlayerExperienceCost();
        var hasExperience = requiredExperience <= currentExperience;

        var quality = abilityData.calculateQuality();
        var maxQuality = abilityData.getMaxQuality();

        var isMaxQuality = quality >= maxQuality;

        description.add(Component.translatable("relics.description.ability.reroll.title")
                .withStyle(EnumChatFormatting.BOLD)
                .withStyle(EnumChatFormatting.UNDERLINE));

        description.add(newLine);

        description.add(Component.translatable("relics.description.general.cost.title")
                .append(Component.literal(":"))
                .withStyle(EnumChatFormatting.BOLD)
                .withStyle(EnumChatFormatting.UNDERLINE));

        var relativeLevelCost = hasExperience ? EntityUtils.calculateExperienceLevelLoss(player, requiredExperience) : EntityUtils.getLevelFromTotalExperience(requiredExperience);

        description.add(Component.literal("   ● ")
                .append(Component.translatable("relics.description.ability.reroll.cost.entry_1", !isMaxQuality && hasShiftDown ? (requiredExperience + "+") : requiredExperience, !isMaxQuality && hasShiftDown ? (relativeLevelCost + "+") : relativeLevelCost)
                        .withColor(hasExperience ? DescriptionUtils.POSITIVE_COLOR(true) : DescriptionUtils.NEGATIVE_COLOR(true))));

        description.add(newLine);

        if (isMaxQuality)
            description.add(Component.translatable("relics.description.ability.reroll.max_quality", net.minecraft.client.settings.GameSettings.getKeyDisplayString(RelicsHotkeys.RESEARCH_RELIC.getKeyCode()))
                    .withColor(DescriptionUtils.NEGATIVE_COLOR(true)));
        else
            description.add(Component.translatable("relics.description.ability.reroll.auto", net.minecraft.client.settings.GameSettings.getKeyDisplayString(RelicsHotkeys.RESEARCH_RELIC.getKeyCode()))
                    .withColor(DescriptionUtils.NEUTRAL_COLOR(true)));

        description.add(newLine);

        if (hasShiftDown)
            description.add(Component.translatable("relics.description.ability.reroll.description")
                    .withStyle(EnumChatFormatting.ITALIC));
        else
            description.add(Component.translatable("relics.general.hold_shift", net.minecraft.client.settings.GameSettings.getKeyDisplayString(RelicsHotkeys.RESEARCH_RELIC.getKeyCode())));

        return description;
    }

    @Override
    public void onPress() {
        var player = minecraft.thePlayer;
        var stack = getScreen().getStack();

        if (isLocked() || !(getScreen().getStack().getItem() instanceof IRelicItem relic))
            return;

        var abilityData = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(getAbility());
        boolean hasWarning = abilityData.calculateQuality() == abilityData.getMaxQuality();

        if (hasWarning && !Screen.hasShiftDown())
            return;

        NetworkHandler.sendToServer(new PacketAbilityTweak(getScreen().getContainer(), getScreen().getSlot(), getAbility(), PacketAbilityTweak.Operation.REROLL, !hasWarning && Screen.hasShiftDown()));
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        var player = minecraft.thePlayer;
        var stack = getScreen().getStack();

        if (!(getScreen().getStack().getItem() instanceof IRelicItem relic))
            return;

        var poseStack = guiGraphics.pose();

        var abilityData = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(getAbility());
        var isWarning = abilityData.calculateQuality() == abilityData.getMaxQuality();
        var isQuick = Screen.hasShiftDown() && abilityData.mayPlayerReroll();

        var color = (isWarning && Screen.hasShiftDown()) || isQuick ? (float) (1.05F + (Math.sin((player.ticksExisted + (getAbility().length() * 10)) * 0.5F) * 0.1F)) : 1F;

        RenderSystem.setShaderColor(color, color, color, 1F);

        GUIRenderer.begin(new ResourceLocation(Relics.MODID, "textures/gui/description/ability/reroll_button_" + (isLocked() ? "inactive" : "active" + (isWarning ? "_warning" : isQuick ? "_quick" : "")) + ".png"), poseStack)
                .anchor(SpriteAnchor.TOP_LEFT)
                .pos(this.getX(), this.getY())
                .end();

        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);

        if (this.isHovered())
            GUIRenderer.begin(DescriptionTextures.ACTION_BUTTON_OUTLINE, poseStack)
                    .anchor(SpriteAnchor.TOP_LEFT)
                    .pos(this.getX() - 1, this.getY() - 1)
                    .end();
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
