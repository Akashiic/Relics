package it.hurts.sskirillss.relics.utils;

import net.minecraft.entity.EntityLivingBase;

/**
 * Where a wearable relic is equipped (mirrors the Curios {@code SlotContext} used upstream).
 *
 * @param identifier Baubles Expanded slot type (e.g. {@code ring}, {@code feet})
 * @param entity     the wearer
 * @param index      Baubles inventory slot index
 */
public record SlotContext(String identifier, EntityLivingBase entity, int index) {
    /**
     * Baubles has no per-slot "hide cosmetic" toggle, so every worn relic is visible.
     */
    public boolean visible() {
        return true;
    }
}
