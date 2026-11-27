package it.hurts.sskirillss.relics.client.compat;

import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * Modern {@code KeyMapping} on a 1.7.10 {@link KeyBinding}. Key codes given to the constructor are LWJGL 2 codes;
 * {@link #matches} compares GLFW codes (as modern screens pass them).
 */
public class KeyMapping extends KeyBinding {
    public KeyMapping(String description, int lwjglKey, String category) {
        super(description, lwjglKey, category);
    }

    public boolean isDown() {
        int code = getKeyCode();

        if (code == 0)
            return false;

        // Also works while a screen is open (vanilla only tracks key bindings in game).
        return code < 0 ? Mouse.isButtonDown(code + 100) : Keyboard.isKeyDown(code);
    }

    public boolean consumeClick() {
        return isPressed();
    }

    public boolean matches(int glfwKey, int scanCode) {
        int code = getKeyCode();

        return code > 0 && (code == scanCode || InputConstants.toGlfw(code) == glfwKey);
    }

    public boolean matchesMouse(int button) {
        return getKeyCode() == button - 100;
    }

    public boolean isUnbound() {
        return getKeyCode() == 0;
    }
}
