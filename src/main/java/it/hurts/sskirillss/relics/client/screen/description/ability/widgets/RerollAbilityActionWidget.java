package it.hurts.sskirillss.relics.client.screen.description.ability.widgets;

import it.hurts.sskirillss.relics.client.compat.Font;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.base.IHoverableWidget;
import it.hurts.sskirillss.relics.client.screen.description.ability.AbilityDescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.general.widgets.base.AbstractDescriptionWidget;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionTextures;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.init.RelicsHotkeys;
import it.hurts.sskirillss.relics.init.RelicsSounds;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.leveling.C2SRerollAbility;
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

import java.util.ArrayList;
import java.util.List;

public class RerollAbilityActionWidget extends AbstractDescriptionWidget implements IHoverableWidget {
    private final AbilityDescriptionScreen screen;

    public RerollAbilityActionWidget(int x, int y, AbilityDescriptionScreen screen) {
        super(x, y, 14, 14);

        this.screen = screen;
    }

    @Override
    public boolean isLocked() {
        if (DescriptionUtils.getEditableRelicSlot(minecraft.thePlayer, screen.getContainer(), screen.getSlot()) == null
                || !(screen.getStack().getItem() instanceof IRelicItem relic))
            return true;

        return !relic.getRelicData(minecraft.thePlayer, screen.getStack()).getAbilitiesData().getAbilityData(screen.getSelectedAbility()).mayPlayerReroll();
    }

    @Override
    public void playDownSound(SoundManager handler) {
        var player = minecraft.thePlayer;
        var stack = screen.getStack();

        if (isLocked() || !(stack.getItem() instanceof IRelicItem relic))
            return;

        var abilityData = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(screen.getSelectedAbility());

        if (abilityData.isMaxQuality() && !Screen.hasShiftDown())
            return;

        handler.play(SimpleSoundInstance.forUI(RelicsSounds.TABLE_REROLL.get(), 1F));
    }

    public List<MutableComponent> buildDescription() {
        var description = new ArrayList<MutableComponent>();

        var player = this.minecraft.thePlayer;
        var stack = screen.getStack();
        var relic = (IRelicItem) stack.getItem();

        var newLine = Component.literal(" ");

        var currentExperience = EntityUtils.getPlayerTotalExperience(player);
        var abilityData = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(screen.getSelectedAbility());
        var requiredExperience = abilityData.getRerollPlayerExperienceCost();
        var hasExperience = requiredExperience <= currentExperience;

        var isMaxQuality = abilityData.isMaxQuality();
        var quick = !isMaxQuality && Screen.hasShiftDown();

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
                .append(Component.translatable("relics.description.ability.reroll.cost.entry_1", quick ? (requiredExperience + "+") : requiredExperience, quick ? (relativeLevelCost + "+") : relativeLevelCost)
                        .withColor(hasExperience ? DescriptionUtils.POSITIVE_COLOR(true) : DescriptionUtils.NEGATIVE_COLOR(true))));

        description.add(newLine);

        if (isMaxQuality)
            description.add(Component.translatable("relics.description.ability.reroll.max_quality", net.minecraft.client.settings.GameSettings.getKeyDisplayString(RelicsHotkeys.RESEARCH_RELIC.getKeyCode()))
                    .withColor(DescriptionUtils.NEGATIVE_COLOR(true)));
        else
            description.add(Component.translatable("relics.description.ability.reroll.auto", net.minecraft.client.settings.GameSettings.getKeyDisplayString(RelicsHotkeys.RESEARCH_RELIC.getKeyCode()))
                    .withColor(DescriptionUtils.NEUTRAL_COLOR(true)));

        description.add(newLine);

        if (RelicsHotkeys.isHeld(RelicsHotkeys.RESEARCH_RELIC))
            description.add(Component.translatable("relics.description.ability.reroll.description")
                    .withStyle(EnumChatFormatting.ITALIC));
        else
            description.add(Component.translatable("relics.general.hold_shift", net.minecraft.client.settings.GameSettings.getKeyDisplayString(RelicsHotkeys.RESEARCH_RELIC.getKeyCode())));

        return description;
    }

    @Override
    public void onPress() {
        var player = minecraft.thePlayer;
        var stack = screen.getStack();

        if (isLocked() || !(stack != null && stack.getItem() instanceof IRelicItem relic))
            return;

        var ability = screen.getSelectedAbility();
        var abilityData = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability);
        var hasWarning = abilityData.isMaxQuality();

        if (hasWarning && !Screen.hasShiftDown())
            return;

        NetworkHandler.sendToServer(new C2SRerollAbility(screen.getContainer(), screen.getSlot(), stack.getItem(), ability, hasWarning, Screen.hasShiftDown()));
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        var player = minecraft.thePlayer;
        var stack = screen.getStack();

        if (!(stack != null && stack.getItem() instanceof IRelicItem relic))
            return;

        var poseStack = guiGraphics.pose();

        var abilityData = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(screen.getSelectedAbility());
        var isWarning = abilityData.isMaxQuality();
        var locked = isLocked();
        var isQuick = Screen.hasShiftDown() && !locked;

        var color = isQuick ? (float) (1.05F + (Math.sin((player.ticksExisted + (screen.getSelectedAbility().length() * 10)) * 0.5F) * 0.1F)) : 1F;

        GUIRenderer.begin(new ResourceLocation(Relics.MODID, "textures/gui/description/ability/reroll_button_" + (locked ? "inactive" : "active" + (isWarning ? "_warning" : isQuick ? "_quick" : "")) + ".png"), poseStack)
                .anchor(SpriteAnchor.TOP_LEFT)
                .color(color, color, color, 1F)
                .pos(this.getX(), this.getY())
                .end();

        if (this.isHovered())
            GUIRenderer.begin(DescriptionTextures.ACTION_BUTTON_OUTLINE, poseStack)
                    .anchor(SpriteAnchor.TOP_LEFT)
                    .pos(this.getX() - 1, this.getY() - 1)
                    .end();
    }

    @Override
    public void onHovered(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        DescriptionUtils.drawActionTooltip(guiGraphics, Font.get(), buildDescription(), getX() + width + 1, mouseY);
    }
}
