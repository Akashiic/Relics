package it.hurts.sskirillss.relics.client.compat.model;

import net.minecraft.client.model.ModelBiped;

/**
 * Modern {@code RenderLayerParent}: the renderer a worn relic is drawn on; here, the wearer's 1.7.10 biped model.
 */
public interface RenderLayerParent {
    ModelBiped getModel();
}
