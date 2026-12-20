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
import it.hurts.sskirillss.relics.client.screen.utils.misc.ClickAnimation;
import it.hurts.sskirillss.relics.init.RelicsHotkeys;
import it.hurts.sskirillss.relics.init.RelicsSounds;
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

public class UpgradeAbilityActionWidget extends AbstractAbilityActionWidget {
    private static final int SHAKE_SWINGS = 8;
    private static final float SHAKE_SCALE = 1.2F;
    private static final float SHAKE_ROTATION = 0.3F;
    private static final double SHAKE_SEGMENT = 0.12D;

    private final ClickAnimation clickAnimation = new ClickAnimation();

    public UpgradeAbilityActionWidget(int x, int y, AbilityDescriptionScreen screen) {
        super(x, y, PacketAbilityTweak.Operation.UPGRADE, screen);
    }

    @Override
    public boolean isLocked() {
        if (!(getScreen().getStack().getItem() instanceof IRelicItem relic))
            return true;

        return !relic.getRelicData(minecraft.thePlayer, getScreen().getStack()).getAbilitiesData().getAbilityData(getAbility()).mayPlayerUpgrade();
    }

    public void shake() {
        clickAnimation.play(SHAKE_SCALE, SHAKE_ROTATION, SHAKE_SWINGS, SHAKE_SEGMENT);
    }

    @Override
    public void playDownSound(SoundManager handler) {
        if (getScreen().getStack().getItem() instanceof IRelicItem relic && !isLocked()) {
            var abilityData = relic.getRelicData(minecraft.thePlayer, getScreen().getStack()).getAbilitiesData().getAbilityData(getAbility());
            var template = abilityData.getTemplate();

            if (template == null)
                return;

            int level = abilityData.getLevel();
            int maxLevel = template.getInitialMaxLevel();

            handler.play(SimpleSoundInstance.forUI(RelicsSounds.TABLE_UPGRADE.get(), Screen.hasShiftDown() && abilityData.mayPlayerUpgrade() ? 2F : 1F + ((float) level / maxLevel)));
        }
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        if (!(getScreen().getStack().getItem() instanceof IRelicItem relic))
            return;

        var poseStack = guiGraphics.pose();

        poseStack.pushPose();

        clickAnimation.apply(poseStack, getX() + width / 2F, getY() + height / 2F);

        var isQuick = Screen.hasShiftDown() && relic.getRelicData(minecraft.thePlayer, getScreen().getStack()).getAbilitiesData().getAbilityData(getAbility()).mayPlayerUpgrade();

        var color = isQuick ? (float) (1.05F + (Math.sin((minecraft.thePlayer.ticksExisted + (getAbility().length() * 10)) * 0.5F) * 0.1F)) : 1F;

        RenderSystem.setShaderColor(color, color, color, 1F);

        GUIRenderer.begin(new ResourceLocation(Relics.MODID, "textures/gui/description/ability/upgrade_button_" + (isLocked() ? "inactive" : "active") + (isQuick ? "_quick" : "") + ".png"), poseStack)
                .anchor(SpriteAnchor.TOP_LEFT)
                .pos(this.getX(), this.getY())
                .end();

        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);

        if (this.isHovered())
            GUIRenderer.begin(DescriptionTextures.ACTION_BUTTON_OUTLINE, poseStack)
                    .anchor(SpriteAnchor.TOP_LEFT)
                    .pos(this.getX() - 1, this.getY() - 1)
                    .end();

        poseStack.popPose();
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
        var requiredExperience = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(getAbility()).getUpgradePlayerExperienceCost();
        var hasExperience = requiredExperience <= currentExperience;

        var currentLevelingPoints = relic.getRelicData(player, stack).getLevelingData().getPoints();
        var requiredLevelingPoints = relic.getRelicData(player, stack).getAbilitiesData().getAbilities().get(ability).getTemplate().getRequiredPoints();
        var hasLevelingPoints = requiredLevelingPoints <= currentLevelingPoints;

        var level = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability).getLevel();
        var maxLevel = relic.getRelicData(player, stack).getAbilitiesData().getAbilities().get(ability).getTemplate().getInitialMaxLevel();
        var isMaxLevel = level >= maxLevel;

        description.add(Component.translatable("relics.description.ability.levelup.title")
                .withStyle(EnumChatFormatting.BOLD)
                .withStyle(EnumChatFormatting.UNDERLINE));

        description.add(newLine);

        if (isMaxLevel)
            description.add(Component.translatable("relics.description.ability.levelup.max_level")
                    .withColor(DescriptionUtils.NEGATIVE_COLOR(true)));
        else {
            description.add(Component.translatable("relics.description.general.cost.title")
                    .withStyle(EnumChatFormatting.BOLD)
                    .append(Component.literal(" ")));

            var relativeLevelCost = hasExperience ? EntityUtils.calculateExperienceLevelLoss(player, requiredExperience) : EntityUtils.getLevelFromTotalExperience(requiredExperience);

            description.add(Component.literal("   ● ")
                    .append(Component.translatable("relics.description.ability.levelup.cost.entry_1", hasShiftDown ? requiredExperience + "+" : requiredExperience, hasShiftDown ? relativeLevelCost + "+" : relativeLevelCost)
                            .withColor(hasExperience ? DescriptionUtils.POSITIVE_COLOR(true) : DescriptionUtils.NEGATIVE_COLOR(true))));
            description.add(Component.literal("   ● ")
                    .append(Component.translatable("relics.description.ability.levelup.cost.entry_2", hasShiftDown ? requiredLevelingPoints + "+" : requiredLevelingPoints)
                            .withColor(hasLevelingPoints ? DescriptionUtils.POSITIVE_COLOR(true) : DescriptionUtils.NEGATIVE_COLOR(true))));

            description.add(newLine);

            description.add(Component.translatable("relics.description.ability.levelup.auto", net.minecraft.client.settings.GameSettings.getKeyDisplayString(RelicsHotkeys.RESEARCH_RELIC.getKeyCode()))
                    .withColor(DescriptionUtils.NEUTRAL_COLOR(true)));
        }

        description.add(newLine);

        if (hasShiftDown)
            description.add(Component.translatable("relics.description.ability.levelup.description")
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
