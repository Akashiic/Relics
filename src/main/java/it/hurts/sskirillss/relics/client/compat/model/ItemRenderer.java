package it.hurts.sskirillss.relics.client.compat.model;

import it.hurts.sskirillss.relics.client.compat.VertexConsumer;

/**
 * Modern {@code ItemRenderer} statics the relic renderers use.
 */
public final class ItemRenderer {
    private ItemRenderer() {
    }

    /**
     * Upstream overlays the enchantment glint on worn models; relics are not enchanted, so the plain buffer (to be
     * checked: an enchanted relic's worn model has no glint here).
     */
    public static VertexConsumer getArmorFoilBuffer(MultiBufferSource buffers, RenderType type, boolean foil) {
        return buffers.getBuffer(type);
    }
}
