package it.hurts.sskirillss.relics.items;

import it.hurts.sskirillss.relics.items.compat.Rarity;

/**
 * Golden Tooth: dropped by the Piglin Mask's looting. Pigmen take it as barter currency (upstream's piglin currency;
 * see {@code PiglinMaskItem}).
 */
public class GoldenToothItem extends ItemBase {
    public GoldenToothItem() {
        super(new Properties().rarity(Rarity.UNCOMMON));
    }
}
