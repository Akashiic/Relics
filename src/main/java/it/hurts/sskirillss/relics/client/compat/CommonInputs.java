package it.hurts.sskirillss.relics.client.compat;

/**
 * Modern {@code CommonInputs}: the keys that press a focused button (GLFW codes, as {@link Screen#keyPressed} gets them).
 */
public final class CommonInputs {
    public static final int KEY_NUMPADENTER = 335;

    private CommonInputs() {
    }

    public static boolean selected(int keyCode) {
        return keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_SPACE || keyCode == KEY_NUMPADENTER;
    }
}
