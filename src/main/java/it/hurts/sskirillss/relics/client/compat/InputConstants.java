package it.hurts.sskirillss.relics.client.compat;

import org.lwjgl.input.Keyboard;

import java.util.HashMap;
import java.util.Map;

/**
 * GLFW key codes (what modern code compares against) and the translation from LWJGL 2 key codes.
 */
public final class InputConstants {
    public static final int KEY_SPACE = 32;
    public static final int KEY_0 = 48;
    public static final int KEY_A = 65;
    public static final int KEY_Z = 90;
    public static final int KEY_ESCAPE = 256;
    public static final int KEY_RETURN = 257;
    public static final int KEY_TAB = 258;
    public static final int KEY_BACKSPACE = 259;
    public static final int KEY_DELETE = 261;
    public static final int KEY_RIGHT = 262;
    public static final int KEY_LEFT = 263;
    public static final int KEY_DOWN = 264;
    public static final int KEY_UP = 265;
    public static final int KEY_PAGEUP = 266;
    public static final int KEY_PAGEDOWN = 267;
    public static final int KEY_HOME = 268;
    public static final int KEY_END = 269;
    public static final int KEY_F1 = 290;
    public static final int KEY_LSHIFT = 340;
    public static final int KEY_LCONTROL = 341;
    public static final int KEY_LALT = 342;
    public static final int KEY_RSHIFT = 344;
    public static final int KEY_RCONTROL = 345;
    public static final int KEY_RALT = 346;

    public static final int MOD_SHIFT = 1;
    public static final int MOD_CONTROL = 2;
    public static final int MOD_ALT = 4;

    private static final Map<Integer, Integer> LWJGL_TO_GLFW = new HashMap<>();

    static {
        LWJGL_TO_GLFW.put(Keyboard.KEY_SPACE, KEY_SPACE);
        LWJGL_TO_GLFW.put(Keyboard.KEY_ESCAPE, KEY_ESCAPE);
        LWJGL_TO_GLFW.put(Keyboard.KEY_RETURN, KEY_RETURN);
        LWJGL_TO_GLFW.put(Keyboard.KEY_NUMPADENTER, 335);
        LWJGL_TO_GLFW.put(Keyboard.KEY_TAB, KEY_TAB);
        LWJGL_TO_GLFW.put(Keyboard.KEY_BACK, KEY_BACKSPACE);
        LWJGL_TO_GLFW.put(Keyboard.KEY_DELETE, KEY_DELETE);
        LWJGL_TO_GLFW.put(Keyboard.KEY_RIGHT, KEY_RIGHT);
        LWJGL_TO_GLFW.put(Keyboard.KEY_LEFT, KEY_LEFT);
        LWJGL_TO_GLFW.put(Keyboard.KEY_DOWN, KEY_DOWN);
        LWJGL_TO_GLFW.put(Keyboard.KEY_UP, KEY_UP);
        LWJGL_TO_GLFW.put(Keyboard.KEY_PRIOR, KEY_PAGEUP);
        LWJGL_TO_GLFW.put(Keyboard.KEY_NEXT, KEY_PAGEDOWN);
        LWJGL_TO_GLFW.put(Keyboard.KEY_HOME, KEY_HOME);
        LWJGL_TO_GLFW.put(Keyboard.KEY_END, KEY_END);
        LWJGL_TO_GLFW.put(Keyboard.KEY_LSHIFT, KEY_LSHIFT);
        LWJGL_TO_GLFW.put(Keyboard.KEY_RSHIFT, KEY_RSHIFT);
        LWJGL_TO_GLFW.put(Keyboard.KEY_LCONTROL, KEY_LCONTROL);
        LWJGL_TO_GLFW.put(Keyboard.KEY_RCONTROL, KEY_RCONTROL);
        LWJGL_TO_GLFW.put(Keyboard.KEY_LMENU, KEY_LALT);
        LWJGL_TO_GLFW.put(Keyboard.KEY_RMENU, KEY_RALT);

        int[] letters = {Keyboard.KEY_A, Keyboard.KEY_B, Keyboard.KEY_C, Keyboard.KEY_D, Keyboard.KEY_E, Keyboard.KEY_F, Keyboard.KEY_G,
                Keyboard.KEY_H, Keyboard.KEY_I, Keyboard.KEY_J, Keyboard.KEY_K, Keyboard.KEY_L, Keyboard.KEY_M, Keyboard.KEY_N,
                Keyboard.KEY_O, Keyboard.KEY_P, Keyboard.KEY_Q, Keyboard.KEY_R, Keyboard.KEY_S, Keyboard.KEY_T, Keyboard.KEY_U,
                Keyboard.KEY_V, Keyboard.KEY_W, Keyboard.KEY_X, Keyboard.KEY_Y, Keyboard.KEY_Z};

        for (int i = 0; i < letters.length; i++)
            LWJGL_TO_GLFW.put(letters[i], KEY_A + i);

        int[] digits = {Keyboard.KEY_0, Keyboard.KEY_1, Keyboard.KEY_2, Keyboard.KEY_3, Keyboard.KEY_4, Keyboard.KEY_5, Keyboard.KEY_6,
                Keyboard.KEY_7, Keyboard.KEY_8, Keyboard.KEY_9};

        for (int i = 0; i < digits.length; i++)
            LWJGL_TO_GLFW.put(digits[i], KEY_0 + i);

        int[] functions = {Keyboard.KEY_F1, Keyboard.KEY_F2, Keyboard.KEY_F3, Keyboard.KEY_F4, Keyboard.KEY_F5, Keyboard.KEY_F6,
                Keyboard.KEY_F7, Keyboard.KEY_F8, Keyboard.KEY_F9, Keyboard.KEY_F10, Keyboard.KEY_F11, Keyboard.KEY_F12};

        for (int i = 0; i < functions.length; i++)
            LWJGL_TO_GLFW.put(functions[i], KEY_F1 + i);
    }

    private InputConstants() {
    }

    public static int toGlfw(int lwjglKey) {
        return LWJGL_TO_GLFW.getOrDefault(lwjglKey, -1);
    }

    public static int currentModifiers() {
        int mods = 0;

        if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT))
            mods |= MOD_SHIFT;

        if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL))
            mods |= MOD_CONTROL;

        if (Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU))
            mods |= MOD_ALT;

        return mods;
    }
}
