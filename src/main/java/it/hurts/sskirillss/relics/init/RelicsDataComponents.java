package it.hurts.sskirillss.relics.init;

import it.hurts.sskirillss.relics.api.relics.RelicComponent;
import it.hurts.sskirillss.relics.misc.codec.Codec;
import it.hurts.sskirillss.relics.utils.component.DataComponentType;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Item data stored by Relics. Ids keep the upstream names, so data layout matches 1:1.
 */
public class RelicsDataComponents {
    private static final Map<String, DataComponentType<?>> TYPES = new LinkedHashMap<>();

    // TODO (upstream): rename to "relic" instead of "data"
    public static final DataComponentType<RelicComponent> RELIC = construct("data", RelicComponent.CODEC);

    // PORT-TODO: per-relic components (cut_glass_boot/*, rider_flute/*, ...) are added with their items.

    public static <T> DataComponentType<T> construct(String name, Codec<T> codec) {
        var type = new DataComponentType<>(name, codec);

        if (TYPES.putIfAbsent(name, type) != null)
            throw new IllegalStateException("Duplicate data component " + name);

        return type;
    }

    public static Map<String, DataComponentType<?>> getTypes() {
        return TYPES;
    }
}
