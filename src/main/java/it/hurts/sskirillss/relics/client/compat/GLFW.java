package it.hurts.sskirillss.relics.client.compat;

/**
 * GLFW constants used by upstream code (values identical to GLFW, see {@link InputConstants}).
 */
public final class GLFW {
    public static final int GLFW_KEY_UNKNOWN = -1;
    public static final int GLFW_KEY_LEFT_SHIFT = InputConstants.KEY_LSHIFT;
    public static final int GLFW_KEY_LEFT_ALT = InputConstants.KEY_LALT;
    public static final int GLFW_KEY_ESCAPE = InputConstants.KEY_ESCAPE;
    public static final int GLFW_MOUSE_BUTTON_LEFT = 0;
    public static final int GLFW_MOUSE_BUTTON_RIGHT = 1;
    public static final int GLFW_MOUSE_BUTTON_MIDDLE = 2;
    public static final int GLFW_PRESS = 1;
    public static final int GLFW_RELEASE = 0;
    public static final int GLFW_REPEAT = 2;
    public static final int GLFW_MOD_SHIFT = InputConstants.MOD_SHIFT;
    public static final int GLFW_MOD_CONTROL = InputConstants.MOD_CONTROL;
    public static final int GLFW_MOD_ALT = InputConstants.MOD_ALT;

    private GLFW() {
    }
}
