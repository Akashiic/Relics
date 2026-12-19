package it.hurts.sskirillss.relics.client.compat;

/**
 * Vanilla sound names used by upstream UI code.
 */
public final class SoundEvents {
    public static final String UI_BUTTON_CLICK = "gui.button.press";
    public static final String EXPERIENCE_ORB_PICKUP = "random.orb";
    public static final String PLAYER_LEVELUP = "random.levelup";
    public static final String NOTE_BLOCK_PLING = "note.pling";
    public static final String NOTE_BLOCK_HAT = "note.hat";
    public static final String ITEM_BREAK = "random.break";
    public static final String ANVIL_USE = "random.anvil_use";
    // No shulkers in 1.7.10: a glass crack for the orb popping.
    public static final String SHULKER_BULLET_HURT = "random.glass";

    private SoundEvents() {
    }
}
