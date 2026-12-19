package it.hurts.sskirillss.relics.items.compat;

import net.minecraft.item.EnumRarity;

/**
 * Modern {@code Rarity} over 1.7.10's {@link EnumRarity}.
 */
public enum Rarity {
    COMMON(EnumRarity.common),
    UNCOMMON(EnumRarity.uncommon),
    RARE(EnumRarity.rare),
    EPIC(EnumRarity.epic);

    private final EnumRarity legacy;

    Rarity(EnumRarity legacy) {
        this.legacy = legacy;
    }

    public EnumRarity legacy() {
        return legacy;
    }
}
