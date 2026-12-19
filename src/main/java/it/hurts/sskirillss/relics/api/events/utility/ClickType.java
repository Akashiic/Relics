package it.hurts.sskirillss.relics.api.events.utility;

/**
 * Modern click types; ordinals match the 1.7.10 {@code Container#slotClick} "mode" argument.
 */
public enum ClickType {
    PICKUP,
    QUICK_MOVE,
    SWAP,
    CLONE,
    THROW,
    QUICK_CRAFT,
    PICKUP_ALL;

    public static ClickType byMode(int mode) {
        var values = values();

        return mode >= 0 && mode < values.length ? values[mode] : PICKUP;
    }
}
