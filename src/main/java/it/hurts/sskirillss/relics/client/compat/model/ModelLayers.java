package it.hurts.sskirillss.relics.client.compat.model;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Registry of layer definitions; stands in for {@code EntityRenderersEvent.RegisterLayerDefinitions} and
 * {@code EntityModelSet#bakeLayer}.
 */
public final class ModelLayers {
    private static final Map<ModelLayerLocation, Supplier<LayerDefinition>> DEFINITIONS = new HashMap<>();
    private static final Map<ModelLayerLocation, LayerDefinition> BUILT = new HashMap<>();

    private ModelLayers() {
    }

    public static void register(ModelLayerLocation location, Supplier<LayerDefinition> definition) {
        DEFINITIONS.put(location, definition);
        BUILT.remove(location);
    }

    public static ModelPart bake(ModelLayerLocation location) {
        var definition = BUILT.computeIfAbsent(location, key -> {
            var supplier = DEFINITIONS.get(key);

            if (supplier == null)
                throw new IllegalArgumentException("No model layer " + key);

            return supplier.get();
        });

        return definition.bakeRoot();
    }
}
