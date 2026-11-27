package it.hurts.sskirillss.relics.client.compat;

import it.hurts.sskirillss.relics.utils.mc.Component;

/**
 * Modern {@code AbstractButton}: a widget that runs {@link #onPress()} when clicked (or Enter/Space when focused).
 */
public abstract class AbstractButton extends AbstractWidget {
    public AbstractButton(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    public abstract void onPress();

    @Override
    public void onClick(double mouseX, double mouseY) {
        this.onPress();
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!this.active || !this.visible || !this.isFocused())
            return false;

        if (keyCode != InputConstants.KEY_RETURN && keyCode != InputConstants.KEY_SPACE && keyCode != 335)
            return false;

        this.playDownSound(SoundManager.get());
        this.onPress();

        return true;
    }
}
