package it.hurts.sskirillss.relics.client.screen.description.general.widgets.base;

import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.client.compat.AbstractButton;
import it.hurts.sskirillss.relics.client.compat.NarrationElementOutput;
import it.hurts.sskirillss.relics.client.compat.SimpleSoundInstance;
import it.hurts.sskirillss.relics.client.compat.SoundManager;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.client.compat.SoundEvents;

public class AbstractDescriptionWidget extends AbstractButton {
    public final Minecraft minecraft = Minecraft.getMinecraft();

    public AbstractDescriptionWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
    }

    public boolean isLocked() {
        return false;
    }

    @Override
    public void onPress() {

    }

    @Override
    public void playDownSound(SoundManager handler) {
        if (!isLocked())
            handler.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1F));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {

    }
}
