package it.hurts.sskirillss.relics.client.compat.model;

import net.minecraft.util.ResourceLocation;

/**
 * Modern {@code ModelLayerLocation}: the key of a registered {@link LayerDefinition}.
 */
public final class ModelLayerLocation {
    private final ResourceLocation model;
    private final String layer;

    public ModelLayerLocation(ResourceLocation model, String layer) {
        this.model = model;
        this.layer = layer;
    }

    public ResourceLocation getModel() {
        return model;
    }

    public String getLayer() {
        return layer;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ModelLayerLocation location && model.equals(location.model) && layer.equals(location.layer);
    }

    @Override
    public int hashCode() {
        return 31 * model.hashCode() + layer.hashCode();
    }

    @Override
    public String toString() {
        return model + "#" + layer;
    }
}
