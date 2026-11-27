package it.hurts.sskirillss.relics.client.handlers;

import it.hurts.sskirillss.relics.client.compat.model.ModelLayers;
import it.hurts.sskirillss.relics.client.models.items.ChefHatModel;
import it.hurts.sskirillss.relics.client.renderer.items.ChefHatRenderer;
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.init.RelicsRelicRenderers;

/**
 * Model layers and worn-relic renderers; upstream registers them in {@code ClientHandler} through
 * {@code EntityRenderersEvent}.
 */
public final class ClientRenderRegistry {
    private ClientRenderRegistry() {
    }

    public static void registerLayers() {
        ModelLayers.register(ChefHatModel.LAYER, ChefHatModel::constructLayerDefinition);
    }

    public static void registerRelicRenderers() {
        RelicsRelicRenderers.register(RelicsItems.CHEF_HAT.get(), ChefHatRenderer::new);
    }
}
