package it.hurts.sskirillss.relics.client.compat;

/**
 * Modern {@code GuiEventListener} (key codes are GLFW, see {@link InputConstants}).
 */
public interface GuiEventListener {
    default boolean mouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }

    default boolean mouseReleased(double mouseX, double mouseY, int button) {
        return false;
    }

    default boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return false;
    }

    default boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return false;
    }

    default void mouseMoved(double mouseX, double mouseY) {
    }

    default boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    default boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    default boolean charTyped(char codePoint, int modifiers) {
        return false;
    }

    default boolean isMouseOver(double mouseX, double mouseY) {
        return false;
    }

    default void setFocused(boolean focused) {
    }

    default boolean isFocused() {
        return false;
    }
}
